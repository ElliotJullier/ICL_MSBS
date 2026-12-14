# ICL MSBS COMSOL — Human-Readable Engineering To-Do List (`v1.0.0`)

Synchronized with [`todo.machine.json`](todo.machine.json). Check items off as each acceptance gate passes and log quantitative outcomes in [`docs/PAPER_TRAIL_AND_LESSONS_LEARNT.md`](docs/PAPER_TRAIL_AND_LESSONS_LEARNT.md).

---

## Phase 0 — Workspace Hygiene & Literature Verification

- [x] **`T-001` Branch & Clean Repository (`comsol/dev`):** Create non-destructive `comsol/dev` branch in `ICL_MSBS_GitHub`, remove stale `.lock` and `.lnk` artifacts, unify `Invoke-ComsolJob.ps1`, and clean 60 stale `.recovery`/`.lock`/`.asv` files and exact duplicates in OneDrive.
- [ ] **`T-002` Optional 16.1 GB OneDrive Model Archive:** Review dry-run output of `.\COMSOL\scripts\Move-OneDriveModelsToBulkArchive.ps1 -WhatIf`, then execute without `-WhatIf` if approved to free 16.12 GB of OneDrive storage into `C:\Bulk Data - No backup\COMSOL_Archive`.
- [ ] **`T-003` Literature Audit — Pinpoint Exact Textbook/Paper Chapters & Paragraphs:**
  - [ ] **Bastos & Sadowski (2003), *Electromagnetic Modeling by Finite Element Methods* (CRC Press):** Verify exact chapter, section, and equation/paragraph numbers for (a) 3D Newton–Raphson differential reluctivity Jacobian tensor $\partial\mathbf{H}/\partial\mathbf{B}$, (b) $C^1$ cubic-spline B–H curve smoothing requirements, and (c) 3D vector potential gauging (`Ch. 4–8`).
  - [ ] **Bertotti (1998), *Hysteresis in Magnetism* (Academic Press):** Pinpoint exact sections/paragraphs in **Chapter 12 (*Loss Separation*)** for classical intra-lamination eddy-current loss ($\sigma d^2 / 12$), static hysteresis loss, and excess anomalous eddy loss scaling ($f^{1.5}$).
  - [ ] **Stoll (1974), *The Analysis of Eddy Currents* (Clarendon Press, Oxford) & Lammeraner & Štafl (1966), *Eddy Currents*:** Pinpoint exact chapter/section deriving the 1D lamination skin-effect complex permeability $\tilde{\mu}(\omega) = \mu \frac{\tanh(\gamma d / 2)}{\gamma d / 2}$ and cutoff frequency $f_{c,\text{lam}} = \frac{4}{\pi \mu \sigma d^2}$.
  - [ ] **Bíró & Preis (1989), *IEEE Trans. Magn.* 25(4), 3145–3159 & Hiptmair & Xu (2007), *SIAM J. Numer. Anal.* 45(6), 2483–2509:** Record exact theorem/section numbers explaining Coulomb gauge saddle-point indefiniteness vs. nodal auxiliary-space (`AMS`) curl-curl preconditioning.
  - [ ] **Dular, Gyselinck, Geuzaine, Sadowski & Bastos (2003), *IEEE Trans. Magn.* 39(3), 1424–1427 (and Gyselinck et al. 1999):** Record exact homogenization equations for anisotropic laminated core conductivity $\boldsymbol{\sigma}$ and stacking-factor permeability $\mu_{\parallel}, \mu_{\perp}$ in 3D $\mathbf{A}$-formulations.
  - [ ] **COMSOL 6.4 *AC/DC Module User's Guide* (local HTML docs at `C:\Program Files\COMSOL\COMSOL64\Multiphysics\doc\help\wtpwebapps\ROOT\doc`):** Record exact manual section numbers for *Small-Signal Analysis / Frequency-Domain Perturbation*, `HarmonicPerturbation`, `lindev` differential operators, and *Laminated Core Homogenization*.

---

## Phase 1 — Solver Decision Gate (`PARDISO` vs. `FGMRES` with `piecewisecubic` B–H)

- [ ] **`T-101` Verify `piecewisecubic` Fix on `RoundYokeDiagnostic` (`7 mm` MuMETAL):** Run `pardiso_mumetal_h7` with `-BhInterp piecewisecubic` via `Invoke-ComsolJob.ps1` and confirm clean outer Newton convergence (`termonres = both`) where `interp = linear` previously stalled (`v10` `N5` / `v11` `mesh_7`).
- [ ] **`T-102` Run Solver A/B Benchmark (`PARDISO+Gauge` vs. `FGMRES+AMS` Ungauged):** Compare `pardiso_iron_h7` vs. `fgmres_iron_h7` (and `9 mm` / `6 mm` scaling) on wall time, peak RAM, Newton rows, and working-line $B_z$ $L^2$ agreement ($<0.1\%$ gate). Freeze solver threshold rule (`<1.2M` DOFs $\to$ `PARDISO`; `>1.2M` DOFs asymmetric $\to$ `FGMRES+AMS` if gate passed).

---

## Phase 2 — Inductance ($L$), Resistance ($R$), and Lamination Verification

- [ ] **`T-201` Analytical Multiturn $R_{\text{DC}}$ & $L_{\text{DC}}$ Gate:** Add `mf.RCoil_*` and flux-linkage inductance extraction to an air-core circular & `R30`-square `Numeric` coil; verify $<0.5\%$ error against analytical wire-length $R_{\text{DC}}$ and Grover/Brooks multilayer inductance formulas.
- [ ] **`T-202` Compumag `TEAM Problem 15` (AC Coil Impedance $\Delta R, \Delta L$):** Implement `Team15ImpedanceBenchmark.java` (`Frequency Domain`, $900\text{ Hz}$ & $7\text{ kHz}$ coil scan over slotted aluminum plate) and verify $\Delta R(\omega)$ and $\Delta X(\omega) = \omega\Delta L(\omega)$ against published Compumag measurements.
- [ ] **`T-203` Compumag `TEAM Problem 21` (`P21b` Laminated Silicon-Steel Stack Eddy Loss):** Implement `Team21LaminationBenchmark.java` comparing solid conducting plate vs. homogenized anisotropic laminated silicon-steel stack ($k_s$, $\boldsymbol{\sigma}_{\text{aniso}}$, intra-sheet loss) against measured stray flux and total core/eddy-current power losses.

---

## Phase 3 — Full 10-Coil NAL 60cm MSBS Benchmark ([ICAS 2004 Paper 182](https://icas.org/icas_archive/ICAS2004/PAPERS/182.PDF))

- [ ] **`T-301` Programmatic Refactor of `NAL_Lift.java`:** Rebuild 10-coil NAL model cleanly with Named Selections (`selresult = "on"`), `R30` outer coil fillets, explicit refined working-volume air box ($[-200,200]\times[-100,100]\times[-100,100]\text{ mm}$), `194` (`97+97`) lift turns (`200` sensitivity check), `Silicon Steel / Soft Iron` yokes (`piecewisecubic`), and $1/4$-symmetry option.
- [ ] **`T-302` Lift, Pitch, and Roll Static Field & Gradient Check:** Verify coil polarity signs and compare order-of-magnitude and $15\text{–}90\text{ A}$ linearity against Sawada et al. (2004):
  - Lift gradient target: $\partial B_z / (\partial x\,\partial I_{\text{lift}}) \approx \mathbf{1.4\text{ mT/(A}\cdot\text{m)}}$ ($\sim 113\text{ mT/m}$ at $80.8\text{ A}$).
  - Pitch center field target: $B_z(0) / I_{\text{pitch}} \approx \mathbf{0.42\text{ mT/A}}$ ($\sim 33.6\text{ mT}$ at $80.1\text{ A}$).
  - Roll gradient target: $\partial B_y / (\partial y\,\partial I_{\text{roll}}) \approx \mathbf{-1.1\text{ mT/(A}\cdot\text{m)}}$.
- [ ] **`T-303` NAL Dynamic Eddy-Current Perturbation Check (`Eq. 12`):** Run `Stationary` + `Frequency-Domain, Perturbation` (`0.1–2000 Hz`) on the $y$-axis side coil circuit (solid vs. laminated yoke) and compare simulated phase lag $\angle(\tilde{B}_y / \tilde{I}_{\text{side}})$ against Sawada's identified lag poles ($0.49\text{ Hz}$ and $11.7\text{ Hz}$).

---

## Phase 4 — Yoke Material & Lamination Trade Study ($1\text{ kHz}$ Control System)

- [ ] **`T-401` Execute Controlled Yoke Material Matrix:** On a matched $1/4$-symmetry assembly across $15\%, 50\%, 100\%$ DC bias + 14-point `0.1–2000 Hz` harmonic perturbation sweep, compare:
  1. Air-core (no yoke baseline)
  2. Solid Soft Iron ($B_{\text{sat}} \approx 2.0\text{ T}$)
  3. Laminated NGO Silicon Steel ($0.35\text{ mm}$ & $0.50\text{ mm}$, $k_s = 0.95\text{–}0.96$)
  4. Laminated MuMETAL ($0.35\text{ mm}$, $k_s = 0.95$, $B_{\text{sat,eff}} \approx 0.72\text{ T}$)
- [ ] **`T-402` Synthesize Material Selection Decision Table:** Rank materials on DC gradient/ampere gain, saturation ceiling, incremental inductance $L_{\text{diff}}(\omega)$ (amplifier voltage headroom $V = |R + j\omega L|I$), AC eddy-current loss $P_{\text{eddy}}(\omega)$, and field-to-current phase lag at $50\text{ Hz}$ (body loop), $200\text{ Hz}$ (inner loop), and $500\text{ Hz}$ ($1\text{ kHz}$ Nyquist limit).

---

## Phase 5 — ICL MSBS Sizing Integration

- [ ] **`T-501` Fix MATLAB ZYX Rotation Contract:** Resolve and unit-test the proper rotation matrix convention between `MatLab/msbs_requirement_tool` (`rotationZYX`) and `MatLab/MagCalc_And_FieldPlot` (`coord_local2global` / `coord_global2local`).
- [ ] **`T-502` Milestone 1 Static Operating Point & Response Exporter:** Export standardized per-channel $\mathbf{b}_k(\mathbf{p})$, $R_k$, and $\mathbf{L}_{jk}(\omega)$ packages for the baseline ICL MSBS assembly, verify mixed-current superposition holdouts, and run bounded minimum-$I^2R$ / amplifier-voltage-feasible current allocation across Rev 6 aerodynamic load cases.
