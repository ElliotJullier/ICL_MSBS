# MSBS magnetic circuit implementation tracker

Status as of 17 November 2026. Existing capabilities below were identified in source and saved exports. The checkboxes track work for the integrated program. [Architecture review](<D:/OneDrive - Imperial College London/PhD/21 Design and Procurement/21-2 EM Coils/COMSOL/MSBS Magnetic Circuit Architecture Review.md>)

## Existing building blocks

| Capability | Status | Evidence available |
| --- | --- | --- |
| Aerodynamic, gravity and inertial wrench | Implemented in requirements tool | Signed simultaneous states, coefficient/direct inputs, prescribed and harmonic motion, CoM reference and load breakdown. |
| Permanent-magnet candidates and response | Implemented in requirements tool | Automatic/manual candidates, mass/inertia, multi-dipole affine mapping, scaled residuals and fixed-set ranking. |
| Analytical coil field and current solve | Partial | MagCalc has air-core per-ampere fields, superposition and one-point, single-dipole minimum-current-norm solving. |
| COMSOL to field and geometry inspection | Partial | Manual total-field exports, parameter-layer importer, STL and plot support. Two-coil and yoke studies available. |
| Winding resistance and inductance evidence | Partial | A COMSOL domain-size comparison exists. Electrical parameters and power are still separate from the allocator. |
| Input frame bridge and shared-yoke validation | Planned | The source review found a rotation mismatch. Existing geometry display can help verify a new frame and topology contract. |
| Case-to-current workflow and design comparison | Planned | Needs the assembly response, limits, trajectory solver and common run record. |
| Stateful response and control-model export | Deferred | Needs coupled electrical and magnetic data and a target operating envelope. |

## Milestone 1 — one verified static operating point

- [ ] **Define the frame and torque-reference contract.** Specify SI units, named frames, explicit proper rotations, signed current and torque about CoM. Pass basis-vector, positive yaw, compound rotation round trip, tensor rotation and offset-force tests across COMSOL and MATLAB data.
- [ ] **Resolve a static demand and payload.** Bring in one complete simultaneous requirements row or define one from signed loads. Resolve magnets, mass, pose and gravity exactly once. Reproduce the source-tool wrench components independently.
- [ ] **Validate one two-coil shared-yoke assembly.** Record the winding IDs, terminal directions, turns, core material law, dimensions, return and gap. Show clear failures for an open required joint, a stale field package and a swapped coil column. Select a wrench component or subspace supported by the two drives.
- [ ] **Run a COMSOL Java/batch export.** Verify the installed licence with the template. Reproduce one manually evaluated point. Export a baseline, one signed excitation per drive and independent mixed excitations on a common air volume. Preserve solve and geometry IDs, excitation and length/field units. Record terminal data and winding $R$.
- [ ] **Validate field sampling and wrench composition.** Compare field, gradients and achievable wrench against held-out points and mixed currents at relevant amplitudes. Converge the air domain, mesh and grid against the case tolerances. Confirm whether the magnet dimensions and location justify point dipoles.
- [ ] **Allocate bounded DC current and report feasibility.** Apply an $I^2R$ objective with wrench tolerances and current bounds. Test equal and unequal resistances and an unreachable direction. Report target/achieved wrench, residual in N and N·m, field and gradient at named probes, current and loss for the chosen case.

## Milestone 2 — usable layouts and trajectories

- [ ] **Add a layout editor and basic project file.** Choose approved templates, place windings, attach compatible return pieces and preview the hardware and permitted body travel. Use the same validation for the interactive editor and a batch run. Invalidate the response when the underlying assembly changes.
- [ ] **Add overlapping coil functions.** Assign drag, lift and pitch roles many-to-many. Test an axis-specific selection and a combined case sharing a coil. Check that physical current, amplifier capacity and copper loss are each accounted for once.
- [ ] **Resolve static, sinusoidal and time-history inputs.** Retain signed forces/torques, pose, time and provenance. Test timestamp ordering, interpolation policy, phase alignment, gravity convention and history boundaries. Use a saved cylinder phase series as a load-import fixture and bring in all other required wrench components for a real case.
- [ ] **Add time-coupled allocation.** Enforce initial or periodic current state, current bounds, configured slew limits and the weighted current-change penalty. Compare peak slew, energy and tracking across time-step refinements and against uncoupled solutions.
- [ ] **Add a coupled voltage model.** Extract and check all self and mutual $L$ terms at the selected bias. Compare predicted terminal voltages and cross-channel effects with COMSOL or a bench test. Apply amplifier voltage limits to sinusoidal and time-history cases and report apparent/real power where the model supports them.
- [ ] **Add reproducible load perturbations.** Support six-axis covariance, seed and bandwidth. Compare nominal, noisy re-allocation, and replay of the nominal schedule under noise. Record the residual and constraint margins for each seed.

## Milestone 3 — compare layouts and winding builds

- [ ] **Search mounting positions and feasible integer turns.** Specify bounds or slots and allowed gauges, fill, cost and cooling assumptions. Hold one design fixed over all required cases. Include resistance and voltage effects of each winding build and record why any design could not be evaluated.
- [ ] **Rank using the chosen power and duty measure.** Compare feasible candidates over the same cases and duty schedule, with peak demand and drive margins shown alongside average/total cost. Measure or model efficiency and returned-energy handling before calling an estimate net supply draw.
- [ ] **Check finalists at higher fidelity.** Use combined excitation outside the response training set and compare finite-magnet wrench, voltage and loss. Record which candidate differences persist under material, mesh and thermal sensitivity.

## Deferred response capabilities

- [ ] **Identify temperature and frequency dependence.** Measure DC resistance across operating temperature and fit only the thermal and AC loss terms justified by duty and bandwidth. Compare predicted temperatures, real power and impedance against held-out conditions.
- [ ] **Identify saturation, remanence and hysteresis as needed.** Select biased maps for repeatable saturation and explicit state for history effects. Collect reversal, minor-loop, initial-state and coupled drive data. Use held-out trajectories for wrench, linkage, loss and phase.
- [ ] **Export a control-ready reduced model.** Qualify fast wrench and Jacobian evaluation over pose and bias. Identify a compact dynamic model only where the measured couplings or lag require it. Document state and channel order, units, sample interval, limits and errors. Time fixed-size evaluation on the future target and replay a reference trajectory in isolation.

## Decisions still open

| Input or decision | Where it affects the design |
| --- | --- |
| Required axes, wrench tolerances, pose envelope and mandatory cases | Determines reachable wrench, model resolution and qualification tests. |
| First yoke family, allowed joints and clearances | Determines how the editor can constrain assembly choices and when a new FE solve is needed. |
| Target amplifiers, continuous/peak limits, regenerative behaviour, cooling and budget | Determines feasible trajectories and whether electrical cost means winding loss, terminal power or supply energy. |
| Duty profile, requested frequencies, force/torque noise statistics and uncertainty margins | Determines weighting, sampling, bandwidth and robustness cases. |
| Coil grouping policy beyond labels and selectable channels | Determines whether dedicated linear drive modes or additional cross-axis requirements are warranted. |
| Sensor locations, observation volume and eventual control sample rate | Determines layout clearances and required plant accuracy. Sensor signal quality, state estimation and closed-loop control remain separate work. |
