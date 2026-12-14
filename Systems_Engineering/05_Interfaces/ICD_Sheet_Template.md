# Interface Control Document (ICD) Sheet — Template

> **Interface ID:** `IF-###` *(must match `Interface_Register.csv` and `RVM`)*  
> **Between:** `[PBS-XX Subsystem A]` ↔ `[PBS-YY Subsystem B / External Facility]`  
> **Domain(s):** `[ ] Mechanical  [ ] Electrical Power  [ ] Signal/Data  [ ] Magnetic/EMI  [ ] Thermal/Fluid  [ ] Optical  [ ] Safety`  
> **Status:** `DRAFT / FROZEN (Gate 2) / VERIFIED (Gate 3)` | **Version:** `v0.1`

---

## 1. Interface Purpose & Functional Flow Link
- **What crosses this boundary?** *(Energy, current, coolant, optical beam, digital/analog signal, mechanical reaction load)*
- **Linked Functional Flow(s):** *(e.g., `F-03` → `F-04`)*
- **Linked RVM Interface Requirements:** *(List `IF-###` / `SUB-###` IDs — do not duplicate full text if already in RVM; reference them here.)*

---

## 2. Part A — Interface Requirements Summary (IRD Portion)
*(Key governing limits that both sides must obey — e.g., max voltage/current, bandwidth, max allowable noise, thermal expansion limit, load rating, non-ferromagnetic material rule.)*
- [ ] Governing parameter 1: *[Value ± Tolerance]*
- [ ] Governing parameter 2: *[Value ± Tolerance]*

---

## 3. Part B — Detailed Physical & Logical Implementation (ICD Portion)
*(Fill in only the sections that apply to this interface; mark others `N/A`.)*

### 3.1 Mechanical Interface
- Coordinate frame & datum reference:
- Mounting geometry / bolt pattern / tolerances:
- Load envelope (static weight, electromagnetic reaction force/torque, vibration):
- Material constraints (e.g., non-magnetic stainless/aluminium near coils):

### 3.2 Electrical Power Interface
- Nominal & peak voltage / current / frequency / apparent power (kVA) & power factor:
- Connector part numbers (Side A & Side B), cable gauge, max length:
- Grounding, bonding, shielding, and isolation scheme:

### 3.3 Signal, Data & Timing Interface
- Signal type (analog ±10 V, differential, digital, Ethernet/CameraLink/PXIe trigger):
- Pinout table (attach or list):
- Sample rate, synchronization clock source, max latency budget:
- Noise floor / SNR / EMI separation distance:

### 3.4 Thermal / Fluid Interface
- Fluid type (water / Galden), inlet/outlet temp, flow rate, pressure drop, max pressure:
- Fittings / hose spec / manifold / leak containment:

### 3.5 Optical / Spatial Keep-Out Interface
- Line-of-sight cone / keep-out zone, window material & wavelength, illumination geometry:

### 3.6 Safety & Fault Interlock Interface
- Hardwired interlock signals (normally-closed loop, voltage level, fail-safe state on cable disconnect):

---

## 4. Interface Verification Plan (Gate 3)
- **Pre-mating checks:** *(e.g., pinout continuity, insulation resistance, pressure/leak test, CAD clash check)*
- **Integrated verification procedure:** *(Pointer to `PROC-###`)*

*Source: `ICL_MSBS_GitHub/Systems_Engineering/05_Interfaces/ICD_Sheet_Template.md` (branch `se/design`).*
