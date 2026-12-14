# ICL_MSBS_COMSOL_64_IMPLEMENTATION_MASTER_SPECIFICATION [SCHEMA:v1.0.0]

```yaml
spec_id: ICL-MSBS-COMSOL64-MASTER-SPEC-1.0.0
timestamp_utc: "2026-12-14T15:40:00Z"
target_runtime: "COMSOL Multiphysics 6.4.0.429 (win64) + Java API (JDK 11/17 internal) + MATLAB R2024b+ + Python 3.12"
git_repo_root: "C:/Bulk Data - No backup/ICL_MSBS_GitHub"
git_branch: "comsol/dev"
scratch_root: "C:/Bulk Data - No backup/COMSOL_Scratch"
archive_root: "C:/Bulk Data - No backup/COMSOL_Archive"
onedrive_contract_root: "C:/Users/'ej221'/OneDrive - Imperial College London/PhD/21 Design and Procurement/21-2 EM Coils/COMSOL"
audience: "Automated Coding Agents, Batch Compilers, Verification Harnesses, Exact Implementation Audit"
human_companion_doc: "COMSOL/docs/COMSOL_Progress_and_Strategy_Report.md"
```

---

## 0x01. GOVERNING_PDES_WEAK_FORMS_AND_LINEARIZATION_OPERATORS

### 1.1 Preprocessing: Homogenized Multiturn Coil Geometry Analysis (`CoilCurrentCalculation`, tag `ccc`)
Given bounded multiply-connected winding domain $\Omega_c \subset \mathbb{R}^3$ partitioned by internal non-slanted orthogonal input cut $\Gamma_{\text{in}}$ (unit normal $\mathbf{n}_{\text{in}}$), exterior insulation walls $\Gamma_{\text{wall}} = \partial\Omega_c$, turn count $N_c \in \mathbb{Z}^+$, wire cross-section $a_{\text{wire}}$, wire conductivity $\sigma_{\text{wire}}$, and coil current $I_c$:
- **Segregated Step 1 (`ccc1.s` potential):** Solve $\nabla \cdot (\nabla s) = 0$ in $\Omega_c$ subject to Dirichlet jump $[s]_{\Gamma_{\text{in}}} = 1$, $\mathbf{n}\cdot\nabla s = 0$ on $\Gamma_{\text{wall}}$; define raw direction $\mathbf{e}_0 = \nabla s / \|\nabla s\|$.
- **Segregated Step 2 (`ccc1.p`, `ccc1.lm` flux-conservation correction):** Enforce $\nabla\cdot\mathbf{e}_{\text{coil}} = 0$ and $\int_{\Gamma_{\text{in}}} \mathbf{e}_{\text{coil}}\cdot\mathbf{n}_{\text{in}}\,\mathrm{d}S = A_{\text{sec}}$ via scalar correction potential $p$ and Lagrange multiplier $\lambda_m$, iterated for **strictly `segiter = 2` passes** using direct factorization (`dDef = pardiso`). *(Empirical rule R-02: `segiter` $\in \{3,6,8,12\}$ exhibits non-monotonic corner drift on sharp/filleted prisms; `segiter = 2` minimizes section spread $\epsilon_F = \frac{\max_k F_k - \min_k F_k}{\bar{F}}$ and bulk reverse share.)*
- **Imposed Source Current Density & Lumped DC Resistance:**
  $$\mathbf{J}_s(\mathbf{x}) = N_c\,I_c\,\hat{\mathbf{e}}_{\text{coil}}(\mathbf{x}), \qquad \text{where } \int_{S_k} \hat{\mathbf{e}}_{\text{coil}}\cdot\mathbf{n}_k\,\mathrm{d}S = 1, \qquad R_{\text{DC},c} = \frac{N_c^2}{\sigma_{\text{wire}}\,f_{\text{fill}}}\int_{\Omega_c} \|\hat{\mathbf{e}}_{\text{coil}}(\mathbf{x})\|^2\,\mathrm{d}\Omega = \frac{N_c\,L_{\text{mean},c}}{\sigma_{\text{wire}}\,a_{\text{wire}}}$$

### 1.2 Step 1 — Nonlinear Magnetostatics (`Stationary`, tag `stat`)
State vector: $\mathbf{u}_0 = (\mathbf{A}_0, \psi_0) \in \mathcal{V}_h^{\text{curl}}(\Omega) \times \mathcal{Q}_h^1(\Omega)$ (when gauged) or $\mathbf{u}_0 = \mathbf{A}_0 \in \mathcal{V}_h^{\text{curl}}(\Omega)$ (when ungauged), with $\mathbf{B}_0 = \nabla\times\mathbf{A}_0$:
- **Gauged Mixed Saddle-Point Strong/Weak Residual ($\mathbf{R}(\mathbf{A}_0, \psi_0) = \mathbf{0}$):**
  $$\int_{\Omega} \mathbf{H}\big(\nabla\times\mathbf{A}_0\big)\cdot\big(\nabla\times\mathbf{v}\big)\,\mathrm{d}\Omega + \int_{\Omega} \psi_0\,\big(\nabla\cdot(\varsigma\mathbf{v})\big)\,\mathrm{d}\Omega - \sum_{c} \int_{\Omega_c} \mathbf{J}_{s0,c}\cdot\mathbf{v}\,\mathrm{d}\Omega = 0 \quad \forall \mathbf{v} \in \mathcal{V}_{h,0}^{\text{curl}}$$
  $$\int_{\Omega} \big(\nabla\cdot(\varsigma\mathbf{A}_0)\big)\,q\,\mathrm{d}\Omega = 0 \quad \forall q \in \mathcal{Q}_{h,0}^1$$
  where $\varsigma = 1\text{ A/m}$ (`GaugeFixingA` scaling parameter), outer boundary $\partial\Omega_{\infty}$ enforces $\mathbf{n}\times\mathbf{A}_0 = \mathbf{0}$ (`MagneticInsulation`) + $\psi_0 = 0$.
- **Exact Fréchet Tangent Jacobian Block Matrix at Newton Iterate $k$:**
  $$\mathbf{J}_k \Delta\mathbf{u}_k = \begin{bmatrix} \mathbf{K}_{AA}(\mathbf{B}_0^{(k)}) & \mathbf{G}^T \\ \mathbf{G} & \mathbf{0} \end{bmatrix} \begin{bmatrix} \Delta\mathbf{A}^{(k)} \\ \Delta\psi^{(k)} \end{bmatrix} = -\begin{bmatrix} \mathbf{R}_A^{(k)} \\ \mathbf{R}_\psi^{(k)} \end{bmatrix}$$
  where the curl-curl stiffness bilinear form contains the **rank-1-updated anisotropic differential reluctivity tensor** $\boldsymbol{\nu}_{\text{diff}}(\mathbf{B})$:
  $$\big[\mathbf{K}_{AA}(\mathbf{B})\big]_{ij} = \int_{\Omega} \big(\nabla\times\boldsymbol{\phi}_i\big)^T\,\boldsymbol{\nu}_{\text{diff}}(\mathbf{B})\,\big(\nabla\times\boldsymbol{\phi}_j\big)\,\mathrm{d}\Omega$$
  $$\boldsymbol{\nu}_{\text{diff}}(\mathbf{B}) \equiv \frac{\partial\mathbf{H}}{\partial\mathbf{B}} = \nu_s(\|\mathbf{B}\|)\,\mathbf{I}_3 + \Big(\nu_d(\|\mathbf{B}\|) - \nu_s(\|\mathbf{B}\|)\Big)\,\frac{\mathbf{B}\otimes\mathbf{B}}{\max(\|\mathbf{B}\|^2, \epsilon_B^2)}$$
  $$\nu_s(B) = \frac{H(B)}{B} = \frac{1}{\mu_0\,\mu_{r,\text{sec}}(B)}, \qquad \nu_d(B) = \frac{\mathrm{d}H(B)}{\mathrm{d}B} = \frac{1}{\mu_0\,\mu_{r,\text{diff}}(B)}$$
- **Strict Mathematical Conditions for Solver Stability:**
  1. **Zero-Diagonal Saddle-Point Breakdown of `AuxiliarySpaceAMG`:** The $(2,2)$ block of $\mathbf{J}_k$ is identically $\mathbf{0}$. Point-SOR / Jacobi pre-smoothers inside Hiptmair–Xu `AuxiliarySpaceAMG` divide by $\operatorname{diag}(\mathbf{J}_k)$ and fail immediately with `Zero on diagonal` whenever `GaugeFixingA` is active (`v9` `C0`). Direct pivoted supernodal $LU$ (`PARDISO`) pivots across $1\times 1 / 2\times 2$ blocks and solves $\mathbf{J}_k$ to $\|\mathbf{J}_k\Delta\mathbf{u}+\mathbf{R}_k\|/\|\mathbf{R}_k\| \sim 10^{-16}$.
  2. **Ungauged Nullspace & Anisotropy Breakdown of `FGMRES+AMS`:** Omitting $\psi_0$ leaves $\ker(\nabla\times) = \nabla\mathcal{Q}_h^1$ ($\dim = N_{\text{vertices}}$). Under MuMETAL saturation, $\max_\Omega \mu_{r,\text{diff}} / \min_\Omega \mu_{r,\text{diff}} \approx 9.85\times 10^5 / 1.005 \approx 10^6$ and local anisotropy ratio $\nu_d / \nu_s = \mu_{r,\text{sec}}/\mu_{r,\text{diff}} > 10^3$; nodal `AMS` loses spectral equivalence (`LinErr` plateaus near $400$).
  3. **$C^1$ Continuity Requirement on $H(B)$ (`piecewisecubic` vs `linear`):** Quadratic/superlinear damped Newton convergence requires $\mathbf{R}(\mathbf{u}) \in C^{1,1}$ (Lipschitz-continuous $\mathbf{J}(\mathbf{u})$, hence $H(B) \in C^{1,1}$ with strictly positive $\nu_d(B) > 0$). Under `interp = "linear"`, $H(B) \in C^0 \setminus C^1$; $\nu_d(B)$ is piecewise constant with jump discontinuities $[\![\nu_d]\!]_m$ at every knot $B_m$. In legacy `mat3` (`MuMETAL`), 30+ knots span $B \in [0.748, 0.764]\text{ T}$ with spacing $\Delta B_m \ge 54\text{ }\mu\text{T}$; Gauss quadrature points cross multiple discontinuities per trial step, violating Taylor remainder bounds and forcing damped Newton step length $\alpha_k \to 10^{-4}\text{–}10^{-3}$ for $\ge 100$ iterations (`v10` `N5`, `v11` `mesh_7/6`, `v12` `p2_20_pardiso_same_mesh`). Enforcing **`interp = "piecewisecubic"`** (COMSOL monotonic Hermite/PCHIP cubic) guarantees $H(B) \in C^1$ and continuous $\boldsymbol{\nu}_{\text{diff}}(\mathbf{B})$.

### 1.3 Anisotropic Lamination Homogenization Operators (DC & AC)
Let local lamination coordinate frame $(\hat{\mathbf{t}}_1, \hat{\mathbf{t}}_2, \hat{\mathbf{n}}_{\text{lam}})$ have rotation matrix $\mathbf{Q}_{\text{lam}}(\mathbf{x}) \in \mathrm{SO}(3)$ ($\hat{\mathbf{n}}_{\text{lam}}$ normal to sheet planes), sheet thickness $d_{\text{fe}}$, inter-sheet insulation thickness $d_{\text{ins}}$, stacking factor $k_s = d_{\text{fe}}/(d_{\text{fe}}+d_{\text{ins}}) \in (0,1]$, bulk steel law $B_{\text{fe}}(H)$, and bulk steel conductivity $\sigma_{\text{fe}}$:
- **DC Stationary Anisotropic Permeability / Reluctivity Tensor ($\omega = 0$):**
  $$\boldsymbol{\mu}_{\text{DC}}(\mathbf{H}_{\text{loc}}) = \mathbf{Q}_{\text{lam}}\,\operatorname{diag}\!\Big(\mu_{\parallel}(H_{\parallel}),\; \mu_{\parallel}(H_{\parallel}),\; \mu_{\perp}(B_{\perp})\Big)\,\mathbf{Q}_{\text{lam}}^T$$
  $$\mu_{\parallel}(H_{\parallel}) = k_s\,\mu_{\text{fe}}(H_{\parallel}) + (1 - k_s)\,\mu_0, \qquad B_{\text{sat,eff},\parallel} \approx k_s\,B_{\text{sat,fe}}$$
  $$\mu_{\perp}(B_{\perp}) = \frac{\mu_0}{(1 - k_s) + k_s\,\dfrac{\mu_0}{\mu_{\text{fe}}(B_{\perp})}} \xrightarrow{\mu_{\text{fe}}\gg\mu_0} \frac{\mu_0}{1 - k_s} \quad \big(k_s = 0.95 \implies \mu_{r,\perp} \approx 19.9\big)$$
- **AC Macro-Eddy Conductivity Tensor (Suppressing Inter-Sheet Currents):**
  $$\boldsymbol{\sigma}_{\text{lam}} = \mathbf{Q}_{\text{lam}}\,\operatorname{diag}\!\big(k_s\sigma_{\text{fe}},\; k_s\sigma_{\text{fe}},\; 0\big)\,\mathbf{Q}_{\text{lam}}^T \quad \big(\text{numerical regularization if needed: } \sigma_{\perp} = 10^{-6}\,\sigma_{\text{fe}} \text{ or } 1\text{ S/m}\big)$$
- **Intra-Sheet 1D Skin-Effect Complex Differential Permeability (Cauer / Stoll Analytical Closure for $f \lesssim 2\text{ kHz}$):**
  When $\sigma_{\text{lam}}$ suppresses inter-sheet loops on a coarse mesh ($h_{\text{mesh}} \gg d_{\text{fe}}$), micro-eddy shielding *within* each sheet of thickness $d_{\text{fe}}$ around local DC tangent tensor $\boldsymbol{\mu}_{d,\text{fe}}(\mathbf{B}_0)$ is governed by:
  $$\tilde{\mu}_{d,\parallel}(\mathbf{B}_0, \omega) = k_s\,\mu_{d,\text{fe}}(\mathbf{B}_0)\,\frac{\tanh\!\big(\gamma(\mathbf{B}_0,\omega)\,d_{\text{fe}}/2\big)}{\gamma(\mathbf{B}_0,\omega)\,d_{\text{fe}}/2} + (1 - k_s)\,\mu_0, \qquad \gamma(\mathbf{B}_0,\omega) = \sqrt{j\omega\,\mu_{d,\text{fe}}(\mathbf{B}_0)\,\sigma_{\text{fe}}}$$
  - **Skin-Depth Half-Thickness Cutoff Frequency ($\delta(f_c) = d_{\text{fe}}/2$):**
    $$f_{c,\text{lam}}(\mathbf{B}_0) = \frac{4}{\pi\,\mu_{d,\text{fe}}(\mathbf{B}_0)\,\sigma_{\text{fe}}\,d_{\text{fe}}^2}$$
  - **Bertotti 3-Term Volumetric Core Loss Density Post-Processor ($\text{W/m}^3$ under harmonic swing $|\delta\tilde{\mathbf{B}}_{\parallel}|$ at frequency $f = \omega/2\pi$):**
    $$p_{\text{core}}(\mathbf{x}, f) = k_s\left[ k_{\text{hyst}}\,f\,|\delta\tilde{B}_{\parallel}|^{\alpha_{\text{st}}} + \frac{\pi^2\,\sigma_{\text{fe}}\,d_{\text{fe}}^2}{6}\,f^2\,|\delta\tilde{B}_{\parallel}|^2\,\Phi_{\text{skin}}\!\left(\frac{d_{\text{fe}}}{\delta}\right) + k_{\text{exc}}\,f^{1.5}\,|\delta\tilde{B}_{\parallel}|^{1.5} \right]$$
    where $\delta = \sqrt{2/(\omega\mu_{d,\text{fe}}\sigma_{\text{fe}})}$ and $\Phi_{\text{skin}}(\xi) = \frac{3}{\xi}\frac{\sinh\xi - \sin\xi}{\cosh\xi - \cos\xi} \xrightarrow{\xi\ll 1} 1$.

### 1.4 Step 2 — Small-Signal Harmonic Perturbation (`FrequencyDomainPerturbation`, tag `linper`)
Linearizing $\nabla\times\mathbf{H}(\nabla\times\mathbf{A}) + \boldsymbol{\sigma}\partial_t\mathbf{A} = \mathbf{J}_s$ around converged DC state $\mathbf{A}_0$ under harmonic coil perturbation $\delta\tilde{\mathbf{J}}_s = \sum_c N_c\,\delta\tilde{I}_c\,\hat{\mathbf{e}}_{\text{coil},c}$ at angular frequency $\omega = 2\pi f$:
$$\int_{\Omega} \big(\nabla\times\mathbf{v}\big)^T\,\tilde{\boldsymbol{\nu}}_{\text{diff}}(\mathbf{B}_0, \omega)\,\big(\nabla\times\delta\tilde{\mathbf{A}}\big)\,\mathrm{d}\Omega + j\omega \int_{\Omega} \mathbf{v}^T\,\boldsymbol{\sigma}_{\text{lam}}\,\delta\tilde{\mathbf{A}}\,\mathrm{d}\Omega + \int_{\Omega} \delta\tilde{\psi}\,\nabla\cdot(\varsigma\mathbf{v})\,\mathrm{d}\Omega = \sum_{c} N_c\,\delta\tilde{I}_c \int_{\Omega_c} \hat{\mathbf{e}}_{\text{coil},c}\cdot\mathbf{v}\,\mathrm{d}\Omega$$
- **Validity Inequality:** Second-order Fréchet remainder satisfies $\|\mathbf{R}_2\| / \|\mathbf{R}_1\| \le \frac{1}{2}\sup_\Omega \frac{\|\partial^2\mathbf{H}/\partial\mathbf{B}^2\|}{\|\boldsymbol{\nu}_{\text{diff}}\|}\|\delta\tilde{\mathbf{B}}\| \le \epsilon_{\text{lin}}$ (target $\epsilon_{\text{lin}} \le 0.05$).
- **Small-Signal Terminal Impedance, Incremental Inductance, and Reflected Eddy-Current Resistance Matrix ($j, k \in \{1 \dots N_{\text{ch}}\}$):**
  Exciting channel $k$ with unit harmonic perturbation $\delta\tilde{I}_k = 1\text{ A}$ ($\delta\tilde{I}_{m\neq k} = 0$) and evaluating complex perturbed coil voltage $\delta\tilde{V}_j(\omega) = \operatorname{lindev}(\text{mf.VCoil\_}j)$:
  $$Z_{jk}(\omega) = \frac{\delta\tilde{V}_j(\omega)}{\delta\tilde{I}_k(\omega)} = R_{\text{DC},j}\delta_{jk} + \Delta R_{\text{eddy},jk}(\omega) + j\omega\,L_{\text{diff},jk}(\omega)$$
  $$L_{\text{diff},jk}(\omega) = \frac{\operatorname{Im}\{Z_{jk}(\omega)\}}{\omega}, \qquad R_{\text{eff},jk}(\omega) = \operatorname{Re}\{Z_{jk}(\omega)\}, \qquad P_{\text{eddy,total}}(\omega) = \frac{1}{2}\operatorname{Re}\!\left\{\int_{\Omega_{\text{core}}} \delta\tilde{\mathbf{J}}_e^*\cdot\boldsymbol{\sigma}^{-1}\delta\tilde{\mathbf{J}}_e\,\mathrm{d}\Omega\right\} + \int_{\Omega_{\text{core}}} p_{\text{core,sheet}}\,\mathrm{d}\Omega$$
- **Complex Field-to-Current Transfer Function at Probe/Magnet Location $\mathbf{p}$:**
  $$\mathbf{H}_{B,k}(\mathbf{p}, j\omega) = \frac{\operatorname{lindev}\!\big(\mathbf{B}(\mathbf{p})\big)}{\delta\tilde{I}_k} \in \mathbb{C}^3, \qquad \mathbf{H}_{G,k}(\mathbf{p}, j\omega) = \frac{\operatorname{lindev}\!\big(\nabla\mathbf{B}(\mathbf{p})\big)}{\delta\tilde{I}_k} \in \mathbb{C}^{3\times 3}$$

---

## 0x02. DIGITAL_CONTROL_1KHZ_FREQUENCY_GRID_SPECIFICATION

Target controller: discrete-time sampled-data loop at $f_s = 1000.0\text{ Hz}$ ($T_s = 1.0\times 10^{-3}\text{ s}$), Nyquist ceiling $f_{\text{Nyq}} = 500.0\text{ Hz}$, ZOH phase lag $\Delta\phi_{\text{ZOH}}(f) = -180^\circ \cdot (f / f_s)$ (`-9 deg @ 50 Hz`, `-18 deg @ 100 Hz`, `-36 deg @ 200 Hz`, `-90 deg @ 500 Hz`).

| Index | $f$ [Hz] | $\omega$ [rad/s] | $\Delta\phi_{\text{ZOH}}$ [deg] | $\delta_{\text{Fe}}$ ($\mu_r=2000,\sigma=2\text{MS/m}$) [mm] | $\delta_{\text{Mu}}$ ($\mu_r=50000,\sigma=1.67\text{MS/m}$) [mm] | Regime & Mandatory Check |
| ---: | ---: | ---: | ---: | ---: | ---: | :--- |
| 01 | `0.1` | `0.6283` | `-0.018` | `25.16` | `5.51` | Asymptotic DC gate: $|L_{\text{diff}}(0.1\text{ Hz}) - L_{\text{diff,stat}}|/L_{\text{diff,stat}} < 1\%$ (laminated); solid-yoke skin onset ($25\text{ mm} \sim W/4$). |
| 02 | `0.2` | `1.2566` | `-0.036` | `17.79` | `3.90` | Solid-core primary diffusion corner ($f_{c,\text{solid},90\text{mm}} \approx 0.12\text{–}0.20\text{ Hz}$). |
| 03 | `0.5` | `3.1416` | `-0.090` | `11.25` | `2.46` | Matches NAL 60cm MSBS lowest identified lag pole ($\omega = 3.09\text{ rad/s} \equiv 0.492\text{ Hz}$, Sawada ICAS 2004 Eq. 12). |
| 04 | `1.0` | `6.2832` | `-0.180` | `7.96` | `1.74` | Quasi-static aerodynamic trim & balance averaging boundary. |
| 05 | `2.0` | `12.566` | `-0.360` | `5.63` | `1.23` | Low-frequency heave/pitch rigid-body mode band. |
| 06 | `5.0` | `31.416` | `-0.900` | `3.56` | `0.78` | Active sting-free oscillation testing band. |
| 07 | `10.0` | `62.832` | `-1.800` | `2.52` | `0.55` | NAL optical Butterworth noise filter cutoff ($10\text{ Hz}$); solid iron skin depth $= 2.5\text{ mm}$. |
| 08 | `20.0` | `125.66` | `-3.600` | `1.78` | `0.39` | NAL secondary eddy-current lag pole vicinity ($\omega = 73.7\text{ rad/s} \equiv 11.73\text{ Hz}$). |
| 09 | `50.0` | `314.16` | `-9.000` | `1.13` | `0.25` | Upper ceiling of 6-DOF outer position/attitude loop ($f_s / 20$); max slew voltage check $V_{\text{pk}}$. |
| 10 | `100.0` | `628.32` | `-18.00` | `0.80` | `0.174` | Inner current/Hall-flux loop lower crossover ($f_s / 10$); **unsaturated $0.35\text{ mm}$ MuMETAL hits $\delta = d/2 = 0.175\text{ mm}$ skin corner ($83\text{ Hz}$)!** |
| 11 | `200.0` | `1256.6` | `-36.00` | `0.56` | `0.123` | Inner current/Hall-flux loop upper crossover ($f_s / 5$); phase-margin gate $\angle H_{B,k} > -15^\circ$ required. |
| 12 | `500.0` | `3141.6` | `-90.00` | `0.356` | `0.078` | **$1\text{ kHz}$ Nyquist Limit ($f_s / 2$)**: $0.50\text{ mm}$ SiFe approaches $\delta \approx 0.35\text{ mm} \sim d/2$ ($f_{c,0.50\text{mm}} \approx 640\text{–}675\text{ Hz}$). |
| 13 | `1000.0` | `6283.2` | `-180.0` | `0.252` | `0.055` | **Digital Sampling Frequency ($f_s$)**: $0.35\text{ mm}$ SiFe still below skin corner ($f_{c,0.35\text{mm}} \approx 1380\text{ Hz}$). |
| 14 | `2000.0` | `12566.` | `-360.0` | `0.178` | `0.039` | $2 f_s$ anti-aliasing / rational vector-fitting high-frequency pole-zero anchor ($\delta_{\text{Fe}} = 0.178\text{ mm} \approx d_{0.35\text{mm}}/2$). |

---

## 0x03. COMSOL_64_JAVA_API_EXACT_NODE_AND_PROPERTY_CONTRACT

All Java builders under `COMSOL/src/` MUST conform strictly to the following COMSOL 6.4.0.429 API property keys:

```java
// 3.1 COMPONENT, GEOMETRY SHAPE ORDER & INFINITE ELEMENTS
model.component().create("comp1", true);
model.component("comp1").geom().create("geom1", 3);
model.component("comp1").sorder("quadratic"); // 2nd-order isoparametric curved boundary mapping
// Named selections on EVERY solid & air-ROI primitive (FORBID hardcoded integer domain/face IDs):
geom.feature(tag).set("selresult", "on");
geom.feature(tag).set("selresultshow", "all");
// Optional Infinite Element shell on exterior air layer domains:
model.component("comp1").coordSystem().create("ie1", "InfiniteElement");
model.component("comp1").coordSystem("ie1").selection().named("geom1_airShell_dom");

// 3.2 TABULATED NONLINEAR B-H MATERIAL (MANDATORY piecewisecubic)
var bh = model.component("comp1").material(matTag).propertyGroup().create("BHCurve", "BHCurve", "B-H Curve");
bh.func().create("BH", "Interpolation");
bh.func("BH").set("table", bhTableStrings);       // Strictly monotonic H [A/m] -> B [T], starting at {"0","0"}
bh.func("BH").set("interp", "piecewisecubic");    // MANDATORY C^1 monotonic cubic; NEVER "linear" in production
bh.func("BH").set("extrap", "linear");            // Asymptotic high-field slope >= mu0
bh.func("BH").set("argunit", new String[]{"A/m"});
bh.func("BH").set("fununit", new String[]{"T"});
bh.func("BH").set("defineinv", true);             // Generates BH_inv(normBin)
bh.func("BH").set("defineprimfun", true);         // Generates magnetic coenergy BH_prim(normHin)
bh.set("normB", "BH(normHin)");
bh.set("normH", "BH_inv(normBin)");
bh.set("Wpm", "BH_prim(normHin)");
bh.addInput("magneticfield");
bh.addInput("magneticfluxdensity");
// ANISOTROPIC LAMINATED CONDUCTIVITY TENSOR (example: sheets in xy-plane, stacking normal = z):
model.component("comp1").material(matTag).propertyGroup("def").set("electricconductivity",
    new String[]{ks*sigmaFe+"[S/m]", "0", "0", "0", ks*sigmaFe+"[S/m]", "0", "0", "0", "0[S/m]"});

// 3.3 MAGNETIC FIELDS PHYSICS (tag: "mf", type: "InductionCurrents")
var mf = model.component("comp1").physics().create("mf", "InductionCurrents", "geom1");
mf.prop("ShapeProperty").set("order_magneticvectorpotential", 1); // P1 Nedelec edge elements

// 3.3a Homogenized Numeric Multiturn Coil + Small-Signal Harmonic Perturbation
var coil = mf.create("coil1", "Coil", 3);
coil.selection().named("geom1_coil1_dom");
coil.set("ConductorModel", "Multi");
coil.set("CoilType", "Numeric");
coil.set("ICoil", "I_dc_1");
coil.set("N", "N_turns_1");
coil.set("sigma", "5.998e7[S/m]");
coil.set("acoil", "a_wire_1");                    // Wire cross-sectional area [m^2] for exact mf.RCoil_1
coil.feature("ccc1").feature("ct1").selection().named("coil1_input_cut");
coil.feature("ccc1").feature("ct1").set("SlantedCut", false);
coil.create("hp1", "HarmonicPerturbation", 3);    // Small-signal AC perturbation subnode
coil.feature("hp1").set("ICoil", "dI_ac_1");      // e.g. "1[A]" on active perturbed channel, "0[A]" on others

// 3.3b Ferromagnetic Core Constitutive Feature
var core = mf.create("core1", "PassiveConductor", 3); // Or "AmpereLaw" with sigma tensor
core.selection().named("geom1_core_dom");
core.set("ConstitutiveRelationBH", "BHCurve");
core.set("normH_mat", "from_mat");

// 3.3c Permanent Magnet Linear Recoil Constitutive Feature
var mag = mf.create("mag1", "Magnet", 3);
mag.selection().named("geom1_magnet_dom");
mag.set("ConstitutiveRelationBH", "RemanentFluxDensity");
mag.set("mur_crel_BH_RemanentFluxDensity_mat", "userdef");
mag.set("mur_crel_BH_RemanentFluxDensity", new String[]{"mur_rec","0","0","0","mur_rec","0","0","0","mur_rec"});
mag.set("normBr_crel_BH_RemanentFluxDensity_mat", "userdef");
mag.set("normBr_crel_BH_RemanentFluxDensity", "Br_mag");
mag.set("DirectionMethod", "UserDefined");
mag.set("directionInput", new String[]{"mx_unit", "my_unit", "mz_unit"});

// 3.3d Explicit Divergence Gauge Fixing (ENABLE ONLY FOR DIRECT SOLVER PARDISO; OMIT FOR FGMRES+AMS)
var gauge = mf.create("gauge", "GaugeFixingA", 3);
gauge.selection().all();
gauge.set("psi0_scale", "1[A/m]");

// 3.3e Symmetry Plane Boundary Conditions (1/4 or 1/2 Domain Reduction)
// Flux TANGENT to symmetry plane (n . B = 0 <=> n x A = 0): default "MagneticInsulation"
// Flux NORMAL to symmetry plane (n x H = 0): "PerfectMagneticConductor"
var pmc = mf.create("pmc1", "PerfectMagneticConductor", 2);
pmc.selection().named("sym_plane_normal_flux");

// 3.4 THREE-STEP STUDY: COIL GEOMETRY -> STATIONARY DC BIAS -> FREQUENCY PERTURBATION
var std = model.study().create("std1");
std.setGenPlots(false);
std.create("ccc", "CoilCurrentCalculation");
std.create("stat", "Stationary");
var fdp = std.create("fdp", "FrequencyDomainPerturbation");
fdp.set("plist", "0.1 0.2 0.5 1 2 5 10 20 50 100 200 500 1000 2000");
fdp.set("punit", "Hz");
std.createAutoSequences("sol");

// 3.4a Solver 1: Coil Geometry Analysis (Strictly 2 Segregated Passes, Direct PARDISO)
model.sol("sol1").feature("s1").feature("se1").set("segiter", 2);
for (String step : model.sol("sol1").feature("s1").feature("se1").feature().tags()) {
  if ("SegregatedStep".equals(model.sol("sol1").feature("s1").feature("se1").feature(step).getType())) {
    model.sol("sol1").feature("s1").feature("se1").feature(step).set("linsolver", "dDef");
  }
}

// 3.4b Solver 2: Nonlinear Stationary DC Bias (Direct PARDISO, Both Stopping Criteria)
var s2 = model.sol("sol1").feature("s2");
s2.feature("fc1").set("maxiter", 100);
s2.feature("fc1").set("termonres", "both");       // Enforce BOTH solution update AND residual criteria
s2.feature("dDef").set("linsolver", "pardiso");
s2.feature("dDef").set("ooc", "auto");
s2.feature("fc1").set("linsolver", "dDef");

// 3.5 LUMPED ELECTRICAL & PERTURBATION EXTRACTION EXPRESSIONS
// Stationary DC: mf.RCoil_1, mf.ICoil_1, mf.PhiCoil_1 (flux linkage [Wb]), mf.Wk_tot (magnetic coenergy [J])
// Perturbation (with Compute Differential / lindev active on fdp solution):
//   Z_j = lindev(mf.VCoil_j) / lindev(mf.ICoil_k)
//   R_eff_jk = real(lindev(mf.VCoil_j) / lindev(mf.ICoil_k))
//   L_diff_jk = imag(lindev(mf.VCoil_j) / lindev(mf.ICoil_k)) / (2*pi*freq)
//   P_eddy_core = intop_core(mf.Qh)               // Cycle-averaged volumetric Joule dissipation in core [W]
```

---

## 0x04. COMPUMAG_AND_NAL_BENCHMARK_EXACT_PARAMETER_TABLES

### 4.1 Compumag `TEAM Problem 20` (3D Nonlinear Steel Center Pole & Yoke Force/Field — *VERIFIED*)
- **Symmetry:** $1/4$ domain ($x \ge 0, y \ge 0$); `MagneticInsulation` ($\mathbf{n}\times\mathbf{A}=\mathbf{0}$) on $x=0$ and $y=0$ symmetry planes; full pull multiplier $= 4$.
- **Exact Solid Coordinates ($\text{mm}$):**
  - `pole`: $[0, 12.5] \times [0, 5.0] \times [26.5, 125.0]$
  - `yoke` union: `base` $[0, 63.5]\times[0, 12.5]\times[0, 25.0]$ $\cup$ `arm` $[38.5, 63.5]\times[0, 12.5]\times[25.0, 125.0]$ $\cup$ `lip` $[13.5, 63.5]\times[0, 12.5]\times[125.0, 150.0]$ (air gap $g = 1.5\text{ mm}$ at $z \in [25.0, 26.5]$ and radial gap $1.0\text{ mm}$ at $x \in [12.5, 13.5]$).
  - `coil` ($1/4$ rounded rectangle): outer half-width $37.5$ ($R_{\text{out}} = 23.0$), inner half-width $19.5$ ($R_{\text{in}} = 5.0$), $z \in [26.7, 123.3]$ (section $18.0 \times 96.6\text{ mm}^2$), tangential current density $J = NI / (18\times 96.6\text{ mm}^2)$, drives $NI \in \{1000, 3000, 4500, 5000\}\text{ AT}$.
  - `forceBox` auxiliary air partition ($0.5\text{ mm}$ clearance): $[0, 13.0]\times[0, 5.5]\times[26.0, 125.5]$.
- **Observables & Achieved COMSOL 6.4 Baselines (`COMSOL/results/benchmarks/TEAM20_tables_4_to_6_comparison.csv`):**
  - Gap center `P1` $(0, 0, 25.75)\text{ mm}$: error $<0.4\%$ at $3000\text{–}5000\text{ AT}$ ($1.031\text{ T}$ vs $1.03\text{ T}$).
  - Gap corner `P2` $(12.5, 5.0, 25.75)\text{ mm}$: $0.646\text{ T}$ refined vs $0.74\text{ T}$ ($1 \times 2\text{ mm}^2$ Hall sensor active area average required for corner reconciliation).
  - Pole pull $F_z$: $8.01, 54.13, 73.69, 78.72\text{ N}$ (`B1`, $-0.50\%$ to $-1.75\%$) and $79.44\text{ N}$ (`B2` refined at $5000\text{ AT}$, $-0.82\%$ vs $80.1\text{ N}$).

### 4.2 Compumag `TEAM Problem 23` (Coil Repelling Permanent Magnet, Axial & 3D Lateral — *VERIFIED*)
- **Specimens:**
  - `Large_SmCo` (`Specimen A`): Coil $r_{\text{in}}=1.524\text{ mm}, r_{\text{out}}=1.9812\text{ mm}, L_c=1.524\text{ mm}, N=280$, spool end $0.127\text{ mm}$; Magnet $r_m=1.4986\text{ mm}, L_m=1.600\text{ mm}, B_r=1.02\text{ T}, H_c=720\text{ kA/m}$ ($\mu_{r,\text{rec}} = 1.1273$).
  - `Small_NdFeB` (`Specimen B`): Coil $r_{\text{in}}=0.762\text{ mm}, r_{\text{out}}=1.5875\text{ mm}, L_c=1.524\text{ mm}, N=280$, spool end $0.127\text{ mm}$; Magnet $r_m=0.800\text{ mm}, L_m=0.8128\text{ mm}, B_r=1.22\text{ T}, H_c=820\text{ kA/m}$ ($\mu_{r,\text{rec}} = 1.1840$).
- **Verification Gate (`Ansys VM270`, Large SmCo, $I=50\text{ mA}, \delta=0.234\text{ mm}$):** Target $11.282\text{ mN}$; achieved $11.2048\text{ mN}$ Lorentz, $-11.1978\text{ mN}$ zero-subtracted Maxwell stress ($0.062\%$ action-reaction discrepancy; $-0.68\%$ vs target).

### 4.3 Compumag `TEAM Problem 15` (AC Multiturn Coil Impedance $\Delta R, \Delta L$ Gate — *TO IMPLEMENT: `T-202`*)
- **Setup:** Circular air-cored multiturn pancake/solenoid probe coil scanning over a thick conducting aluminum alloy plate containing a rectangular slot; time-harmonic `Frequency Domain` solve.
- **Canonical TEAM 15 Coil A & Plate Parameters:**
  - Coil: $r_{\text{in}} = 6.15\text{ mm}$, $r_{\text{out}} = 12.4\text{ mm}$, length $L_c = 6.15\text{ mm}$, turns $N = 3790$, lift-off $z_{\text{lo}} = 0.88\text{ mm}$, frequencies $f \in \{900\text{ Hz}, 7000\text{ Hz}\}$.
  - Plate (`Al 2024`): thickness $12.22\text{ mm}$, $\sigma = 1.88\times 10^7\text{ S/m}$, $\mu_r = 1.0$; rectangular through/part-depth slot length $12.60\text{ mm}$, depth $5.00\text{ mm}$, width $0.28\text{ mm}$.
- **Acceptance Observable:** Impedance shift $\Delta Z(x_{\text{scan}}) = Z_{\text{slot}}(x_{\text{scan}}) - Z_{\text{unflawed}} = \Delta R(x_{\text{scan}}) + j\omega\Delta L(x_{\text{scan}})$; pass gate $|\Delta R_{\text{sim}} - \Delta R_{\text{exp}}| / |\Delta Z_{\max}| < 5\%$ and $|\Delta X_{\text{sim}} - \Delta X_{\text{exp}}| / |\Delta Z_{\max}| < 5\%$.

### 4.4 Compumag `TEAM Problem 21` (`P21b` Laminated Silicon-Steel Stack Loss Gate — *TO IMPLEMENT: `T-203`*)
- **Setup:** Two racetrack/rectangular excitation coils ($N = 300$ turns each, $50\text{ Hz}$ AC current $I_{\text{rms}} = 10\text{–}30\text{ A}$, parallel or opposing modes) adjacent to a **stack of 20 silicon-steel laminations** (or solid steel reference plate, `P21a`).
- **Lamination Stack Parameters (`P21b`):** Overall plate $130 \times 250\text{ mm}$, 20 sheets of NGO electrical steel thickness $d_{\text{fe}} = 0.50\text{ mm}$ (total thickness $\approx 10.5\text{ mm}$, $k_s \approx 0.952$), $\sigma_{\text{fe}} \approx 2.04\text{–}2.2\times 10^6\text{ S/m}$, nonlinear B–H table (`piecewisecubic`).
- **Acceptance Observable:** Compare homogenized anisotropic stack ($\boldsymbol{\mu}_{\text{DC/AC}}, \boldsymbol{\sigma}_{\text{lam}}$ + intra-sheet Bertotti/Cauer eddy loss) against published `TEAM 21` wattmeter total core/eddy loss $P_{\text{loss}}$ [W] and search-coil flux profiles (pass gate: total loss within $\pm 10\%$ of experimental mean across workshop submissions).

### 4.5 JAXA / NAL 60cm MSBS Full Benchmark Specification ([ICAS 2004 Paper 182](https://icas.org/icas_archive/ICAS2004/PAPERS/182.PDF) — *TO REFACTOR: `T-301..T-303`*)
- **Coordinate System (Sawada Fig. 1):** Origin $(0,0,0)$ at wind-tunnel test-section centroid ($600\times 600\text{ mm}$ cross-section, $1200\text{ mm}$ length); $+x$ upstream/axial (magnet dipole $\mathbf{M} = (M_x, 0, 0)^T$ along $x$), $+y$ starboard/lateral, $+z$ vertical upward.
- **Hardware Coil & Drive Specification (`Table 1` & `Table 2`, Sawada 2004):**
  - `Coils #0 (front, +x), #9 (rear, -x)`: Air-cored square drag coils, $620\times 620\text{ mm}$, $N_{\text{drag}} = 50$, $I_{\text{drag,FS}} = 220.0\text{ A}$ ($F_{x,\text{FS}} = 24.6\text{ N}$).
  - `Coils #1 (front top, +x,+z), #3 (front bot, +x,-z), #5 (rear top, -x,+z), #7 (rear bot, -x,-z)`: Iron-cored square coils connected to front/rear perimeter iron yokes, $200\times 200\text{ mm}$, $N_{\text{lift}} = 97 + 97 = 194$ turns (`200` sensitivity variant), $I_{\text{lift,FS}} = 80.8\text{ A}$ ($F_{z,\text{FS}} = 61.6\text{ N}$), $I_{\text{pitch,FS}} = 80.1\text{ A}$ ($N_{y,\text{FS}} = 14.7\text{ N}\cdot\text{m}$).
  - `Coils #2 (front +y), #4 (front -y), #6 (rear +y), #8 (rear -y)`: Iron-cored square side coils on front/rear perimeter yokes, $200\times 200\text{ mm}$, $N_{\text{side}} = 100$ turns, $I_{\text{side,FS}} = 98.5\text{ A}$ ($F_{y,\text{FS}} = 40.1\text{ N}$), $I_{\text{yaw,FS}} = 98.5\text{ A}$ ($N_{z,\text{FS}} = 9.1\text{ N}\cdot\text{m}$), steady independent roll range $\pm 60\text{ A}$.
  - `Reference Calibration Magnet`: Cylindrical Alnico 5, $\varnothing 55\text{ mm} \times 235\text{ mm}$ ($V = 5.5832\times 10^{-4}\text{ m}^3$, effective $M_x \approx 545\text{ A}\cdot\text{m}^2$).
- **Linear Mode Transformations (`Eq. 3` & `Eq. 4`, Sawada 2004 — Physical Dipole Sign Convention):**
  Define positive coil current $+I_k$ in COMSOL such that **front/rear top-bottom pairs** (`#1,#3` and `#5,#7`) produce $+B_z$ at their respective $x$-stations when $I_{\text{pitch}} > 0$, or opposite $B_z$ at $+x$ vs $-x$ under Lift wiring. Explicitly enforce physical field symmetries on the $1/4$ or $1/8$ domain:

  | Actuation Mode | Active Coils | Target Center Field $\mathbf{B}(0)$ | Target Center Gradient | $x=0$ Plane ($yz$) BC | $y=0$ Plane ($xz$) BC | $z=0$ Plane ($xy$) BC | Sawada ICAS 2004 Target Value |
  | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
  | **Lift ($I_{\text{lift}}$)** | `1, 3, 5, 7` | $\mathbf{0}$ | $\partial B_z / \partial x \neq 0$ | `MagIns` ($\mathbf{n}\times\mathbf{A}=0$, $B_x=0, B_z=0$? *Check:* $B_z$ is odd in $x \implies B_z(0)=0, B_x(0)\neq 0 \implies$ **`PMC`** on $x=0$!) | `MagIns` ($B_y=0$) | `PMC` ($B_z$ even in $z$, $\mathbf{n}\times\mathbf{H}=0$) | $\frac{\partial B_z}{\partial x\,\partial I_{\text{lift}}} \approx \mathbf{1.4\text{ mT/(A}\cdot\text{m)}}$ ($113\text{ mT/m} @ 80.8\text{ A}$) |
  | **Pitch ($I_{\text{pitch}}$)** | `1, 3, 5, 7` | $B_z(0) \neq 0$ | $\partial B_z / \partial x = 0$ | `MagIns` ($B_z$ even in $x$, $B_x(0)=0$) | `MagIns` ($B_y=0$) | `PMC` ($B_z$ even in $z$) | $\frac{B_z(0)}{I_{\text{pitch}}} \approx \mathbf{0.42\text{ mT/A}}$ ($33.6\text{ mT} @ 80.1\text{ A}$) |
  | **Drag ($I_{\text{drag}}$)** | `0, 9` | $B_x(0) = 0$ | $\partial B_x / \partial x \neq 0$ | `MagIns` ($B_x$ odd in $x \implies B_x(0)=0$) | `MagIns` ($B_y=0$) | `MagIns` ($B_z=0$) | $F_x = 24.6\text{ N} @ 220\text{ A} \implies \frac{\partial B_x}{\partial x\,\partial I_{\text{drag}}} \approx \mathbf{0.205\text{ mT/(A}\cdot\text{m)}}$ |
  | **Side ($I_{\text{side}}$)** | `2, 4, 6, 8` | $\mathbf{0}$ | $\partial B_y / \partial x \neq 0$ | `PMC` ($B_y$ odd in $x$) | `PMC` ($B_y$ even in $y$) | `MagIns` ($B_z=0$) | $F_y = 40.1\text{ N} @ 98.5\text{ A} \implies \frac{\partial B_y}{\partial x\,\partial I_{\text{side}}} \approx \mathbf{0.747\text{ mT/(A}\cdot\text{m)}}$ |
  | **Yaw ($I_{\text{yaw}}$)** | `2, 4, 6, 8` | $B_y(0) \neq 0$ | $\partial B_y / \partial x = 0$ | `MagIns` ($B_y$ even in $x$) | `PMC` ($B_y$ even in $y$) | `MagIns` ($B_z=0$) | $N_z = 9.1\text{ N}\cdot\text{m} @ 98.5\text{ A}$ |
  | **Roll ($I_{\text{roll}}$)** | `2, 4, 6, 8` | $\mathbf{0}$ | $\partial B_y / \partial y = -\partial B_z/\partial z$ | `MagIns` ($B_x(0)=0$) | `MagIns` ($B_y(0)=0$) | `MagIns` ($B_z(0)=0$) | $\frac{\partial B_y}{\partial y\,\partial I_{\text{roll}}} \approx \mathbf{-1.1\text{ mT/(A}\cdot\text{m)}}$ (Sawada Fig. 5) |

  *(CRITICAL SYMMETRY RULE: Verify every $1/4$ or $1/8$ symmetry BC assignment against a coarse full-3D linear solve at $\mu_r=1000$ to machine tolerance $<10^{-4}$ before launching fine nonlinear solves!)*
- **Dynamic Eddy-Current Benchmark Target (`Eq. 12`, Sawada 2004):**
  $$G_{c,y}(s) = \frac{\tilde{H}_{\text{side}}(s)}{\tilde{I}_{\text{side,cmd}}(s)} = \frac{1}{s/715 + 1}\cdot\frac{s/93.5 + 1}{s/73.7 + 1}\cdot\frac{s/3.71 + 1}{s/3.09 + 1}$$
  Pole/zero eddy-current diffusion pairs: $(p_1, z_1) = (0.4918, 0.5905)\text{ Hz}$, $(p_2, z_2) = (11.730, 14.881)\text{ Hz}$; electrical/driver pole $p_0 = 113.80\text{ Hz}$.

---

## 0x05. MATLAB_FRAME_RECONCILIATION_AND_WRENCH_ALLOCATION_CONTRACT

### 5.1 Unified Proper Rotation & Tensor Transformation Contract (`T-501`)
Let $\mathcal{F}_T$ be the fixed Wind-Tunnel / Assembly Frame and $\mathcal{F}_B$ be the Payload Body Frame (origin at Body CoM $\mathbf{p}_C \in \mathbb{R}^3$, intrinsic ZYX Euler angles $(\psi_{\text{yaw}}, \theta_{\text{pitch}}, \phi_{\text{roll}})$):
$$\mathbf{R}_{TB}(\psi, \theta, \phi) = \mathbf{R}_z(\psi)\,\mathbf{R}_y(\theta)\,\mathbf{R}_x(\phi) \in \mathrm{SO}(3), \qquad \mathbf{R}_{TB}^{-1} = \mathbf{R}_{TB}^T$$
- **Forward & Inverse Point Mapping (Replacing Broken `MagCalc/functs/coord_global2local.m` Negated-Euler Bug):**
  $$\mathbf{p}_T = \mathbf{p}_C + \mathbf{R}_{TB}\,\mathbf{p}_B, \qquad \mathbf{p}_B = \mathbf{R}_{TB}^T\,(\mathbf{p}_T - \mathbf{p}_C)$$
  *(NOTE: `MagCalc`'s existing `coord_local2global` solves $\mathbf{R}_{TB}^{-1}$ rather than multiplying by $\mathbf{R}_{TB}$, and `coord_global2local` applies $-\psi,-\theta,-\phi$ in unreversed order $(\mathbf{R}_z(-\psi)\mathbf{R}_y(-\theta)\mathbf{R}_x(-\phi) \neq \mathbf{R}_{TB}^T$ for compound rotations). Fix by storing explicit $\mathbf{R} \in \mathrm{SO}(3)$ everywhere and computing inverses exclusively via transpose $\mathbf{R}^T$.)*
- **Vector & Second-Rank Gradient Tensor Frame Transformation:**
  $$\mathbf{B}_T(\mathbf{p}_T) = \mathbf{R}_{TA}\,\mathbf{B}_A(\mathbf{p}_A), \qquad \mathbf{G}_T(\mathbf{p}_T) = \mathbf{R}_{TA}\,\mathbf{G}_A(\mathbf{p}_A)\,\mathbf{R}_{TA}^T, \qquad \big[\mathbf{G}\big]_{\alpha\beta} \equiv \frac{\partial B_\alpha}{\partial p_\beta}$$
  In source-free constant-permeability air ($\nabla\cdot\mathbf{B}=0, \nabla\times\mathbf{B}=\mathbf{0}$): $\operatorname{tr}(\mathbf{G}) = 0$ and $\mathbf{G} = \mathbf{G}^T$ ($\|\mathbf{G} - \mathbf{G}^T\|_F / \|\mathbf{G}\|_F$ serves as a mandatory FE gradient mesh-quality diagnostic; do NOT artificially symmetrize raw FE finite differences across material interfaces).

### 5.2 Multi-Dipole Wrench Matrix & Convex Dynamic Current Allocator (`T-502`)
For $M$ body-fixed permanent magnets with body-frame moments $\mathbf{m}_{B,j}$ and offsets $\mathbf{r}_{B,j}$ from CoM ($\mathbf{m}_{T,j} = \mathbf{R}_{TB}\mathbf{m}_{B,j}$, $\mathbf{r}_{T,j} = \mathbf{R}_{TB}\mathbf{r}_{B,j}$, $\mathbf{p}_{T,j} = \mathbf{p}_C + \mathbf{r}_{T,j}$) and $N_{\text{ch}}$ independent drive channels with per-ampere basis fields $\{\mathbf{b}_k(\mathbf{p}), \mathbf{g}_k(\mathbf{p})\}$ around bias $\{\mathbf{B}_0(\mathbf{p}), \mathbf{G}_0(\mathbf{p})\}$:
$$\mathbf{w}(\mathbf{q}, \mathbf{i}) = \begin{bmatrix}\mathbf{F}(\mathbf{q},\mathbf{i}) \\ \mathbf{M}_C(\mathbf{q},\mathbf{i})\end{bmatrix} = \mathbf{w}_0(\mathbf{q}) + \mathbf{W}(\mathbf{q})\,\mathbf{i}, \qquad \mathbf{W}(\mathbf{q}) \in \mathbb{R}^{6 \times N_{\text{ch}}}$$
$$\mathbf{W}_{:,k}(\mathbf{q}) = \sum_{j=1}^{M} \begin{bmatrix} \mathbf{g}_k(\mathbf{p}_{T,j})^T\,\mathbf{m}_{T,j} \\ \mathbf{m}_{T,j} \times \mathbf{b}_k(\mathbf{p}_{T,j}) + \mathbf{r}_{T,j} \times \big(\mathbf{g}_k(\mathbf{p}_{T,j})^T\,\mathbf{m}_{T,j}\big) \end{bmatrix}$$
- **Time-Coupled / Static Convex Quadratic Current Allocation QP over Trajectory $\{t_n\}_{n=1}^{N_t}$:**
  $$\min_{\{\mathbf{i}_n\}_{n=1}^{N_t}} \sum_{n=1}^{N_t} \Delta t_n\,\mathbf{i}_n^T\,\mathbf{R}_{\text{eff}}\,\mathbf{i}_n + \sum_{n=2}^{N_t} \frac{(\mathbf{i}_n - \mathbf{i}_{n-1})^T\,\mathbf{S}_{\text{slew}}\,(\mathbf{i}_n - \mathbf{i}_{n-1})}{\Delta t_n}$$
  subject to:
  $$\left|\big[\mathbf{w}_0(\mathbf{q}_n) + \mathbf{W}(\mathbf{q}_n)\mathbf{i}_n - \mathbf{w}_{\text{req},n}\big]_\alpha\right| \le \tau_{\text{wrench},\alpha} \quad (\alpha \in \mathcal{A}_{\text{ctrl}})$$
  $$-\mathbf{i}_{\max} \le \mathbf{i}_n \le \mathbf{i}_{\max}, \qquad -\mathbf{v}_{\max} \le \mathbf{R}_{\text{DC}}\,\mathbf{i}_n + \mathbf{L}_{\text{diff}}\,\frac{\mathbf{i}_n - \mathbf{i}_{n-1}}{\Delta t_n} \le \mathbf{v}_{\max}$$

---

## 0x06. SOLVER_DECISION_TREE_AND_HARD_ACCEPTANCE_GATES

```text
[START 3D ASSEMBLY JOB]
   │
   ├─► Can geometry + excitation exploit 1/2, 1/4, or 1/8 symmetry?
   │      ├─► YES ──► Apply exact MagIns / PMC symmetry BCs (verified vs coarse full-3D)
   │      └─► NO  ──► Retain full-3D domain
   │
   ├─► Estimate Magnetic DOFs (N_dof) with P1 A-field + Quadratic Geometry + Refined ROI Air Box:
   │      ├─► N_dof <= 1,200,000 (RAM_est <= 24 GB)
   │      │      └─► SELECT PROFILE: dc_pardiso_gauged_p1
   │      │          (segiter=2 + GaugeFixingA + Direct PARDISO + piecewisecubic B-H + termonres=both)
   │      │
   │      └─► N_dof > 1,200,000 (Full-3D Asymmetric Finalist Sign-Off)
   │             ├─► Did T-102 A/B gate pass for dc_fgmres_ams_ungauged_test (<0.1% B error, <0.2% gradB error)?
   │             │      ├─► YES ──► SELECT PROFILE: dc_fgmres_ams_ungauged_test
   │             │      └─► NO  ──► SELECT PROFILE: dc_pardiso_gauged_p1 with out-of-core scratch on C:/Bulk Data - No backup/COMSOL_Scratch
   │
   └─► Dynamic 1 kHz Characterization Required?
          └─► Append FrequencyDomainPerturbation (14 frequencies: 0.1..2000 Hz) using Direct PARDISO + lindev()
```

### Mandatory Quantitative Acceptance Gates
1. **`GATE_COIL_CCC`:** `segiter == 2`; section flux spread $\epsilon_F \le 3.0\%$; section reverse share $\le 0.5\%$; wall-normal leakage $\le 1.5\%$; $|R_{\text{DC,COMSOL}} - R_{\text{DC,analytic}}| / R_{\text{DC,analytic}} \le 0.5\%$.
2. **`GATE_NEWTON_DC`:** `termonres == "both"` accepted with final full step `damping == 1.000` in $\le 100$ iterations; `LinErr <= 1e-9` (`PARDISO`) or calibrated `rhob` tolerance (`FGMRES`).
3. **`GATE_ROI_GRADIENT_MESH`:** Inside test-section payload travel box $\Omega_{\text{ROI}}$, $h_{\max,\text{ROI}} \le L_{\text{char}} / 15$; mesh-halving shift in $\|\mathbf{B}\|_{L^2(\Omega_{\text{ROI}})} \le 1.0\%$ and $\|\nabla\mathbf{B}\|_{L^2(\Omega_{\text{ROI}})} \le 2.5\%$; curl/trace defect $\|\mathbf{G}-\mathbf{G}^T\|_F / \|\mathbf{G}\|_F \le 1.5\%$ and $|\operatorname{tr}(\mathbf{G})| / \|\mathbf{G}\|_F \le 1.5\%$.
4. **`GATE_SUPERPOSITION_LINEARITY`:** Combined worst-case multi-axis current holdout $\mathbf{i}_{\text{mix}}$ satisfies $\|\mathbf{w}_{\text{FE}}(\mathbf{i}_{\text{mix}}) - (\mathbf{w}_0 + \mathbf{W}\mathbf{i}_{\text{mix}})\| \le 0.25\,\boldsymbol{\tau}_{\text{wrench}}$; otherwise switch to bias-local Jacobian map $\mathbf{W}(\mathbf{q}, \mathbf{i}_0)$.
5. **`GATE_PERTURBATION_DC_CONTINUITY`:** At $f = 0.1\text{ Hz}$ on laminated cores ($f \ll f_{c,\text{lam}}$), $|L_{\text{diff},jk}(0.1\text{ Hz}) - \frac{\Delta\lambda_j}{\Delta I_k}| / |L_{\text{diff},kk}| \le 1.0\%$ and reciprocity $|Z_{jk}(\omega) - Z_{kj}(\omega)| / \|Z(\omega)\|_F \le 0.5\%$.
