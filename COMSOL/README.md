# ICL MSBS — COMSOL Electromagnetic Framework (`v1.0.0`)

Automated, reproducible finite-element verification, solver benchmarking, dynamic frequency-perturbation characterization (for a **$1\text{ kHz}$ digital MSBS control loop**), and assembly response package generation using **COMSOL Multiphysics 6.4** (`comsolcompile` + `comsolbatch`, no LiveLink for MATLAB required).

---

## 1. Directory Structure

```text
COMSOL/
├── README.md                    # Subsystem overview, setup, and execution guide
├── CHANGELOG.md                 # v1.0.0 release notes + retroactive v0.1–v0.12 campaign history
├── TODO.md                      # Human-readable roadmap, verification gates & literature tasks
├── todo.machine.json            # Machine-readable JSON task DAG (IDs, dependencies, gates)
├── config/
│   ├── paths.template.json      # Template paths (copy to paths.local.json to override per PC)
│   ├── solver_profiles.json     # Canonical solver presets (PARDISO-Gauged, FGMRES-AMS, 1kHz-Perturb)
│   └── materials_catalog.json   # Verified magnetic & lamination material parameters
├── docs/
│   ├── COMSOL_Progress_and_Strategy_Report.md      # Human-readable engineering report & physics deep-dive
│   ├── COMSOL_Implementation_Master_Spec.md        # Exhaustive dense implementation & API master spec
│   ├── PAPER_TRAIL_AND_LESSONS_LEARNT.md           # Audit register of assumptions, choices, results & lessons
│   └── architecture/
│       ├── MSBS_Magnetic_Circuit_Architecture_Review.md
│       └── MSBS_Magnetic_Circuit_Implementation_Tracker.md
├── scripts/
│   ├── Invoke-ComsolJob.ps1                        # Unified single-entry COMSOL compiler & batch runner
│   └── Move-OneDriveModelsToBulkArchive.ps1        # Safe helper (-WhatIf supported) to archive 16 GB OneDrive .mph files
├── src/
│   ├── benchmarks/
│   │   ├── SquareCoilWindingBenchmark.java         # R30 outer-fillet & 2-pass Coil Geometry Analysis verification
│   │   ├── Team20Benchmark.java                    # Compumag TEAM 20 nonlinear iron pole/yoke pull & field builder
│   │   ├── Team20Auditor.java                      # TEAM 20 25-point profile & virtual/native Maxwell stress auditor
│   │   ├── Team23Axial.java                        # Compumag TEAM 23 2D axisymmetric coil-PM force sweep
│   │   └── Team23Lateral.java                      # Compumag TEAM 23 3D lateral offset coil-PM force sweep
│   ├── models/
│   │   ├── RoundYokeDiagnostic.java                # Frozen unit test for PARDISO vs FGMRES & piecewisecubic B-H
│   │   ├── NAL_Lift.java                           # Baseline 10-coil JAXA/NAL 60cm MSBS model (queued for v1.1 refactor)
│   │   └── TwoCoil_andYoke.java                    # Baseline 2-coil shared-yoke MSBS demonstrator
│   └── postprocess/
│       └── audit_metrics_summary.py                # Consolidated Newton trajectory & solver log CSV parser
├── results/
│   ├── benchmarks/                                 # Verified CSV outputs for TEAM 20 and TEAM 23
│   └── nal_campaigns/                              # Verified CSV metrics from v5, v11, and post-report v12
└── legacy/
    └── Initial_Design_Steps/                       # Archived January 2026 exploratory COMSOL test files
```

---

## 2. Quick Start & Machine Configuration

1. **Configure Local Paths (Optional Override):**  
   By default, [`config/paths.template.json`](config/paths.template.json) points to `C:/Program Files/COMSOL/COMSOL64/Multiphysics/bin/win64` and routes heavy `.mph` binaries to `C:/Bulk Data - No backup/COMSOL_Scratch`. To customize paths on another PC without dirtying Git, copy `config/paths.template.json` to `config/paths.local.json` (git-ignored).

2. **Compile and Run a Java Model Builder or Benchmark:**
   ```powershell
   .\COMSOL\scripts\Invoke-ComsolJob.ps1 `
     -Campaign "SolverAudit_v1" `
     -Case "prep_pardiso_mumetal_h7" `
     -Source ".\COMSOL\src\models\RoundYokeDiagnostic.java" `
     -BhInterp "piecewisecubic"
   ```

3. **Solve a Generated Stationary / Perturbation `.mph` Input Model:**
   ```powershell
   .\COMSOL\scripts\Invoke-ComsolJob.ps1 `
     -Campaign "SolverAudit_v1" `
     -Case "solve_pardiso_mumetal_h7" `
     -InputModel "C:\Bulk Data - No backup\COMSOL_Scratch\models\SolverAudit_v1\prep_pardiso_mumetal_h7_input.mph" `
     -Cores 10 `
     -WallLimitSeconds 3600
   ```

4. **Parse Batch Solver Logs into Summary CSVs:**
   ```powershell
   python .\COMSOL\src\postprocess\audit_metrics_summary.py "C:\Bulk Data - No backup\COMSOL_Scratch\exports\SolverAudit_v1"
   ```

---

## 3. Canonical Solver & Modeling Rules (`v1.0.0`)

- **B–H Curve Interpolation:** Always use `piecewisecubic` (monotonic shape-preserving cubic interpolation) with `linear` extrapolation (`defineinv = true`, `defineprimfun = true`). **Never** use `interp = "linear"` on dense saturation knees—its discontinuous $C^0$ derivative $\mathrm{d}B/\mathrm{d}H$ causes outer Newton damping chatter.
- **Multiturn 3D Coils (`Numeric`):** Use `2` segregated iterations (`segiter = 2`) with direct linear solves in `Coil Geometry Analysis` (`ccc`), orthogonal non-slanted internal cuts away from corners, and `R30` outer corner fillets where aperture permits.
- **Primary 3D Linear Solver (`< 1.2M` DOFs / Symmetry-Reduced):** First-order $\mathbf{A}$ + quadratic geometry shape order + explicit `GaugeFixingA` + Direct `PARDISO` (`ooc = auto`, `termonres = both`).
- **Dynamic Characterization (`1 kHz` Control Loop):** Run `Stationary` (nonlinear DC operating bias $\mathbf{B}_0$) $\to$ `Frequency-Domain, Perturbation` (`0.1 Hz` to `2000 Hz`, 14 log-spaced points covering Nyquist $500\text{ Hz}$ and sampling $1000\text{ Hz}$) using `HarmonicPerturbation` and `Compute differential` (`lindev`).
- **MATLAB Handoff Contract:** Preserve the synced OneDrive `COMSOL Files/`, `Datasets/`, `Java/`, `STL/`, and `Graphs/` layout documented in [`../MatLab/MagCalc_And_FieldPlot/Documentation/COMSOL_WORKFLOW.md`](../MatLab/MagCalc_And_FieldPlot/Documentation/COMSOL_WORKFLOW.md).
