# ICL_MSBS — Imperial College London Magnetic Suspension and Balance System

Engineering software, finite-element verification benchmarks, aerodynamic wrench requirement tools, and magnetic circuit sizing pipelines for the Imperial College London Magnetic Suspension and Balance System (MSBS).

## Repository Subsystems

| Directory | Version | Role & Capabilities |
| :--- | :--- | :--- |
| [`MatLab/msbs_requirement_tool`](MatLab/msbs_requirement_tool) | `v0.4.1+` (Rev 6) | Resolves 6-DOF aerodynamic, gravitational, and inertial wrenches across wind-tunnel test scenarios, evaluates permanent-magnet payload candidates, and solves ideal affine field/gradient targets. |
| [`MatLab/MagCalc_And_FieldPlot`](MatLab/MagCalc_And_FieldPlot) | Portable Q-Pipeline | Analytical Biot–Savart per-ampere field/gradient evaluator, COMSOL rectilinear grid & manifold STL importer, operating-point query batcher (`Q`), and publication-grade 2D/3D vector & gradient plotting suite. |
| [`COMSOL/`](COMSOL/README.md) | `v1.0.0` | Automated COMSOL 6.4 Java API verification, benchmarking (`TEAM 20`, `TEAM 23`, `TEAM 15`, `TEAM 21`, `NAL 60cm MSBS`), frequency-domain small-signal perturbation ($1\text{ kHz}$ digital control bandwidth), yoke material trade studies, and assembly response exporters. |
| [`inputs/`](inputs) | — | Reference aerodynamic, geometric, and scenario input tables. |

## Data & Storage Hygiene

- **Git-tracked (`ICL_MSBS_GitHub`):** All MATLAB source/tests, COMSOL Java model builders, unified PowerShell/Python automation scripts, configuration catalogs, lightweight verified summary CSVs, and engineering documentation.
- **Local Non-Synced Scratch (`C:/Bulk Data - No backup/COMSOL_Scratch`):** Heavy intermediate/solved `.mph` finite-element binaries, LU factor scratch, and transient batch working folders (excluded via [`.gitignore`](.gitignore)).
- **Imperial OneDrive Data Root (`.../21-2 EM Coils/COMSOL`):** Shared rectilinear field exports (`Datasets/`), component display meshes (`STL/`), canonical saved models (`COMSOL Files/`), and exported study plots (`Graphs/`) consumed via `msbs_paths()`.

Start with [`COMSOL/README.md`](COMSOL/README.md) for the v1.0.0 electromagnetic verification and sizing framework.
