# COMSOL Electromagnetic Modelling: Progress Review, Physics Justification & Verification Strategy (`v1.0.0`)

**Date:** 14 December 2026  
**Repository Branch:** `comsol/dev` in [ICL_MSBS_GitHub](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub)  
**Companion Exhaustive Spec:** [COMSOL_Implementation_Master_Spec.md](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/docs/COMSOL_Implementation_Master_Spec.md)  
**Audit Register:** [PAPER_TRAIL_AND_LESSONS_LEARNT.md](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/docs/PAPER_TRAIL_AND_LESSONS_LEARNT.md)

---

## 1. Strategic Assessment of Your Verification Logic

Your five-stage verification-to-sizing sequence is physically rigorous and matches aerospace electromagnetic actuator qualification practice. Pairing **nonlinear stationary DC bias** with **small-signal frequency-domain perturbation (`0.1 Hz – 2 kHz`)** lets you verify laminations, incremental inductance, eddy-current losses, and $1\text{ kHz}$ control phase margins *without* waiting days for 3D nonlinear time-stepping transients:

```mermaid
flowchart LR
    A["1. Compumag Benchmarks<br/>(TEAM 20, 23 + TEAM 15, 21)"] --> B["2. Solver & Lamination Physics<br/>(DC Bias + 1 kHz Freq Perturbation)"]
    B --> C["3. NAL 60cm MSBS Check<br/>(ICAS 2004 Field, Gradient & Lag)"]
    C --> D["4. Yoke Material Trade Study<br/>(Solid Iron vs SiFe vs MuMETAL)"]
    D --> E["5. ICL MSBS Sizing<br/>(Response Package + Allocator)"]
```

> [!IMPORTANT]
> **Executive Takeaway:** Your nonlinear iron pull (`TEAM 20`, $<1.8\%$ pull error) and coil–magnet 3D force (`TEAM 23`, $0.68\%$ match to Ansys `VM270`) are already validated in COMSOL 6.4. However, campaigns `v7`–`v12` became locked onto a 2-pole circular bench surrogate (`RoundYoke`) driven with **MuMETAL** at $16{,}160\text{ A}\cdot\text{turns}$ ($67\%$ of pole saturated $>0.75\text{ T}$) using piecewise-linear ($C^0$) B–H tables. The framework is now reorganized under [COMSOL/](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL) on branch `comsol/dev` so we can close solver tuning and return immediately to `TEAM 15/21`, the 10-coil NAL benchmark, and ICL MSBS sizing.

---

## 2. What Has Been Accomplished, Why, and Key Progress

| Phase & Versions | Objective ("Why") | Accomplished Results & Conclusions |
| :--- | :--- | :--- |
| **Pre-Campaign Foundations (`May–Nov 2026`)** | Establish MATLAB wrench/query tools, domain sizing, and 10-coil NAL model. | • Defined **Validated COMSOL Response Package + Offline Current Allocator** architecture ([MSBS_Magnetic_Circuit_Architecture_Review.md](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/docs/architecture/MSBS_Magnetic_Circuit_Architecture_Review.md)) and flagged the ZYX Euler rotation mismatch between `msbs_requirement_tool` and `MagCalc`.<br/>• Proved air-domain invariance ($R = 76.025\text{ m}\Omega$, $L = 4.808\text{ mH}$ within $<0.01\%$ above $200\text{ mm}$).<br/>• Built 10-coil [NAL_Lift.java](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/src/models/NAL_Lift.java), whose 2-hour `FGMRES` stall triggered the `v1`–`v12` audit. |
| **Winding Geometry & Constant-$\mu_r$ Controls (`v1`–`v5`)** | Test whether homogenized multiturn corner anomalies (`eCoil`) caused the stationary stall. | • **2 segregated passes** (`segiter = 2`) in `Coil Geometry Analysis` outperformed 6, 8, or 12 passes ($5.25\%$ flux spread, $0.015\%$ bulk reverse share).<br/>• **Outer-only `R30` fillets** eliminated section backflow ($0\%$) while keeping the inner core bore intact; mixed local sizing ($4.5\text{ mm}$ corners / $7\text{ mm}$ straight) saved $41\%$ elements.<br/>• Constant-$\mu_r$ yokes ($\mu_r = 1 \dots 10^5$) all converged in $3\text{–}6\text{ min}$—proving **nonlinear B–H + linear solver coupling**, not coil preprocessing, caused the stall. |
| **Gauge Fixing & Direct vs. Iterative Solvers (`v6`–`v9.1`)** | Separate 3D nonlinear equations on `RoundYoke` and compare `FGMRES` vs. `PARDISO`. | • Adding `GaugeFixingA` caused `FGMRES + AuxiliarySpaceAMG` to abort (`Zero on diagonal`, `C0`), whereas **Direct `PARDISO`** factored the identical $2.47\text{M}$-DOF gauged linear system cleanly (`C1`).<br/>• Switching to **first-order $\mathbf{A}$** (quadratic geometry) reduced DOFs to $430{,}779$ ($\sim 9.9\text{ GB}$ RAM). |
| **MuMETAL vs. Soft Iron & Strict Stopping (`v10`–`v11`)** | Reach full $80.8\text{ A}$ convergence, check strict residuals, and test material laws. | • Cold 100-row `N1` ($70\text{ min}$, row 73), current-ramped `N2` ($196\text{ min}$), and strict-criterion restart `strict_checkpoint` all agreed to **$0.000087\%$** on the $9\text{ mm}$ mesh.<br/>• At $16{,}160\text{ AT}$, **$67\%$ of the MuMETAL pole saturates $>0.750\text{ T}$** ($\mu_{r,\text{diff}} \to 1$).<br/>• **Soft Iron (`v11`):** Converged cold in **3 Newton rows ($11.8\text{ min}$)** at mean $|B| = 1.023\text{ T}$ ($<0.02\%$ $>1.6\text{ T}$), raising pole flux by **$+35.3\%$**. |
| **Compumag `TEAM 20` & `TEAM 23` (`v10`–`v11`)** | Validate nonlinear iron force/field and 3D coil–PM force against experiment. | • **`TEAM 20`:** Axial pull within **$0.5\text{–}1.8\%$** ($0.82\%$ refined); center-gap & steel section $B_z$ within $<3\%$; gap-edge corner `P2` $13\text{–}19\%$ low.<br/>• **`TEAM 23`:** Matched Ansys `VM270` Large SmCo ($50\text{ mA}$) to **$0.68\%$**, with **$0.06\%$** reciprocity between coil Lorentz and zero-corrected magnet Maxwell stress; $100\text{ mA}$ sweep within **$-1.6\%$**. |
| **Quadratic Follow-Up (`v12` + Dec 12 Logs)** | Test 3D quadratic $\mathbf{A}$ without a 60-min timer. | • 2D axisymmetric quadratic MuMETAL converged in **19 s**.<br/>• Post-report overnight logs ([NAL_v12_postreport_final_summary.csv](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/results/nal_campaigns/NAL_v12_postreport_final_summary.csv)): 3D `20 mm` quadratic `PARDISO` ran **7 h 15 m** and failed at the 100-row cap (`damping = 0.00785`, `LinErr = 4.2e-16`); `27 mm` out-of-core terminated at row 25 (`damping = 0.0042`). |

---

## 3. Deep-Dive Answers to Your Solver & Physics Questions

### 3.1 Why MuMETAL Stalled `FGMRES` Differently From `PARDISO`—And What `piecewisecubic` Fixes

Every nonlinear magnetostatic solve has **two nested loops**:
1. **Outer Nonlinear Newton–Raphson Loop:** Updates vector potential $\mathbf{u}_{k+1} = \mathbf{u}_k + \alpha_k \Delta\mathbf{u}$ using damping factor $\alpha_k \in (0, 1]$ until residual $\|\mathbf{R}(\mathbf{u})\| \approx 0$.
2. **Inner Linear Solve:** Solves the tangent Jacobian matrix $\mathbf{J}(\mathbf{u}_k)\Delta\mathbf{u} = -\mathbf{R}(\mathbf{u}_k)$ at step $k$.

`FGMRES` and `PARDISO` only replace the **inner linear solver**, and they failed for completely distinct mathematical reasons:

- **Why `FGMRES + AuxiliarySpaceAMG` Failed (Inner Linear Breakdown):**
  1. *When Gauged (`GaugeFixingA`, `v9` `C0`):* Adding divergence gauge fixing introduces a scalar Lagrange multiplier $\psi$, turning $\mathbf{J}_k$ into an **indefinite $2\times 2$ saddle-point matrix** $\begin{bmatrix}\mathbf{K}_{AA} & \mathbf{B}^T \\ \mathbf{B} & \mathbf{0}\end{bmatrix}$ with explicit **zeros on the $\psi\psi$ diagonal**. `Auxiliary-Space AMG` (Hiptmair–Xu curl-curl preconditioner with SOR smoothers) assumes a positive-diagonal symmetric positive semi-definite curl-curl matrix; encountering the zero diagonal block, it immediately aborts (`Zero on diagonal`).
  2. *When Ungauged (`v1`–`v8`, and `v9/v10` smooth-law `D1/D2`):* Without `GaugeFixingA`, $\nabla\times(\cdot)$ has a massive **gradient nullspace** ($\nabla\phi$, one mode per mesh node). `FGMRES` can only converge on an ungauged singular matrix if (a) every residual remains strictly divergence-free and (b) the `AMS` preconditioner remains spectrally equivalent to $\mathbf{J}_k$. Once saturation starts, the Jacobian uses the **anisotropic differential reluctivity tensor**:
     $$\boldsymbol{\nu}_{\text{diff}}(\mathbf{B}) = \frac{\partial\mathbf{H}}{\partial\mathbf{B}} = \nu_s(|\mathbf{B}|)\,\mathbf{I} + \big(\nu_d(|\mathbf{B}|) - \nu_s(|\mathbf{B}|)\big)\,\hat{\mathbf{B}}\otimes\hat{\mathbf{B}}$$
     Across the MuMETAL knee, differential permeability plunges from $\sim 985{,}000$ (low field) and $1{,}415$ (pre-knee) down to $\sim 1$—creating a **$10^6\times$ spatial contrast** and severe directional anisotropy ($\nu_d / \nu_s \gg 10^3$). Standard nodal `AMS` + point-SOR loses preconditioning effectiveness under $10^6\times$ anisotropic jumps, so `FGMRES` stagnates (`LinErr ~ 400` after $11{,}778$ iterations), feeding corrupted search directions to Newton.

- **Why `PARDISO + GaugeFixingA` Solved the Inner System—Yet Still Stalled on Fine/Quadratic MuMETAL (Outer Newton Breakdown):**
  - `PARDISO` performs sparse direct supernodal $LU$ factorization with pivoting. Indefinite zero-diagonal gauge blocks (`psi`) and $10^6\times$ permeability jumps pose **zero difficulty** to pivoted direct $LU$: `PARDISO` solved every inner linear step to machine precision (`LinErr ~ 10^-16 to 10^-11`).
  - **Why did `v11` (`mesh_7`, `mesh_6`) and `v12` (`p2_20_pardiso_same_mesh`) still stall for 7+ hours?** Because the MuMETAL B–H table used **`interp = "linear"`** with **30+ tightly packed knots spaced every $\Delta B \approx 54\text{ }\mu\text{T}$ (`0.000054 T`)** around $0.7527\text{ T}$!
  - Newton's method relies on Taylor linearization $\mathbf{R}(\mathbf{u}_k + \alpha\Delta\mathbf{u}) = \mathbf{R}(\mathbf{u}_k) + \alpha\mathbf{J}(\mathbf{u}_k)\Delta\mathbf{u} + \mathcal{O}(\alpha^2)$, which requires $\mathbf{R}(\mathbf{u})$ to be **$C^1$-continuous** (meaning $B(H)$ must have a continuous derivative $\mathrm{d}B/\mathrm{d}H$). With `interp = "linear"`, $\mathrm{d}H/\mathrm{d}B$ is a **discontinuous staircase** jumping at every $54\text{ }\mu\text{T}$ knot! *(By contrast, `Soft Iron` in `v11` also used `linear`, but at $|B| \approx 1.02\text{ T}$ almost the entire pole sat smoothly inside $0.1\text{ T}$-wide knots with only a mild $6\times$ slope change, converging in 3 steps!)* On fine or quadratic MuMETAL meshes, thousands of Gauss quadrature points chatter back and forth across $54\text{ }\mu\text{T}$ slope discontinuities on every trial step, causing residual spikes and forcing Newton damping down to $\alpha_k \approx 0.004\text{–}0.007$ until the 100-row budget runs out.
  - **What `piecewisecubic` Fixes (and Does Not Fix):** Switching to **`piecewisecubic`** (COMSOL's shape-preserving monotonic cubic interpolation) makes $B(H) \in C^1$, giving a **continuous Jacobian $\mathbf{J}(\mathbf{u})$** and eliminating knot-chatter damping stalls for **`PARDISO`**. It will *not* allow `FGMRES` to work *with* `GaugeFixingA` (zero diagonal remains), and as `D1/D2` showed, ungauged `FGMRES+AMS` can still struggle under extreme nonlinear anisotropy even on smooth curves.

- **Solver Recommendation & Decision Protocol Going Forward:**
  - **Yes, your intuition is right:** Direct `PARDISO` is **far more robust** (immune to saddle-point zeros and $10^6\times$ material jumps, and ideal for `Frequency-Domain, Perturbation` where complex indefinite matrices arise), at the cost of $\mathcal{O}(N^{1.5}\text{–}N^2)$ RAM growth in 3D ($\sim 10\text{ GB}$ at $430\text{k}$ DOFs; $\sim 21\text{ GB}$ at $654\text{k}$ quadratic DOFs; $>48\text{ GB}$ above $2\text{M}$ DOFs).
  - **Primary Strategy:** Use **$1/4$ or $1/2$ symmetry** wherever layout/excitation permits + **First-order $\mathbf{A}$** (with a locally refined working-volume air box) + **`GaugeFixingA` + `PARDISO` + `piecewisecubic` B–H**. Under $1/4$ symmetry, even a fine $4\text{–}5\text{ mm}$ 10-coil MSBS mesh stays under $500\text{k}\text{–}800\text{k}$ DOFs ($8\text{–}16\text{ GB}$ RAM) and solves fast and reliably in `PARDISO`.
  - **A/B Benchmark Gate for Large Full-3D Asymmetric Cases (`T-102` in [TODO.md](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/TODO.md)):** Using [RoundYokeDiagnostic.java](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/src/models/RoundYokeDiagnostic.java) with `piecewisecubic` Silicon Steel at $400\text{k}$ and $1.2\text{M}$ DOFs, run `pardiso_iron_*` vs. ungauged `fgmres_iron_*`. Adopt `FGMRES+AMS` **only** for full-3D asymmetric attitude checks exceeding $1.2\text{M}$ DOFs ($>24\text{ GB}$ RAM) *if* it matches `PARDISO` within $<0.1\%$ field and $<0.2\%$ gradient error in less wall time.

---

### 3.2 Detailed Guidance: Why Laminations Change Purely Stationary (DC) Magnetics

At strictly DC ($\omega = 0$, $\partial\mathbf{A}/\partial t = \mathbf{0}$), induced eddy currents are identically zero ($\mathbf{J}_e = \mathbf{0}$), so electrical conductivity $\sigma$ disappears completely from Ampère's law ($\nabla\times\mathbf{H} = \mathbf{J}_{\text{coil}}$). **Why, then, does laminating a core still alter a purely stationary DC simulation?**

Because a laminated stack is a **periodic geometric composite** of ferromagnetic sheets (thickness $d_{\text{fe}}$, permeability $\mu_{\text{fe}}(B_{\text{fe}})$) alternating with non-magnetic insulation coatings and microscopic surface-roughness air films (total non-magnetic thickness $d_{\text{ins}}$, permeability $\mu_0$), parameterized by the **stacking (packing) factor**:
$$k_s = \frac{d_{\text{fe}}}{d_{\text{fe}} + d_{\text{ins}}} \in [0.90,\, 0.97]$$

Applying Maxwell's interface boundary conditions across one lamination period ($H_{\parallel}$ continuous tangentially; $B_{\perp}$ continuous normally) yields a strongly **anisotropic 3D DC constitutive tensor**:

1. **In-Plane Flux (Parallel to Lamination Sheets — Parallel Permeances):**
   $$B_{\parallel}(H_{\parallel}) = k_s\,B_{\text{fe}}(H_{\parallel}) + (1 - k_s)\,\mu_0 H_{\parallel} \quad \Longrightarrow \quad \mu_{\parallel}(H_{\parallel}) = k_s\,\mu_{\text{fe}}(H_{\parallel}) + (1 - k_s)\,\mu_0$$
   - **DC Effect 1 (Early Saturation Reduction):** Because the $(1 - k_s)$ insulation volume carries almost zero flux ($\mu_0 H$), all magnetic flux is squeezed into the $k_s$ steel fraction ($B_{\text{fe}} \approx B_{\parallel} / k_s$). Consequently, **effective saturation flux density drops by $(1 - k_s)$** (e.g., $5\text{–}8\%$ lower saturation knee current and peak force ceiling).
   - **DC Effect 2 (Slight Low-Field Reluctance Increase):** In-plane core reluctance rises by $1/k_s$ (minor in wide-gap open MSBS circuits, noticeable in closed low-gap return paths).

2. **Through-Plane Flux (Normal to Lamination Sheets — Series Reluctances!):**
   $$H_{\perp}(B_{\perp}) = k_s\,H_{\text{fe}}(B_{\perp}) + (1 - k_s)\,\frac{B_{\perp}}{\mu_0} \quad \Longrightarrow \quad \mu_{r,\perp} = \frac{1}{(1 - k_s) + \dfrac{k_s}{\mu_{r,\text{fe}}}}$$
   - **DC Effect 3 (Massive 3D Normal-Permeability Collapse):** Even when the steel has $\mu_{r,\text{fe}} = 5{,}000$, a standard $k_s = 0.95$ stack ($5\%$ insulation/air) collapses normal relative permeability to:
     $$\mu_{r,\perp} = \frac{1}{0.05 + 0.95/5000} \approx \mathbf{19.9} \quad (\text{a } \mathbf{250\times} \text{ drop!})$$
   - **Why This Matters in a 3D MSBS Yoke:** Unlike a planar 2D transformer where flux stays 100% inside the sheet plane, a 3D MSBS has poles meeting a shared perimeter yoke from orthogonal axes plus 3D fringing around pole tips. If flux from a top/bottom lift pole enters a horizontal yoke beam *perpendicular* to its lamination planes, every inter-sheet coating acts in series like a **distributed macroscopic air gap** of thickness $(1 - k_s) L_{\perp}$ (e.g. $0.05 \times 60\text{ mm} = 3\text{ mm}$ of pure air gap inside the yoke!), visibly reducing **DC self/mutual inductance $L_{\text{DC}}$** and **redirection of 3D leakage/fringing flux**. Modelling anisotropic homogenized DC permeability immediately guides how yoke corners and pole-to-yoke joints must be stacked and mitered!

---

### 3.3 Frequency Selection Rationale for Your $1\text{ kHz}$ MSBS Control System

With a planned **$f_s = 1\text{ kHz}$ digital control loop** ($T_s = 1\text{ ms}$), choosing test frequencies arbitrarily wastes insight. Instead, the test frequencies are dictated by the intersection of **sampled-data control theory** and **electromagnetic skin-depth physics**:

1. **Sampled-Data Control Loop Bandwidths ($f_s = 1000\text{ Hz}$):**
   - **Nyquist Frequency:** $f_{\text{Nyq}} = f_s / 2 = \mathbf{500\text{ Hz}}$ (hard upper ceiling of unaliased discrete-time plant dynamics).
   - **Zero-Order-Hold (ZOH) Sample Delay:** A $1\text{ kHz}$ loop introduces effective time delay $\tau_{\text{d}} \approx \frac{1}{2}T_s \text{ to } T_s$ ($0.5\text{–}1.0\text{ ms}$), consuming $18^\circ\text{–}36^\circ$ of phase margin at $100\text{ Hz}$ and $36^\circ\text{–}72^\circ$ at $200\text{ Hz}$.
   - **Inner Current / Hall-Field Feedback Loop (`100 – 250 Hz`):** As Sawada et al. (ICAS 2004, §2.4.3) demonstrated, fast MSBS stabilization uses an inner current/field loop crossing over around $f_s/10 \text{ to } f_s/4$ (**$100\text{–}250\text{ Hz}$**). Any extra eddy-current phase lag $\angle(\tilde{B}/\tilde{I})$ in this band directly erodes inner-loop stability margin!
   - **Outer 6-DOF Rigid-Body Position/Attitude Loop (`DC – 50 Hz`):** Rejects unsteady aerodynamic wake/vortex shedding and tracks dynamic pitch/heave waveforms ($f_s / 20 = 50\text{ Hz}$).

2. **Electromagnetic Diffusion / Skin-Depth Corner Frequencies ($f_c$, where $\delta = \sqrt{2/(\omega\mu\sigma)}$ equals half-thickness):**
   $$f_c = \frac{4}{\pi\,\mu_0\,\mu_r\,\sigma\,d^2}$$
   - **Solid $90\text{ mm}$ Iron Core/Yoke** ($d = 90\text{ mm}, \mu_r \approx 2{,}000, \sigma \approx 2\times 10^6\text{ S/m}$): **$f_{c,\text{solid}} \approx 0.04\text{–}0.15\text{ Hz}$**! Macro-eddy shielding begins below $1\text{ Hz}$ (matching JAXA/NAL's measured $0.49\text{ Hz}$ lag pole in ICAS 2004 Eq. 12!).
   - **Laminated $0.35\text{ mm}$ Unsaturated MuMETAL** ($d = 0.35\text{ mm}, \mu_r \approx 50{,}000, \sigma = 1.67\times 10^6\text{ S/m}$): **$f_{c,\text{MuMETAL}} \approx 83\text{ Hz}$**! Even thin $0.35\text{ mm}$ MuMETAL sheets begin suffering intra-lamination skin-effect inductance roll-off and phase lag **right inside your $100\text{–}250\text{ Hz}$ inner control loop**!
   - **Laminated $0.50\text{ mm}$ vs. $0.35\text{ mm}$ NGO Silicon Steel** ($\mu_r \approx 3{,}000, \sigma \approx 2\times 10^6\text{ S/m}$): **$f_{c,0.50\text{mm}} \approx 675\text{ Hz}$** and **$f_{c,0.35\text{mm}} \approx 1{,}380\text{ Hz}$**—keeping intra-sheet flux uniform across the entire $500\text{ Hz}$ Nyquist band!

3. **Resulting 14-Point Log-Spaced Frequency Sweep (`0.1 Hz – 2000 Hz`, ~3 points/decade):**

| Band | Test Frequencies (Hz) | Physical & Control-Design Purpose |
| :--- | :--- | :--- |
| **I. Quasi-Static & Solid Diffusion** | `0.1, 0.2, 0.5, 1, 2` | Verifies $f \to 0$ asymptotic agreement with static differential inductance $L_{\text{diff,DC}}$ and captures solid-yoke/tunnel-wall macro-eddy diffusion onset. |
| **II. Outer 6-DOF Body Loop** | `5, 10, 20, 50` | Characterizes force-per-ampere gain, phase lag, and amplifier $V = |R + j\omega L|I$ voltage demand across active model motion frequencies. |
| **III. Inner Loop to Nyquist** | `100, 200, 500` | Spans inner current/field loop crossover up to the $500\text{ Hz}$ Nyquist limit; exposes unsaturated MuMETAL intra-sheet skin effect ($\sim 83\text{ Hz}$). |
| **IV. Sampling Rate & Roll-Off** | `1000, 2000` | Evaluates plant attenuation at $f_s = 1\text{ kHz}$ and $2f_s$, capturing silicon-steel intra-sheet skin corners ($675\text{–}1380\text{ Hz}$) and constraining rational state-space pole-zero fits. |

---

### 3.4 Mathematical Justification & Academic Sources for `Stationary` + `Frequency-Domain, Perturbation`

#### Why Small-Signal Perturbation Around a DC Bias Is Physically Representative
An MSBS electromagnet suspends the wind-tunnel model against steady mean loads (gravity $mg$ + mean aerodynamic drag/lift/pitch) using a large static bias current $\mathbf{I}_0$, while the $1\text{ kHz}$ feedback controller superimposes dynamic stabilization perturbations $\delta\mathbf{I}(t) = \operatorname{Re}\{\delta\tilde{\mathbf{I}} e^{j\omega t}\}$. Starting from the full nonlinear transient magnetoquasistatic PDE:
$$\nabla \times \mathbf{H}\big(\nabla \times \mathbf{A}(\mathbf{x}, t)\big) + \boldsymbol{\sigma}\,\frac{\partial \mathbf{A}(\mathbf{x}, t)}{\partial t} = \mathbf{J}_s(\mathbf{x}, t)$$
expanding $\mathbf{A}(\mathbf{x}, t) = \mathbf{A}_0(\mathbf{x}) + \operatorname{Re}\{\delta\tilde{\mathbf{A}}(\mathbf{x}) e^{j\omega t}\}$ around the exact nonlinear DC bias solution $\nabla\times\mathbf{H}(\mathbf{B}_0) = \mathbf{J}_{s0}$ via a first-order Fréchet (Taylor) expansion gives:
$$\nabla \times \Big( \boldsymbol{\nu}_{\text{diff}}\big(\mathbf{B}_0(\mathbf{x})\big)\,\nabla \times \delta\tilde{\mathbf{A}} \Big) + j\omega\,\boldsymbol{\sigma}\,\delta\tilde{\mathbf{A}} = \delta\tilde{\mathbf{J}}_s + \mathcal{O}\big(\|\delta\mathbf{B}\|^2\big)$$

1. **Why a Standard Zero-Bias AC (`Frequency Domain`) Study Would Be Wrong:** A zero-bias linear AC solve evaluates permeability at $\mathbf{B}_0 = \mathbf{0}$ (initial permeability $\mu_i$), completely missing local DC saturation in pole necks and bridges! By contrast, `Stationary` $\to$ `Frequency-Domain, Perturbation` freezes the exact spatially inhomogeneous, anisotropic tangent reluctivity tensor $\boldsymbol{\nu}_{\text{diff}}(\mathbf{B}_0)$ at every Gauss point in the core (`Step 1`), and solves a **exact linear complex eddy-current problem** around that biased state (`Step 2`).
2. **How Intra-Lamination Skin Effect Above $f_{c,\text{lam}}$ Is Included Analytically:** While homogenized $\sigma_{\perp} = 0$ kills macro-eddy loops between sheets, micro-eddy currents *inside* each individual sheet of thickness $d$ follow the exact 1D Cauer/Stoll diffusion solution, multiplying in-plane differential permeability by the complex skin-effect factor:
   $$\tilde{\mu}_{\parallel}(\mathbf{B}_0, \omega) = k_s\,\mu_{d,\text{fe}}(\mathbf{B}_0)\,\frac{\tanh(\gamma d / 2)}{\gamma d / 2} + (1 - k_s)\mu_0, \qquad \gamma(\mathbf{B}_0, \omega) = \sqrt{j\omega\,\mu_{d,\text{fe}}(\mathbf{B}_0)\,\sigma_{\text{fe}}}$$
   At low frequencies ($|\gamma d| \ll 1$), $\operatorname{Re}\{\tilde{\mu}_{\parallel}\} \to k_s\mu_{d,\text{fe}}$ and $-\operatorname{Im}\{\tilde{\mu}_{\parallel}\}$ reproduces the exact classical eddy-current power loss density $p_{\text{eddy}} = \frac{\sigma_{\text{fe}} d^2}{24}\omega^2 |\delta\tilde{B}|^2$!
3. **Exact Validity Envelope (When to Run One Held-Out Transient Check):** The perturbation expansion is accurate whenever curvature variation across the AC swing satisfies $\frac{1}{2}\|\mathrm{d}^2 H / \mathrm{d}B^2\|\,\|\delta\mathbf{B}\| \ll \|\mathrm{d}H/\mathrm{d}B\|$ (typically $\delta I / I_0 \lesssim 10\text{–}15\%$ away from an abrupt saturation knee) and minor hysteresis loops remain narrow (soft silicon steel). For large-signal emergency slews crossing saturation, one held-out time-domain transient run on the finalist geometry bounds nonlinear harmonic distortion.

#### Supporting Academic Textbooks & Papers *(Chapter/Paragraph Pinpointing Tracked in `T-003` of [TODO.md](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/TODO.md))*
1. **Bastos, J. P. A., & Sadowski, N. (2003).** *Electromagnetic Modeling by Finite Element Methods*. CRC Press / Marcel Dekker. *(Covers 3D $\mathbf{A}$-formulations, Newton–Raphson differential reluctivity Jacobian tensor $\partial\mathbf{H}/\partial\mathbf{B}$, cubic-spline B–H curve smoothing requirements, and gauging; Chs. 4–8).*
2. **Bertotti, G. (1998).** *Hysteresis in Magnetism: For Physicists, Materials Scientists, and Engineers*. Academic Press. *(Ch. 12: rigorous physical derivation of iron loss separation into static hysteresis, classical intra-lamination $\sigma d^2 / 12$ eddy-current loss, and anomalous excess loss).*
3. **Stoll, R. L. (1974).** *The Analysis of Eddy Currents*. Clarendon Press, Oxford — alongside **Lammeraner, J., & Štafl, M. (1966)**, *Eddy Currents*, Iliffe Books. *(Classic derivation of 1D lamination skin-depth shielding, complex effective permeability $\tanh(\gamma d/2)/(\gamma d/2)$, and core diffusion time constants).*
4. **Dular, P., Gyselinck, J., Geuzaine, C., Sadowski, N., & Bastos, J. P. A. (2003).** *"A 3-D magnetic vector potential formulation taking eddy currents in lamination stacks into account"*, *IEEE Transactions on Magnetics*, 39(3), 1424–1427; and **Gyselinck, J., et al. (1999)**, *"Calculation of eddy currents and associated losses in electrical steel laminations"*, *IEEE Trans. Magn.*, 35(3), 1191–1194. *(Homogenization of laminated cores in 3D FEM without meshing individual sheets).*
5. **Bíró, O., & Preis, K. (1989).** *"On the use of the magnetic vector potential in the finite element analysis of three-dimensional eddy currents"*, *IEEE Transactions on Magnetics*, 25(4), 3145–3159; and **Hiptmair, R., & Xu, J. (2007)**, *"Nodal auxiliary space preconditioning in H(curl) and H(div) spaces"*, *SIAM Journal on Numerical Analysis*, 45(6), 2483–2509. *(Mathematical foundation of gauged saddle-point vs. ungauged `Auxiliary-Space AMG` 3D curl-curl solvers).*
6. **Bíró, O., Preis, K., & Richter, K. R. (1995/1996)** & **COMSOL Multiphysics 6.4 *AC/DC Module User's Guide*** (*"Small-Signal Analysis, Frequency-Domain Perturbation"* & *"Harmonic Perturbation / Differential Inductance"*). *(Formal FEM linearization of $\mathbf{H}(\mathbf{B})$ around a converged nonlinear magnetostatic bias).*
7. **Sawada, H., Suda, S., & Kunimasu, T. (2004).** *"NAL 60cm Magnetic Suspension and Balance System"*, *24th ICAS Congress*, Paper ICAS 2004-3.1.2 (`182.PDF`); and **Britcher, C. P., & Groom, N. J.** (NASA Langley MSBS dynamic electromagnet/eddy-current modelling reports). *(Experimental proof of eddy-current transfer-function lag poles in large iron-yoke wind-tunnel MSBS coils).*

---

## 4. Critique of Past Development Procedure & Implemented Fixes (`v1.0.0`)

*(Note: In the previous draft of Critique 3, a multilingual tokenization typo slipped in—`数十`, meaning "dozens of"—which has been corrected below.)*

1. **Surrogate Drift (`v7`–`v12`):** Six campaigns optimized `RoundYoke` without returning to the 10-coil `NAL_Lift` geometry. **Fix:** `RoundYoke` is now frozen solely as [RoundYokeDiagnostic.java](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/src/models/RoundYokeDiagnostic.java) for the Phase 1 solver gate (`T-101/T-102`).
2. **Piecewise-Linear B–H & Over-Driven MuMETAL:** Driving MuMETAL to $16{,}160\text{ AT}$ on $54\text{ }\mu\text{T}$-spaced `linear` knots caused multi-hour outer Newton stalls, while `mat3` carried an invalid $1.516\text{ T}$ `EffectiveBHCurve`. **Fix:** Default B–H interpolation is now `piecewisecubic` across [Invoke-ComsolJob.ps1](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/scripts/Invoke-ComsolJob.ps1) and [materials_catalog.json](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/config/materials_catalog.json).
3. **Folder Sprawl, Duplicated Scripts & 16.12 GB OneDrive Binary Bloat:** Storing dozens of multi-hundred-megabyte solved/unconverged `.mph` binaries (`16.12 GB` in `ChatGPT/Models`) and 8 copy-pasted `Invoke-V*Case.ps1` wrappers inside OneDrive created sync lag, 60 stale `.lock`/`.recovery`/`.asv` files, and orphaned `Running` status files. **Fix:** Cleaned all 60 stale lock/recovery/autosave files and exact duplicates; unified execution into [Invoke-ComsolJob.ps1](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/scripts/Invoke-ComsolJob.ps1) routing binaries to `C:/Bulk Data - No backup/COMSOL_Scratch`; provided [Move-OneDriveModelsToBulkArchive.ps1](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/scripts/Move-OneDriveModelsToBulkArchive.ps1) (`-WhatIf` supported) to move the 16.12 GB archive out of OneDrive on your command.
4. **Concurrent Memory Contention & Brittle GUI Entity IDs:** **Fix:** Added PID-verified mutex locking to `Invoke-ComsolJob.ps1` and mandated programmatic Named Selections (`selresult = "on"`) + $1/4$ symmetry for `T-301`.
5. **Missing Electrical & MATLAB Integration:** **Fix:** Standardized $R, L_{\text{diff}}(\omega), P_{\text{eddy}}(\omega)$ extraction and queued `T-501` (MATLAB ZYX rotation fix) in [TODO.md](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/TODO.md) and [todo.machine.json](file:///c:/Bulk%20Data%20-%20No%20backup/ICL_MSBS_GitHub/COMSOL/todo.machine.json).
