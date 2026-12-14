#!/usr/bin/env python3
"""
MSBS Systems Engineering Markdown-to-Word (.docx) Exporter (tools/export_docx.py)

Zero-dependency Python 3 script for Windows + Microsoft Word.
Converts all Markdown (.md) documents in Systems_Engineering/ into cleanly styled
Microsoft Word (.docx) files for easy reading, multi-PC viewing, and supervisor
Track Changes / Comments — while keeping Git Markdown as the single source of truth.

Usage (from Systems_Engineering/ directory):
  python tools/export_docx.py
  python tools/export_docx.py --out "C:/path/to/OneDrive/21-0 Systems Engineering/Word_Copies"
  python tools/export_docx.py --file 01_SEMP/SE_Methodology_and_FAQ.md
"""

from __future__ import annotations

import argparse
import html
import json
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_OUT = ROOT / "docx_exports"

CSS_STYLE = """
body {
    font-family: Calibri, "Segoe UI", Arial, sans-serif;
    font-size: 10.5pt;
    line-height: 1.45;
    color: #1f2937;
    margin: 24px;
}
h1 {
    font-size: 20pt;
    color: #003E74;
    border-bottom: 2px solid #003E74;
    padding-bottom: 4px;
    margin-top: 18px;
    margin-bottom: 10px;
}
h2 {
    font-size: 14.5pt;
    color: #003E74;
    margin-top: 18px;
    margin-bottom: 8px;
}
h3 {
    font-size: 12pt;
    color: #0f4c81;
    margin-top: 14px;
    margin-bottom: 6px;
}
h4 {
    font-size: 10.5pt;
    color: #334155;
    margin-top: 10px;
    margin-bottom: 4px;
}
p {
    margin-top: 4px;
    margin-bottom: 8px;
}
blockquote {
    background-color: #f0f6fb;
    border-left: 4px solid #003E74;
    padding: 8px 12px;
    margin: 10px 0;
    color: #1e3a5f;
}
table {
    border-collapse: collapse;
    width: 100%;
    margin: 10px 0 14px 0;
    font-size: 9.5pt;
}
th {
    background-color: #003E74;
    color: #ffffff;
    font-weight: bold;
    text-align: left;
    padding: 6px 8px;
    border: 1px solid #cbd5e1;
}
td {
    padding: 5px 8px;
    border: 1px solid #cbd5e1;
    vertical-align: top;
}
tr:nth-child(even) td {
    background-color: #f8fafc;
}
code {
    font-family: Consolas, "Courier New", monospace;
    font-size: 9.5pt;
    background-color: #f1f5f9;
    padding: 1px 4px;
    color: #0f172a;
}
pre {
    font-family: Consolas, "Courier New", monospace;
    font-size: 9pt;
    background-color: #f1f5f9;
    border: 1px solid #cbd5e1;
    padding: 10px;
    white-space: pre-wrap;
    margin: 10px 0;
}
pre code {
    background-color: transparent;
    padding: 0;
}
ul, ol {
    margin-top: 4px;
    margin-bottom: 8px;
    padding-left: 22px;
}
li {
    margin-bottom: 3px;
}
hr {
    border: none;
    border-top: 1px solid #cbd5e1;
    margin: 14px 0;
}
a {
    color: #003E74;
    text-decoration: underline;
}
"""


def clean_inline_math(text: str) -> str:
    """Replace common LaTeX math fragments with readable Unicode/HTML before escaping."""
    replacements = [
        (r"\\rightarrow", "->"),
        (r"\\leftrightarrow", "<->"),
        (r"\\le\b", "<="),
        (r"\\ge\b", ">="),
        (r"\\pm\b", "+/-"),
        (r"\\times\b", "x"),
        (r"\$I\^2R\$", "I^2R"),
        (r"\$N\^2\$", "N^2"),
        (r"\$\\rightarrow\$", "->"),
    ]
    for pat, rep in replacements:
        text = re.sub(pat, rep, text)
    # Strip remaining simple inline $...$ wrappers for clean Word display
    text = re.sub(r"\$([^$\n]{1,40})\$", r"\1", text)
    return text


def render_inline(text: str) -> str:
    text = clean_inline_math(text)
    # Protect inline code first
    code_spans: list[str] = []

    def _stash_code(m: re.Match[str]) -> str:
        idx = len(code_spans)
        code_spans.append(f"<code>{html.escape(m.group(1))}</code>")
        return f"@@CODE{idx}@@"

    text = re.sub(r"`([^`]+)`", _stash_code, text)
    text = html.escape(text)

    # Links: [label](url)
    text = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", r'<a href="\2">\1</a>', text)
    # Bold + italic
    text = re.sub(r"\*\*\*([^*]+)\*\*\*", r"<strong><em>\1</em></strong>", text)
    # Bold
    text = re.sub(r"\*\*([^*]+)\*\*", r"<strong>\1</strong>", text)
    # Italic
    text = re.sub(r"(?<!\*)\*([^*\n]+)\*(?!\*)", r"<em>\1</em>", text)

    # Restore inline code
    for idx, snippet in enumerate(code_spans):
        text = text.replace(f"@@CODE{idx}@@", snippet)

    # Clean GitHub alert markers
    text = re.sub(r"^\[!(NOTE|TIP|IMPORTANT|WARNING|CAUTION)\]\s*", r"<strong>\1:</strong> ", text)
    return text


def is_table_separator(line: str) -> bool:
    stripped = line.strip()
    if "|" not in stripped:
        return False
    cells = [c.strip() for c in stripped.strip("|").split("|")]
    return all(bool(re.fullmatch(r":?-{3,}:?", c)) for c in cells if c)


def parse_table_row(line: str) -> list[str]:
    return [c.strip() for c in line.strip().strip("|").split("|")]


def markdown_to_html(md_text: str, title: str) -> str:
    lines = md_text.replace("\r\n", "\n").split("\n")
    out: list[str] = []
    i = 0
    n = len(lines)

    while i < n:
        line = lines[i]
        stripped = line.strip()

        # Blank line
        if not stripped:
            i += 1
            continue

        # Horizontal rule
        if re.fullmatch(r"(-{3,}|\*{3,}|_{3,})", stripped):
            out.append("<hr/>")
            i += 1
            continue

        # Fenced code block
        if stripped.startswith("```"):
            code_lines: list[str] = []
            i += 1
            while i < n and not lines[i].strip().startswith("```"):
                code_lines.append(lines[i])
                i += 1
            i += 1  # consume closing fence
            out.append(f"<pre><code>{html.escape(chr(10).join(code_lines))}</code></pre>")
            continue

        # Headings
        hm = re.match(r"^(#{1,4})\s+(.*)$", stripped)
        if hm:
            lvl = len(hm.group(1))
            out.append(f"<h{lvl}>{render_inline(hm.group(2).strip())}</h{lvl}>")
            i += 1
            continue

        # Blockquote
        if stripped.startswith(">"):
            bq_lines: list[str] = []
            while i < n and lines[i].strip().startswith(">"):
                content = re.sub(r"^>\s?", "", lines[i].strip())
                if content:
                    bq_lines.append(render_inline(content))
                i += 1
            out.append("<blockquote>" + "<br/>".join(bq_lines) + "</blockquote>")
            continue

        # Table
        if "|" in stripped and i + 1 < n and is_table_separator(lines[i + 1]):
            headers = parse_table_row(lines[i])
            i += 2
            rows: list[list[str]] = []
            while i < n and "|" in lines[i] and lines[i].strip():
                rows.append(parse_table_row(lines[i]))
                i += 1
            tbl = ["<table><thead><tr>"]
            for h in headers:
                tbl.append(f"<th>{render_inline(h)}</th>")
            tbl.append("</tr></thead><tbody>")
            for r in rows:
                tbl.append("<tr>")
                for col_idx in range(len(headers)):
                    cell = r[col_idx] if col_idx < len(r) else ""
                    tbl.append(f"<td>{render_inline(cell)}</td>")
                tbl.append("</tr>")
            tbl.append("</tbody></table>")
            out.append("".join(tbl))
            continue

        # Unordered list
        if re.match(r"^[-*+]\s+", stripped):
            items: list[str] = []
            while i < n and re.match(r"^\s*[-*+]\s+", lines[i]):
                item_text = re.sub(r"^\s*[-*+]\s+", "", lines[i])
                if item_text.startswith("[ ] "):
                    item_text = "&#9744; " + render_inline(item_text[4:])
                elif item_text.startswith(("[x] ", "[X] ")):
                    item_text = "&#9745; " + render_inline(item_text[4:])
                else:
                    item_text = render_inline(item_text)
                items.append(f"<li>{item_text}</li>")
                i += 1
            out.append("<ul>" + "".join(items) + "</ul>")
            continue

        # Ordered list
        if re.match(r"^\d+\.\s+", stripped):
            items = []
            while i < n and re.match(r"^\s*\d+\.\s+", lines[i]):
                item_text = re.sub(r"^\s*\d+\.\s+", "", lines[i])
                items.append(f"<li>{render_inline(item_text)}</li>")
                i += 1
            out.append("<ol>" + "".join(items) + "</ol>")
            continue

        # Paragraph
        para_lines: list[str] = [stripped]
        i += 1
        while i < n:
            nxt = lines[i].strip()
            if (
                not nxt
                or nxt.startswith(("#", ">", "```"))
                or re.fullmatch(r"(-{3,}|\*{3,}|_{3,})", nxt)
                or re.match(r"^[-*+]\s+", nxt)
                or re.match(r"^\d+\.\s+", nxt)
                or ("|" in nxt and i + 1 < n and is_table_separator(lines[i + 1]))
            ):
                break
            para_lines.append(nxt)
            i += 1
        out.append("<p>" + " ".join(render_inline(p) for p in para_lines) + "</p>")

    body = "\n".join(out)
    return (
        "<!DOCTYPE html><html><head><meta charset='utf-8'/>"
        f"<title>{html.escape(title)}</title>"
        f"<style>{CSS_STYLE}</style></head><body>{body}</body></html>"
    )


def convert_html_batch_with_word(jobs: list[dict[str, str]]) -> None:
    if not jobs:
        return
    with tempfile.NamedTemporaryFile("w", suffix=".json", encoding="utf-8", delete=False) as jf:
        json.dump(jobs, jf)
        jobs_file = Path(jf.name)

    ps_script = r"""
param([string]$JobsJson)
$jobs = Get-Content -Path $JobsJson -Raw -Encoding UTF8 | ConvertFrom-Json
$word = $null
try {
    $word = New-Object -ComObject Word.Application
    $word.Visible = $false
    $word.DisplayAlerts = 0
    foreach ($job in $jobs) {
        $outDir = Split-Path -Parent $job.docx
        if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Path $outDir -Force | Out-Null }
        $doc = $word.Documents.Open($job.html, $false, $true)
        try {
            $doc.PageSetup.TopMargin = 54
            $doc.PageSetup.BottomMargin = 54
            $doc.PageSetup.LeftMargin = 54
            $doc.PageSetup.RightMargin = 54
            $doc.SaveAs2($job.docx, 16)
        } finally {
            $doc.Close($false)
        }
    }
} finally {
    if ($word -ne $null) {
        $word.Quit()
        [System.Runtime.Interopservices.Marshal]::ReleaseComObject($word) | Out-Null
    }
}
"""
    with tempfile.NamedTemporaryFile("w", suffix=".ps1", encoding="utf-8", delete=False) as pf:
        pf.write(ps_script)
        ps_file = Path(pf.name)

    try:
        res = subprocess.run(
            ["powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-File", str(ps_file), str(jobs_file)],
            capture_output=True,
            text=True,
        )
        if res.returncode != 0:
            raise RuntimeError(f"Word COM conversion failed:\n{res.stdout}\n{res.stderr}")
    finally:
        jobs_file.unlink(missing_ok=True)
        ps_file.unlink(missing_ok=True)


def export_markdown_to_docx(out_dir: Path, single_file: Path | None = None, prune: bool = False) -> list[Path]:
    out_dir = out_dir.resolve()
    out_dir.mkdir(parents=True, exist_ok=True)

    if single_file:
        md_files = [(ROOT / single_file).resolve()]
        if not md_files[0].exists():
            raise FileNotFoundError(f"File not found: {md_files[0]}")
    else:
        md_files = sorted(
            p for p in ROOT.rglob("*.md")
            if "docx_exports" not in p.parts
        )

    expected_docx: set[Path] = set()
    tmp_dir = Path(tempfile.mkdtemp(prefix="msbs_docx_"))
    jobs: list[dict[str, str]] = []
    try:
        for idx, md_path in enumerate(md_files):
            rel = md_path.relative_to(ROOT)
            docx_path = (out_dir / rel.with_suffix(".docx")).resolve()
            expected_docx.add(docx_path)
            html_path = tmp_dir / f"doc_{idx}.html"
            md_text = md_path.read_text(encoding="utf-8-sig")
            html_text = markdown_to_html(md_text, title=rel.stem)
            html_path.write_text(html_text, encoding="utf-8")
            jobs.append({"html": str(html_path), "docx": str(docx_path)})

        convert_html_batch_with_word(jobs)

        if prune and not single_file:
            for existing in list(out_dir.rglob("*.docx")):
                if existing.resolve() not in expected_docx:
                    existing.unlink(missing_ok=True)
            # Clean up any empty subdirectories left behind
            for sub in sorted([p for p in out_dir.rglob("*") if p.is_dir()], reverse=True):
                try:
                    sub.rmdir()
                except OSError:
                    pass

        return [Path(j["docx"]) for j in jobs]
    finally:
        shutil.rmtree(tmp_dir, ignore_errors=True)


def main() -> int:
    parser = argparse.ArgumentParser(description="Export MSBS SE Markdown docs to clean Microsoft Word (.docx).")
    parser.add_argument("--out", type=Path, default=DEFAULT_OUT, help="Output directory for .docx files.")
    parser.add_argument("--file", type=Path, default=None, help="Export a single .md file (relative to Systems_Engineering/).")
    parser.add_argument("--prune", action="store_true", help="Remove stale .docx files whose source .md no longer exists.")
    args = parser.parse_args()

    try:
        exported = export_markdown_to_docx(args.out, single_file=args.file, prune=args.prune)
    except Exception as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 1

    out_dir = args.out.resolve()
    print(f"Exported {len(exported)} Word document(s) -> {out_dir}")
    for p in exported:
        print(f"  - {p.relative_to(out_dir)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
