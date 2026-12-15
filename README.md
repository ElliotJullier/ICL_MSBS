# ICL_MSBS — Imperial College London Magnetic Suspension and Balance System

Engineering software, finite-element verification benchmarks, aerodynamic wrench requirement tools, magnetic circuit sizing pipelines, and Systems Engineering documentation for the Imperial College London Magnetic Suspension and Balance System (MSBS).

## Repository Subsystems

Each subsystem maintains its own dedicated `README.md` inside its folder with detailed setup, workflow, and status documentation:

| Directory | Branch / Status | Role & Entry Point |
| :--- | :--- | :--- |
| [`Systems_Engineering/`](Systems_Engineering/README.md) | `se/design` *(in development)* | Lightweight NASA-tailored PhD Systems Engineering workspace — SEMP, ConOps, PBS, requirements/traceability matrices (RVM), interface registers, and Google Docs/Sheets sync tooling. Start at [`Systems_Engineering/README.md`](Systems_Engineering/README.md). |
| [`COMSOL/`](COMSOL/README.md) | `comsol/dev` *(in development)* | Automated COMSOL 6.4 Java API verification, benchmarking (`TEAM 20`, `TEAM 23`, `NAL 60cm MSBS`), frequency-domain small-signal perturbation (1 kHz digital control bandwidth), yoke material trade studies, and assembly response exporters. Start at [`COMSOL/README.md`](COMSOL/README.md). |
| [`MatLab/msbs_requirement_tool/`](MatLab/msbs_requirement_tool/README.md) | `master` *(extensions on `codex/msbs-aerodynamic-requirements`)* | Resolves 6-DOF aerodynamic, gravitational, and inertial wrenches across wind-tunnel test scenarios, evaluates permanent-magnet payload candidates, and solves ideal affine field/gradient targets. Start at [`MatLab/msbs_requirement_tool/README.md`](MatLab/msbs_requirement_tool/README.md). |
| [`MatLab/MagCalc_And_FieldPlot/`](MatLab/MagCalc_And_FieldPlot) | `master` | Analytical Biot–Savart per-ampere field/gradient evaluator, COMSOL rectilinear grid & manifold STL importer, operating-point query batcher (`Q`), and 2D/3D vector & gradient plotting suite. |

## Data & Storage Hygiene

- **Git-tracked (`ICL_MSBS_GitHub`):** MATLAB source/tests, COMSOL Java model builders, unified PowerShell/Python automation scripts, configuration catalogs, lightweight verified summary CSVs, and Systems Engineering / engineering Markdown & CSV documentation.
- **Local Non-Synced Scratch (`C:/Bulk Data - No backup/COMSOL_Scratch`):** Heavy intermediate/solved `.mph` finite-element binaries, LU factor scratch, and transient batch working folders (excluded via [`.gitignore`](.gitignore)).
- **Imperial OneDrive Data Root (`.../21-2 EM Coils/COMSOL`):** Shared rectilinear field exports (`Datasets/`), component display meshes (`STL/`), canonical saved models (`COMSOL Files/`), and exported study plots (`Graphs/`) consumed via `msbs_paths()`.
