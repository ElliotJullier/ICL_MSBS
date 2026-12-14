# Changelog — ICL MSBS COMSOL Subsystem

All notable architectural, numerical, benchmark, and organizational changes to the `COMSOL/` subsystem are documented in this file. Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

---

## [1.0.0] — 2026-12-14

### Added
- **Unified Batch Automation (`scripts/Invoke-ComsolJob.ps1`):** Single hardened PowerShell compiler/runner replacing eight duplicated `Invoke-V*Case.ps1` scripts, adding exclusive single-job mutex locking, local non-OneDrive SSD scratch routing (`C:/Bulk Data - No backup/COMSOL_Scratch`), `try/finally` sleep-state and `.mph.status` cleanup, and configurable `piecewisecubic` B–H interpolation injection.
- **Safe OneDrive Binary Archiver (`scripts/Move-OneDriveModelsToBulkArchive.ps1`):** `-WhatIf`-capable PowerShell utility to relocate 16.12 GB of legacy intermediate `.mph` binaries out of Imperial OneDrive into local bulk archive storage with provenance manifests.
- **Dual Specification & Audit Documentation Suite (`docs/`):**
  - [`COMSOL_Progress_and_Strategy_Report.md`](docs/COMSOL_Progress_and_Strategy_Report.md): Human-readable technical report covering `v1`–`v12` accomplishments, `FGMRES` vs. `PARDISO` saddle-point/Jacobian mechanics, DC lamination tensor anisotropy, $1\text{ kHz}$ digital control frequency grid rationale, and mathematical derivation + literature references for `Stationary` + `Frequency-Domain, Perturbation`.
  - [`COMSOL_Implementation_Master_Spec.md`](docs/COMSOL_Implementation_Master_Spec.md): Exhaustive, dense implementation & COMSOL 6.4 Java API master specification covering exact PDE operators, differential reluctivity tensors, Cauer complex lamination permeability, API tags, benchmark coordinates/tolerances (`TEAM 15`, `TEAM 20`, `TEAM 21`, `TEAM 23`, `NAL 60cm`), and MATLAB frame contracts.
  - [`PAPER_TRAIL_AND_LESSONS_LEARNT.md`](docs/PAPER_TRAIL_AND_LESSONS_LEARNT.md): Formal engineering traceability register of all assumptions (`A-*`), design choices (`C-*`), empirical results/conclusions (`R-*`), and lessons learnt (`L-*`).
  - Version-controlled copies of [`MSBS_Magnetic_Circuit_Architecture_Review.md`](docs/architecture/MSBS_Magnetic_Circuit_Architecture_Review.md) and [`MSBS_Magnetic_Circuit_Implementation_Tracker.md`](docs/architecture/MSBS_Magnetic_Circuit_Implementation_Tracker.md).
- **Dual Task Tracking:** Human-readable [`TODO.md`](TODO.md) (including textbook/paper chapter verification items) and machine-readable [`todo.machine.json`](todo.machine.json).
- **Configuration Catalogs (`config/`):** `solver_profiles.json`, `materials_catalog.json`, and `paths.template.json`.
- **Canonical Deduplicated Source & Verified Results (`src/`, `results/`):** Promoted `Team20Benchmark.java`, `Team20Auditor.java`, `Team23Axial.java`, `Team23Lateral.java`, `SquareCoilWindingBenchmark.java`, `RoundYokeDiagnostic.java`, baseline `NAL_Lift.java` & `TwoCoil_andYoke.java`, `audit_metrics_summary.py`, and verified CSV result tables (including post-report Dec 12 `v12` outcomes).

### Changed
- Default tabulated B–H curve interpolation upgraded from piecewise `linear` ($C^0$, discontinuous Jacobian $\mathrm{d}H/\mathrm{d}B$) to `piecewisecubic` ($C^1$ monotonic shape-preserving cubic).
- Relocated legacy January 2026 `Initial Design Steps/Test_1.mph` and `Test_2.mph` to `legacy/Initial_Design_Steps/` via `git mv` to preserve full Git history.
- Updated repository root [`README.md`](../README.md) and [`.gitignore`](../.gitignore).

### Fixed / Cleaned
- Removed tracked stale lock file `Test_2.mph.lock` and machine-specific Windows shortcut `MultiCoil And Yoke Testing/COMSOL Files.lnk` from Git tree (preserving prior commit history on `comsol/dev`).
- Cleaned 60 stale `.mph.recovery`, `.mph.lock`, and `.asv` files, `__pycache__` bytecode folders, byte-identical duplicate reports/Java files, and superseded root `TwoCoil_andYoke.java` in the OneDrive `COMSOL` workspace.
- Corrected orphaned `p2_27_pardiso_air180_ooc_result.mph.status` (`Running` $\to$ `Interrupted`) and reset `COMSOL_current_run.txt` (`NAL_Quadratic_v12` $\to$ `IDLE`) following the post-report 12 Dec 01:10 termination.

---

## Retroactive Pre-1.0 Campaign History (Recorded for Audit Provenance)

- **`[0.12.0]` (2026-12-11 to 2026-12-12) — `NAL_Quadratic_v12`:** 2D axisymmetric quadratic MuMETAL control accepted in 19 s; 3D `20 mm` first-order checkpoint accepted; 3D `20 mm` quadratic `PARDISO` (`p2_20_pardiso_same_mesh`) ran 7 h 15 m and hit 100-Newton-row cap (`damping = 0.00785`) due to $C^0$ linear MuMETAL B–H knot chatter; `27 mm` out-of-core trial interrupted at row 25.
- **`[0.11.0]` (2026-12-11) — `NAL_ValidationAudit_v11`:** Audited `TEAM 20` (25 profile coordinates + virtual/native stress contours) and `TEAM 23` (268 published datapoints + Ansys `VM270` match to $0.68\%$); demonstrated `Soft Iron` cold-start full-drive convergence in 3 Newton rows ($+35.3\%$ pole flux vs. saturated MuMETAL); verified strict `N4` restart acceptance (`strict_checkpoint`).
- **`[0.10.2]` (2026-12-01 to 2026-12-10) — `NAL_ContinuationBenchmark_v10` & `NAL_TEAM23`:** Converged 9 mm first-order gauged `PARDISO` full-drive MuMETAL via cold 100-row budget (`N1`, row 73) and current ramp (`N2`), agreeing to $0.000087\%$; mapped $67\%$ driven-pole saturation above $0.750\text{ T}$; completed initial `TEAM 20` (`0.5–1.8%` pull accuracy) and `TEAM 23` (`-1.6%` Large SmCo) validations.
- **`[0.9.1]` (2026-12-01) — `NAL_GaugeMaterial_v9`:** Isolated `GaugeFixingA` + `FGMRES/AMS` zero-on-diagonal failure (`C0`) vs. `GaugeFixingA` + Direct `PARDISO` success (`C1`).
- **`[0.7.0–0.8.0]` (2026-11-30 to 2026-12-01) — `NAL_RoundYoke_v7/v8`:** Created 2-pole circular-winding shared-bridge diagnostic benchmark separating nonlinear B–H solver stagnation from square-winding corner artifacts.
- **`[0.6.0]` (2026-11-30) — `NAL_CoreGap_v6`:** Tested $5\text{ mm} \to 10\text{ mm}$ core-to-winding clearance on square `NAL_Lift`; confirmed core gap did not resolve stationary stall.
- **`[0.1.0–0.5.0]` (2026-11-24) — `NAL_CoilReproduction_v1` to `NAL_WindingDiagnosis_v5`:** Established CLI batch pipeline; proved 2-pass `Coil Geometry Analysis` optimal over 6–12 passes; quantified `R30` outer fillet ($0\%$ cut backflow) and mixed local mesh ($41\%$ element reduction); proved constant-$\mu_r$ ($1 \dots 10^5$) yokes all converge in $3\text{–}6\text{ min}$.
- **`[0.0.1]` (2026-05 to 2026-11-17) — Pre-Campaign Foundations:** Initial `domain_size_parametric_RandL_comparison.m`, 1/2/4-coil & yoke parametric studies, `NAL_Lift.mph` 10-coil build, and `MSBS Magnetic Circuit Architecture Review.md`.
