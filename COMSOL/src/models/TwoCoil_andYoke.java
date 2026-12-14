/*
 * TwoCoil_andYoke.java
 */

import com.comsol.model.*;
import com.comsol.model.util.*;

/** Model exported on Oct 28 2026, 11:03 by COMSOL 6.4.0.429. */
public class TwoCoil_andYoke {

  public static Model run() {
    Model model = ModelUtil.create("Model");

    model
         .modelPath("C:\\Users\\'ej221'\\OneDrive - Imperial College London\\PhD\\21 Design and Procurement\\21-2 EM Coils\\COMSOL\\COMSOL Files");

    model.label("2Coil_andYoke.mph");

    model.param().set("outerDiam", "1 [m]", "Outer diameter of coil");
    model.param().set("innerDiam", "0.5 [m]", "Inner diameter of coil");
    model.param().set("heightCoil", "0.3 [m]", "Height of coil");
    model.param().set("coreGap", "0.05 [m]", "Gap between core and coil");
    model.param().set("yokeCentrelineDiam", "2.2[m]", "Diameter of yoke centreline");
    model.param().set("WTcharDim", "1 [m]", "Wind tunnel characteristic dimension");
    model.param().set("coreCharDim", "innerDiam - 2*coreGap", "Width/depth of the coil core");
    model.param().set("coreHeight", "yokeCentrelineDiam/2 - WTcharDim/2 - coreCharDim/2", "Height of coil core");
    model.param().set("domainSize", "5.5 [m]", "Domain size");

    model.component().create("comp1", true);

    model.component("comp1").geom().create("geom1", 3);

    model.component("comp1").mesh().create("mesh1");

    model.component("comp1").geom("geom1").geomRep("cadps");
    model.component("comp1").geom("geom1").designBooleans(false);
    model.component("comp1").geom("geom1").create("blk6", "Block");
    model.component("comp1").geom("geom1").feature("blk6").label("Domain");
    model.component("comp1").geom("geom1").feature("blk6")
         .set("size", new String[]{"domainSize", "domainSize/2", "domainSize"});
    model.component("comp1").geom("geom1").feature("blk6").set("base", "center");
    model.component("comp1").geom("geom1").feature("blk6").set("layername", new String[]{"Layer 1"});
    model.component("comp1").geom("geom1").feature("blk6").setIndex("layer", "0.05*domainSize", 0);
    model.component("comp1").geom("geom1").feature("blk6").set("layerleft", true);
    model.component("comp1").geom("geom1").feature("blk6").set("layerright", true);
    model.component("comp1").geom("geom1").feature("blk6").set("layerfront", true);
    model.component("comp1").geom("geom1").feature("blk6").set("layerback", true);
    model.component("comp1").geom("geom1").feature("blk6").set("layertop", true);
    model.component("comp1").geom("geom1").create("blk1", "Block");
    model.component("comp1").geom("geom1").feature("blk1").label("Coil1_Outer");
    model.component("comp1").geom("geom1").feature("blk1")
         .set("size", new String[]{"outerDiam", "outerDiam", "heightCoil"});
    model.component("comp1").geom("geom1").feature("blk1").set("base", "center");
    model.component("comp1").geom("geom1").feature("blk1")
         .set("pos", new String[]{"0", "0", "WTcharDim/2 + heightCoil/2"});
    model.component("comp1").geom("geom1").create("blk2", "Block");
    model.component("comp1").geom("geom1").feature("blk2").label("Coil1_Inner");
    model.component("comp1").geom("geom1").feature("blk2")
         .set("size", new String[]{"innerDiam", "innerDiam", "heightCoil"});
    model.component("comp1").geom("geom1").feature("blk2").set("base", "center");
    model.component("comp1").geom("geom1").feature("blk2")
         .set("pos", new String[]{"0", "0", "WTcharDim/2+heightCoil/2"});
    model.component("comp1").geom("geom1").create("dif1", "Difference");
    model.component("comp1").geom("geom1").feature("dif1").label("Coil1_Finish");
    model.component("comp1").geom("geom1").feature("dif1").selection("input").set("blk1");
    model.component("comp1").geom("geom1").feature("dif1").selection("input2").set("blk2");
    model.component("comp1").geom("geom1").create("mir1", "Mirror");
    model.component("comp1").geom("geom1").feature("mir1").label("Coil2_Mirror");
    model.component("comp1").geom("geom1").feature("mir1").set("keep", true);
    model.component("comp1").geom("geom1").feature("mir1").selection("input").set("dif1");
    model.component("comp1").geom("geom1").create("blk3", "Block");
    model.component("comp1").geom("geom1").feature("blk3").label("Coil1_Core");
    model.component("comp1").geom("geom1").feature("blk3")
         .set("size", new String[]{"coreCharDim", "coreCharDim", "coreHeight"});
    model.component("comp1").geom("geom1").feature("blk3")
         .set("pos", new String[]{"-coreCharDim/2", "-coreCharDim/2", "WTcharDim/2"});
    model.component("comp1").geom("geom1").create("mir2", "Mirror");
    model.component("comp1").geom("geom1").feature("mir2").label("Coil2_Core_Mirror");
    model.component("comp1").geom("geom1").feature("mir2").set("keep", true);
    model.component("comp1").geom("geom1").feature("mir2").selection("input").set("blk3");
    model.component("comp1").geom("geom1").create("blk4", "Block");
    model.component("comp1").geom("geom1").feature("blk4").label("Yoke_1");
    model.component("comp1").geom("geom1").feature("blk4")
         .set("size", new String[]{"coreCharDim", "coreCharDim", "yokeCentrelineDiam+coreCharDim"});
    model.component("comp1").geom("geom1").feature("blk4").set("base", "center");
    model.component("comp1").geom("geom1").feature("blk4")
         .set("pos", new String[]{"0", "0", "WTcharDim/2 + coreHeight + coreCharDim/2"});
    model.component("comp1").geom("geom1").feature("blk4").set("axis", new double[]{1, 0, 0});
    model.component("comp1").geom("geom1").create("mir3", "Mirror");
    model.component("comp1").geom("geom1").feature("mir3").label("Yoke2_Mirror");
    model.component("comp1").geom("geom1").feature("mir3").set("keep", true);
    model.component("comp1").geom("geom1").feature("mir3").selection("input").set("blk4");
    model.component("comp1").geom("geom1").create("blk5", "Block");
    model.component("comp1").geom("geom1").feature("blk5").label("Yoke_3");
    model.component("comp1").geom("geom1").feature("blk5")
         .set("size", new String[]{"coreCharDim", "coreCharDim", "yokeCentrelineDiam+coreCharDim"});
    model.component("comp1").geom("geom1").feature("blk5").set("base", "center");
    model.component("comp1").geom("geom1").feature("blk5")
         .set("pos", new String[]{"WTcharDim/2 + coreHeight + coreCharDim/2", "0", "0"});
    model.component("comp1").geom("geom1").feature("blk5").set("axis", new double[]{0, 0, 1});
    model.component("comp1").geom("geom1").create("mir4", "Mirror");
    model.component("comp1").geom("geom1").feature("mir4").set("keep", true);
    model.component("comp1").geom("geom1").feature("mir4").set("axis", new double[]{1, 0, 0});
    model.component("comp1").geom("geom1").feature("mir4").selection("input").set("blk5");
    model.component("comp1").geom("geom1").create("uni1", "Union");
    model.component("comp1").geom("geom1").feature("uni1").label("Yoke_Finish");
    model.component("comp1").geom("geom1").feature("uni1").selection("input")
         .set("blk3", "blk4", "blk5", "mir2", "mir3", "mir4");
    model.component("comp1").geom("geom1").create("wp1", "WorkPlane");
    model.component("comp1").geom("geom1").feature("wp1").set("quickplane", "yz");
    model.component("comp1").geom("geom1").feature("wp1").set("unite", true);
    model.component("comp1").geom("geom1").create("par1", "Partition");
    model.component("comp1").geom("geom1").feature("par1").set("partitionwith", "workplane");
    model.component("comp1").geom("geom1").feature("par1").selection("input").set("dif1", "mir1");
    model.component("comp1").geom("geom1").run();

    model.component("comp1").selection().create("sel1", "Explicit");
    model.component("comp1").selection("sel1")
         .set(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 15, 16, 17, 18, 33, 34, 35, 36, 37, 38, 39, 40, 41);
    model.component("comp1").selection().create("sel2", "Explicit");
    model.component("comp1").selection("sel2").set(19, 20, 21, 22, 23, 26, 27, 30, 31, 32);
    model.component("comp1").selection("sel1").label("ExteriorBoundary");
    model.component("comp1").selection("sel2").label("Yoke");

    model.component("comp1").material().create("mat1", "Common");
    model.component("comp1").material().create("mat2", "Common");
    model.component("comp1").material().create("mat3", "Common");
    model.component("comp1").material("mat1").propertyGroup("def").func().create("eta", "Piecewise");
    model.component("comp1").material("mat1").propertyGroup("def").func().create("Cp", "Piecewise");
    model.component("comp1").material("mat1").propertyGroup("def").func().create("rho", "Analytic");
    model.component("comp1").material("mat1").propertyGroup("def").func().create("k", "Piecewise");
    model.component("comp1").material("mat1").propertyGroup("def").func().create("cs", "Analytic");
    model.component("comp1").material("mat1").propertyGroup("def").func().create("an1", "Analytic");
    model.component("comp1").material("mat1").propertyGroup("def").func().create("an2", "Analytic");
    model.component("comp1").material("mat1").propertyGroup()
         .create("RefractiveIndex", "RefractiveIndex", "Refractive index");
    model.component("comp1").material("mat1").propertyGroup()
         .create("NonlinearModel", "NonlinearModel", "Nonlinear model");
    model.component("comp1").material("mat1").propertyGroup().create("idealGas", "idealGas", "Ideal gas");
    model.component("comp1").material("mat1").propertyGroup("idealGas").func().create("Cp", "Piecewise");
    model.component("comp1").material("mat2").selection().set(24, 25, 28, 29);
    model.component("comp1").material("mat2").propertyGroup()
         .create("Enu", "Enu", "Young's modulus and Poisson's ratio");
    model.component("comp1").material("mat2").propertyGroup().create("linzRes", "linzRes", "Linearized resistivity");
    model.component("comp1").material("mat3").selection().named("sel2");
    model.component("comp1").material("mat3").propertyGroup().create("BHCurve", "BHCurve", "B-H Curve");
    model.component("comp1").material("mat3").propertyGroup("BHCurve").func().create("BH", "Interpolation");
    model.component("comp1").material("mat3").propertyGroup()
         .create("EffectiveBHCurve", "EffectiveBHCurve", "Effective B-H Curve");
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve").func()
         .create("BHeff", "Interpolation");

    model.component("comp1").coordSystem().create("ie1", "InfiniteElement");
    model.component("comp1").coordSystem("ie1").selection().named("sel1");

    model.component("comp1").physics().create("mf", "InductionCurrents", "geom1");
    model.component("comp1").physics("mf").create("coil1", "Coil", 3);
    model.component("comp1").physics("mf").feature("coil1").selection().set(25, 29);
    model.component("comp1").physics("mf").feature("coil1").feature("ccc1").feature("ct1").selection().set(129);
    model.component("comp1").physics("mf").create("coil2", "Coil", 3);
    model.component("comp1").physics("mf").feature("coil2").selection().set(24, 28);
    model.component("comp1").physics("mf").feature("coil2").feature("ccc1").feature("ct1").selection().set(127);
    model.component("comp1").physics("mf").create("pcond1", "PassiveConductor", 3);
    model.component("comp1").physics("mf").feature("pcond1").selection().named("sel2");

    model.component("comp1").mesh("mesh1").create("size1", "Size");
    model.component("comp1").mesh("mesh1").create("size2", "Size");
    model.component("comp1").mesh("mesh1").create("size3", "Size");
    model.component("comp1").mesh("mesh1").create("size4", "Size");
    model.component("comp1").mesh("mesh1").create("size5", "Size");
    model.component("comp1").mesh("mesh1").create("dis1", "Distribution");
    model.component("comp1").mesh("mesh1").create("ftet1", "FreeTet");
    model.component("comp1").mesh("mesh1").create("swe1", "Sweep");
    model.component("comp1").mesh("mesh1").feature("size1").selection().geom("geom1", 3);
    model.component("comp1").mesh("mesh1").feature("size1").selection().set(14);
    model.component("comp1").mesh("mesh1").feature("size2").selection().geom("geom1", 3);
    model.component("comp1").mesh("mesh1").feature("size2").selection().set(19, 20, 21, 22, 23, 26, 27, 30, 31, 32);
    model.component("comp1").mesh("mesh1").feature("size3").selection().geom("geom1", 3);
    model.component("comp1").mesh("mesh1").feature("size3").selection().set(24, 25, 28, 29);
    model.component("comp1").mesh("mesh1").feature("size4").selection().geom("geom1", 2);
    model.component("comp1").mesh("mesh1").feature("size4").selection()
         .set(67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 133, 134, 135, 136, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 154, 155, 156);
    model.component("comp1").mesh("mesh1").feature("size5").selection().geom("geom1", 2);
    model.component("comp1").mesh("mesh1").feature("size5").selection()
         .set(91, 92, 93, 94, 95, 96, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 117, 118, 119, 120, 121, 122, 123, 124, 125, 126, 127, 128, 129, 130, 131, 132, 137, 138, 139, 140);
    model.component("comp1").mesh("mesh1").feature("dis1").selection().geom("geom1", 1);
    model.component("comp1").mesh("mesh1").feature("dis1").selection()
         .set(17, 20, 28, 31, 45, 48, 52, 58, 63, 67, 69, 70, 257, 260, 264, 269, 270, 272, 275, 279, 280, 281, 282, 283);
    model.component("comp1").mesh("mesh1").feature("ftet1").selection().geom("geom1", 3);
    model.component("comp1").mesh("mesh1").feature("ftet1").selection()
         .set(14, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32);
    model.component("comp1").mesh("mesh1").feature("swe1").selection().geom("geom1", 3);
    model.component("comp1").mesh("mesh1").feature("swe1").selection()
         .set(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 15, 16, 17, 18, 33, 34, 35, 36, 37, 38, 39, 40, 41);
    model.component("comp1").mesh("mesh1").feature("swe1").create("dis1", "Distribution");

    model.component("comp1").material("mat1").label("Air");
    model.component("comp1").material("mat1").set("family", "air");
    model.component("comp1").material("mat1").propertyGroup("def").func("eta").set("arg", "T");
    model.component("comp1").material("mat1").propertyGroup("def").func("eta")
         .set("pieces", new String[][]{{"200.0", "1600.0", "-8.38278E-7+8.35717342E-8*T^1-7.69429583E-11*T^2+4.6437266E-14*T^3-1.06585607E-17*T^4"}});
    model.component("comp1").material("mat1").propertyGroup("def").func("eta").set("argunit", "K");
    model.component("comp1").material("mat1").propertyGroup("def").func("eta").set("fununit", "Pa*s");
    model.component("comp1").material("mat1").propertyGroup("def").func("Cp").set("arg", "T");
    model.component("comp1").material("mat1").propertyGroup("def").func("Cp")
         .set("pieces", new String[][]{{"200.0", "1600.0", "1047.63657-0.372589265*T^1+9.45304214E-4*T^2-6.02409443E-7*T^3+1.2858961E-10*T^4"}});
    model.component("comp1").material("mat1").propertyGroup("def").func("Cp").set("argunit", "K");
    model.component("comp1").material("mat1").propertyGroup("def").func("Cp").set("fununit", "J/(kg*K)");
    model.component("comp1").material("mat1").propertyGroup("def").func("rho")
         .set("expr", "pA*0.02897/R_const[K*mol/J]/T");
    model.component("comp1").material("mat1").propertyGroup("def").func("rho").set("args", new String[]{"pA", "T"});
    model.component("comp1").material("mat1").propertyGroup("def").func("rho").set("fununit", "kg/m^3");
    model.component("comp1").material("mat1").propertyGroup("def").func("rho")
         .set("argunit", new String[]{"Pa", "K"});
    model.component("comp1").material("mat1").propertyGroup("def").func("rho")
         .set("plotaxis", new String[]{"off", "on"});
    model.component("comp1").material("mat1").propertyGroup("def").func("rho")
         .set("plotfixedvalue", new String[]{"101325", "273.15"});
    model.component("comp1").material("mat1").propertyGroup("def").func("rho")
         .set("plotargs", new String[][]{{"pA", "101325", "101325"}, {"T", "273.15", "293.15"}});
    model.component("comp1").material("mat1").propertyGroup("def").func("k").set("arg", "T");
    model.component("comp1").material("mat1").propertyGroup("def").func("k")
         .set("pieces", new String[][]{{"200.0", "1600.0", "-0.00227583562+1.15480022E-4*T^1-7.90252856E-8*T^2+4.11702505E-11*T^3-7.43864331E-15*T^4"}});
    model.component("comp1").material("mat1").propertyGroup("def").func("k").set("argunit", "K");
    model.component("comp1").material("mat1").propertyGroup("def").func("k").set("fununit", "W/(m*K)");
    model.component("comp1").material("mat1").propertyGroup("def").func("cs")
         .set("expr", "sqrt(1.4*R_const[K*mol/J]/0.02897*T)");
    model.component("comp1").material("mat1").propertyGroup("def").func("cs").set("args", new String[]{"T"});
    model.component("comp1").material("mat1").propertyGroup("def").func("cs").set("fununit", "m/s");
    model.component("comp1").material("mat1").propertyGroup("def").func("cs").set("argunit", new String[]{"K"});
    model.component("comp1").material("mat1").propertyGroup("def").func("cs")
         .set("plotfixedvalue", new String[]{"273.15"});
    model.component("comp1").material("mat1").propertyGroup("def").func("cs")
         .set("plotargs", new String[][]{{"T", "273.15", "373.15"}});
    model.component("comp1").material("mat1").propertyGroup("def").func("an1").set("funcname", "alpha_p");
    model.component("comp1").material("mat1").propertyGroup("def").func("an1")
         .set("expr", "-1/rho(pA,T)*d(rho(pA,T),T)");
    model.component("comp1").material("mat1").propertyGroup("def").func("an1").set("args", new String[]{"pA", "T"});
    model.component("comp1").material("mat1").propertyGroup("def").func("an1").set("fununit", "1/K");
    model.component("comp1").material("mat1").propertyGroup("def").func("an1")
         .set("argunit", new String[]{"Pa", "K"});
    model.component("comp1").material("mat1").propertyGroup("def").func("an1")
         .set("plotaxis", new String[]{"off", "on"});
    model.component("comp1").material("mat1").propertyGroup("def").func("an1")
         .set("plotfixedvalue", new String[]{"101325", "273.15"});
    model.component("comp1").material("mat1").propertyGroup("def").func("an1")
         .set("plotargs", new String[][]{{"pA", "101325", "101325"}, {"T", "273.15", "373.15"}});
    model.component("comp1").material("mat1").propertyGroup("def").func("an2").set("funcname", "muB");
    model.component("comp1").material("mat1").propertyGroup("def").func("an2").set("expr", "0.6*eta(T)");
    model.component("comp1").material("mat1").propertyGroup("def").func("an2").set("args", new String[]{"T"});
    model.component("comp1").material("mat1").propertyGroup("def").func("an2").set("fununit", "Pa*s");
    model.component("comp1").material("mat1").propertyGroup("def").func("an2").set("argunit", new String[]{"K"});
    model.component("comp1").material("mat1").propertyGroup("def").func("an2")
         .set("plotfixedvalue", new String[]{"200"});
    model.component("comp1").material("mat1").propertyGroup("def").func("an2")
         .set("plotargs", new String[][]{{"T", "200", "1600"}});
    model.component("comp1").material("mat1").propertyGroup("def").set("thermalexpansioncoefficient", "");
    model.component("comp1").material("mat1").propertyGroup("def").set("molarmass", "");
    model.component("comp1").material("mat1").propertyGroup("def").set("bulkviscosity", "");
    model.component("comp1").material("mat1").propertyGroup("def")
         .set("thermalexpansioncoefficient", new String[]{"alpha_p(pA,T)", "0", "0", "0", "alpha_p(pA,T)", "0", "0", "0", "alpha_p(pA,T)"});
    model.component("comp1").material("mat1").propertyGroup("def").set("molarmass", "0.02897[kg/mol]");
    model.component("comp1").material("mat1").propertyGroup("def").set("bulkviscosity", "muB(T)");
    model.component("comp1").material("mat1").propertyGroup("def")
         .set("relpermeability", new String[]{"1", "0", "0", "0", "1", "0", "0", "0", "1"});
    model.component("comp1").material("mat1").propertyGroup("def")
         .set("relpermittivity", new String[]{"1", "0", "0", "0", "1", "0", "0", "0", "1"});
    model.component("comp1").material("mat1").propertyGroup("def").set("dynamicviscosity", "eta(T)");
    model.component("comp1").material("mat1").propertyGroup("def").set("ratioofspecificheat", "1.4");
    model.component("comp1").material("mat1").propertyGroup("def")
         .set("electricconductivity", new String[]{"0[S/m]", "0", "0", "0", "0[S/m]", "0", "0", "0", "0[S/m]"});
    model.component("comp1").material("mat1").propertyGroup("def").set("heatcapacity", "Cp(T)");
    model.component("comp1").material("mat1").propertyGroup("def").set("density", "rho(pA,T)");
    model.component("comp1").material("mat1").propertyGroup("def")
         .set("thermalconductivity", new String[]{"k(T)", "0", "0", "0", "k(T)", "0", "0", "0", "k(T)"});
    model.component("comp1").material("mat1").propertyGroup("def").set("soundspeed", "cs(T)");
    model.component("comp1").material("mat1").propertyGroup("def").addInput("temperature");
    model.component("comp1").material("mat1").propertyGroup("def").addInput("pressure");
    model.component("comp1").material("mat1").propertyGroup("RefractiveIndex")
         .set("n", new String[]{"1", "0", "0", "0", "1", "0", "0", "0", "1"});
    model.component("comp1").material("mat1").propertyGroup("NonlinearModel").set("BA", "def.gamma-1");
    model.component("comp1").material("mat1").propertyGroup("idealGas").func("Cp").label("Piecewise 2");
    model.component("comp1").material("mat1").propertyGroup("idealGas").func("Cp").set("arg", "T");
    model.component("comp1").material("mat1").propertyGroup("idealGas").func("Cp")
         .set("pieces", new String[][]{{"200.0", "1600.0", "1047.63657-0.372589265*T^1+9.45304214E-4*T^2-6.02409443E-7*T^3+1.2858961E-10*T^4"}});
    model.component("comp1").material("mat1").propertyGroup("idealGas").func("Cp").set("argunit", "K");
    model.component("comp1").material("mat1").propertyGroup("idealGas").func("Cp").set("fununit", "J/(kg*K)");
    model.component("comp1").material("mat1").propertyGroup("idealGas").set("Rs", "R_const/Mn");
    model.component("comp1").material("mat1").propertyGroup("idealGas").set("heatcapacity", "Cp(T)");
    model.component("comp1").material("mat1").propertyGroup("idealGas").set("ratioofspecificheat", "1.4");
    model.component("comp1").material("mat1").propertyGroup("idealGas").set("molarmass", "0.02897[kg/mol]");
    model.component("comp1").material("mat1").propertyGroup("idealGas").addInput("temperature");
    model.component("comp1").material("mat1").propertyGroup("idealGas").addInput("pressure");
    model.component("comp1").material("mat1").materialType("nonSolid");
    model.component("comp1").material("mat2").label("Copper");
    model.component("comp1").material("mat2").set("family", "copper");
    model.component("comp1").material("mat2").propertyGroup("def")
         .set("relpermeability", new String[]{"1", "0", "0", "0", "1", "0", "0", "0", "1"});
    model.component("comp1").material("mat2").propertyGroup("def")
         .set("electricconductivity", new String[]{"5.998e7[S/m]", "0", "0", "0", "5.998e7[S/m]", "0", "0", "0", "5.998e7[S/m]"});
    model.component("comp1").material("mat2").propertyGroup("def")
         .set("thermalexpansioncoefficient", new String[]{"17e-6[1/K]", "0", "0", "0", "17e-6[1/K]", "0", "0", "0", "17e-6[1/K]"});
    model.component("comp1").material("mat2").propertyGroup("def").set("heatcapacity", "385[J/(kg*K)]");
    model.component("comp1").material("mat2").propertyGroup("def")
         .set("relpermittivity", new String[]{"1", "0", "0", "0", "1", "0", "0", "0", "1"});
    model.component("comp1").material("mat2").propertyGroup("def").set("density", "8960[kg/m^3]");
    model.component("comp1").material("mat2").propertyGroup("def")
         .set("thermalconductivity", new String[]{"400[W/(m*K)]", "0", "0", "0", "400[W/(m*K)]", "0", "0", "0", "400[W/(m*K)]"});
    model.component("comp1").material("mat2").propertyGroup("Enu").set("E", "110[GPa]");
    model.component("comp1").material("mat2").propertyGroup("Enu").set("nu", "0.35");
    model.component("comp1").material("mat2").propertyGroup("linzRes").set("rho0", "1.72e-8[ohm*m]");
    model.component("comp1").material("mat2").propertyGroup("linzRes").set("alpha", "0.0039[1/K]");
    model.component("comp1").material("mat2").propertyGroup("linzRes").set("Tref", "298[K]");
    model.component("comp1").material("mat2").propertyGroup("linzRes").addInput("temperature");
    model.component("comp1").material("mat3").label("MuMETAL\u00ae");
    model.component("comp1").material("mat3")
         .comments("Effective nonlinear material data generated by the Effective Nonlinear Magnetic Curves Calculator app on Aug 12, 2022 3:04:02 PM.");
    model.component("comp1").material("mat3").propertyGroup("def")
         .set("relpermittivity", new String[]{"1", "0", "0", "0", "1", "0", "0", "0", "1"});
    model.component("comp1").material("mat3").propertyGroup("def")
         .set("electricconductivity", new String[]{"1/(6e-7[ohm*m])", "0", "0", "0", "1/(6e-7[ohm*m])", "0", "0", "0", "1/(6e-7[ohm*m])"});
    model.component("comp1").material("mat3").propertyGroup("def").set("density", "8700[kg/m^3]");
    model.component("comp1").material("mat3").propertyGroup("def")
         .set("resistivity", new String[]{"6e-7[ohm*m]", "0", "0", "0", "6e-7[ohm*m]", "0", "0", "0", "6e-7[ohm*m]"});
    model.component("comp1").material("mat3").propertyGroup("def")
         .set("thermalconductivity", new String[]{"19[W/(m*K)]", "0", "0", "0", "19[W/(m*K)]", "0", "0", "0", "19[W/(m*K)]"});
    model.component("comp1").material("mat3").propertyGroup("BHCurve").label("B-H Curve");
    model.component("comp1").material("mat3").propertyGroup("BHCurve").func("BH")
         .set("table", new String[][]{{"0", "0"}, 
         {"0.1", "0.0187528"}, 
         {"0.1165914", "0.0228749"}, 
         {"0.1359356", "0.0283292"}, 
         {"0.1584893", "0.0355818"}, 
         {"0.184785", "0.0447652"}, 
         {"0.2154435", "0.0577473"}, 
         {"0.2511886", "0.0774869"}, 
         {"0.2928645", "0.1133034"}, 
         {"0.3414549", "0.1723109"}, 
         {"0.3981072", "0.2424672"}, 
         {"0.4641589", "0.3085405"}, 
         {"0.5411695", "0.3625368"}, 
         {"0.6309573", "0.403231"}, 
         {"0.7356423", "0.4355255"}, 
         {"0.8576959", "0.4618042"}, 
         {"1", "0.4835665"}, 
         {"1.1659144", "0.5025845"}, 
         {"1.3593564", "0.5191164"}, 
         {"1.5848932", "0.5339342"}, 
         {"1.8478498", "0.5471556"}, 
         {"2.1544347", "0.559479"}, 
         {"2.5118864", "0.571067"}, 
         {"2.9286446", "0.5816651"}, 
         {"3.4145489", "0.5919589"}, 
         {"3.9810717", "0.6018535"}, 
         {"4.6415888", "0.61143"}, 
         {"5.4116953", "0.6209027"}, 
         {"6.3095734", "0.6304546"}, 
         {"7.3564225", "0.6401462"}, 
         {"8.576959", "0.6499929"}, 
         {"10", "0.6596274"}, 
         {"11.659144", "0.6692538"}, 
         {"13.5935639", "0.6789523"}, 
         {"15.8489319", "0.6885191"}, 
         {"18.478498", "0.697654"}, 
         {"21.5443469", "0.7064929"}, 
         {"25.1188643", "0.7147109"}, 
         {"29.2864456", "0.7221199"}, 
         {"34.1454887", "0.7278216"}, 
         {"39.8107171", "0.734095"}, 
         {"46.4158883", "0.738696"}, 
         {"54.1169527", "0.7424316"}, 
         {"63.0957344", "0.745191"}, 
         {"73.5642254", "0.7472473"}, 
         {"79.7056398", "0.7481821"}, 
         {"92.4117967", "0.7497324"}, 
         {"105.8159033", "0.7507692"}, 
         {"121.1642429", "0.751506"}, 
         {"138.7388219", "0.7519984"}, 
         {"158.8625509", "0.752308"}, 
         {"181.9051778", "0.7524937"}, 
         {"208.2900819", "0.7526045"}, 
         {"238.5020521", "0.7526765"}, 
         {"273.0961951", "0.752733"}, 
         {"312.7081346", "0.752787"}, 
         {"358.0656896", "0.7528451"}, 
         {"410.0022478", "0.7529107"}, 
         {"469.446619", "0.7529854"}, 
         {"537.5649347", "0.753071"}, 
         {"615.5407735", "0.753169"}, 
         {"704.8234669", "0.7532812"}, 
         {"807.056398", "0.7534097"}, 
         {"924.1148586", "0.7535568"}, 
         {"1058.1233207", "0.7537252"}, 
         {"1211.6282633", "0.7539181"}, 
         {"1387.3353205", "0.7541389"}, 
         {"1588.5867461", "0.7543918"}, 
         {"1819.0431036", "0.7546814"}, 
         {"2082.8424218", "0.7550129"}, 
         {"2384.9980813", "0.7553926"}, 
         {"2730.9213501", "0.7558273"}, 
         {"3127.0580035", "0.7563251"}, 
         {"3580.6495913", "0.7568951"}, 
         {"4099.9721706", "0.7575477"}, 
         {"4694.6546154", "0.758295"}, 
         {"5375.6786151", "0.7591508"}, 
         {"6155.3786813", "0.7601306"}, 
         {"7048.2346689", "0.7612526"}, 
         {"8070.56398", "0.7625373"}, 
         {"9241.1485864", "0.7640083"}, 
         {"9654.4739737", "0.7645277"}});
    model.component("comp1").material("mat3").propertyGroup("BHCurve").func("BH").set("extrap", "linear");
    model.component("comp1").material("mat3").propertyGroup("BHCurve").func("BH").set("fununit", new String[]{"T"});
    model.component("comp1").material("mat3").propertyGroup("BHCurve").func("BH")
         .set("argunit", new String[]{"A/m"});
    model.component("comp1").material("mat3").propertyGroup("BHCurve").func("BH").set("plotleftextrap", false);
    model.component("comp1").material("mat3").propertyGroup("BHCurve").func("BH").set("defineinv", true);
    model.component("comp1").material("mat3").propertyGroup("BHCurve").func("BH").set("defineprimfun", true);
    model.component("comp1").material("mat3").propertyGroup("BHCurve").set("normB", "BH(normHin)");
    model.component("comp1").material("mat3").propertyGroup("BHCurve").set("normH", "BH_inv(normBin)");
    model.component("comp1").material("mat3").propertyGroup("BHCurve").set("Wpm", "BH_prim(normHin)");
    model.component("comp1").material("mat3").propertyGroup("BHCurve").descr("normHin", "normHin");
    model.component("comp1").material("mat3").propertyGroup("BHCurve").descr("normBin", "normBin");
    model.component("comp1").material("mat3").propertyGroup("BHCurve").addInput("magneticfield");
    model.component("comp1").material("mat3").propertyGroup("BHCurve").addInput("magneticfluxdensity");
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve").label("Effective B-H Curve");

    return model;
  }

  public static Model run2(Model model) {
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve").func("BHeff")
         .set("table", new String[][]{{"0", "0.0"}, 
         {"0.1", "0.018752799723945494"}, 
         {"0.1165914", "0.022007985101598824"}, 
         {"0.1359356", "0.02616271341278186"}, 
         {"0.1584893", "0.03153445479344379"}, 
         {"0.184785", "0.03848068985033718"}, 
         {"0.2154435", "0.04759268093604381"}, 
         {"0.2511886", "0.06006440482436125"}, 
         {"0.2928645", "0.07866727179782651"}, 
         {"0.3414549", "0.1081166628569529"}, 
         {"0.3981072", "0.1517558528426127"}, 
         {"0.4641589", "0.2085710151348484"}, 
         {"0.5411695", "0.2743875227193228"}, 
         {"0.6309573", "0.3443129424908701"}, 
         {"0.7356423", "0.41467434478902937"}, 
         {"0.8576959", "0.48335815645558566"}, 
         {"1", "0.5491044356533844"}, 
         {"1.1659144", "0.6112979538873389"}, 
         {"1.3593564", "0.66969997906773"}, 
         {"1.5848932", "0.7242523440618368"}, 
         {"1.8478498", "0.7750317765493421"}, 
         {"2.1544347", "0.8222202192843847"}, 
         {"2.5118864", "0.8660962379095193"}, 
         {"2.9286446", "0.9068857027494239"}, 
         {"3.4145489", "0.9448436554408421"}, 
         {"3.9810717", "0.9802729269810004"}, 
         {"4.6415888", "1.013431286023889"}, 
         {"5.4116953", "1.0445818575947219"}, 
         {"6.3095734", "1.074006848728593"}, 
         {"7.3564225", "1.1019829744818264"}, 
         {"8.576959", "1.12875836409177"}, 
         {"10", "1.154495759105448"}, 
         {"11.659144", "1.1793115224194233"}, 
         {"13.5935639", "1.2033459135678672"}, 
         {"15.8489319", "1.2267016433053055"}, 
         {"18.478498", "1.2493950860538443"}, 
         {"21.5443469", "1.2714169036917609"}, 
         {"25.1188643", "1.292732193298457"}, 
         {"29.2864456", "1.3132380159185102"}, 
         {"34.1454887", "1.3326914824337546"}, 
         {"39.8107171", "1.3510807469172534"}, 
         {"46.4158883", "1.3684006149161354"}, 
         {"54.1169527", "1.3844421273893364"}, 
         {"63.0957344", "1.3991251316856457"}, 
         {"73.5642254", "1.4124039782631603"}, 
         {"79.7056398", "1.4188011858120877"}, 
         {"92.4117967", "1.4296788683033597"}, 
         {"105.8159033", "1.4386502555500722"}, 
         {"121.1642429", "1.4467098714159068"}, 
         {"138.7388219", "1.4539042523087196"}, 
         {"158.8625509", "1.4602888857884866"}, 
         {"181.9051778", "1.4659274947744967"}, 
         {"208.2900819", "1.4708893983441569"}, 
         {"238.5020521", "1.4752459145049528"}, 
         {"273.0961951", "1.4790668516279553"}, 
         {"312.7081346", "1.482417773452353"}, 
         {"358.0656896", "1.485358421282502"}, 
         {"410.0022478", "1.4879422355239456"}, 
         {"469.446619", "1.4902156701194753"}, 
         {"537.5649347", "1.492222951043635"}, 
         {"615.5407735", "1.4939986110761265"}, 
         {"704.8234669", "1.495575901629637"}, 
         {"807.056398", "1.4969838811282072"}, 
         {"924.1148586", "1.4982483884424374"}, 
         {"1058.1233207", "1.499392470959433"}, 
         {"1211.6282633", "1.5004377940809206"}, 
         {"1387.3353205", "1.501402772215954"}, 
         {"1588.5867461", "1.5023057796416621"}, 
         {"1819.0431036", "1.5031631507739722"}, 
         {"2082.8424218", "1.5039903437938833"}, 
         {"2384.9980813", "1.5048030806130246"}, 
         {"2730.9213501", "1.5056158931598098"}, 
         {"3127.0580035", "1.5064439398227423"}, 
         {"3580.6495913", "1.507302346805826"}, 
         {"4099.9721706", "1.50820679162054"}, 
         {"4694.6546154", "1.5091740492859858"}, 
         {"5375.6786151", "1.5102219654951061"}, 
         {"6155.3786813", "1.5113695214862042"}, 
         {"7048.2346689", "1.5126380338497898"}, 
         {"8070.56398", "1.514050683531656"}, 
         {"9241.1485864", "1.5156334258433226"}, 
         {"9654.4739737", "1.5161528258434362"}});
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve").func("BHeff")
         .set("extrap", "linear");
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve").func("BHeff")
         .set("fununit", new String[]{"T"});
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve").func("BHeff")
         .set("argunit", new String[]{"A/m"});
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve").func("BHeff")
         .set("plotleftextrap", false);
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve").func("BHeff").set("defineinv", true);
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve").func("BHeff")
         .set("defineprimfun", true);
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve").set("normBeff", "BHeff(normHeffin)");
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve")
         .set("normHeff", "BHeff_inv(normBeffin)");
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve")
         .set("Wpmeff", "BHeff_prim(normHeffin)");
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve")
         .descr("normHeffin", "Effective magnetic field norm");
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve")
         .descr("normBeffin", "Effective magnetic flux density norm");
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve").addInput("magneticfield");
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve").addInput("magneticfluxdensity");

    model.component("comp1").physics("mf").feature("coil1").set("ConductorModel", "Multi");
    model.component("comp1").physics("mf").feature("coil1").set("CoilName", "Coil_1");
    model.component("comp1").physics("mf").feature("coil1").set("N", 100);
    model.component("comp1").physics("mf").feature("coil2").set("ConductorModel", "Multi");
    model.component("comp1").physics("mf").feature("coil2").set("CoilName", "1");
    model.component("comp1").physics("mf").feature("coil2").set("ICoil", "0[A]");
    model.component("comp1").physics("mf").feature("coil2").set("N", 100);
    model.component("comp1").physics("mf").feature("coil2").feature("ccc1").feature("ct1").set("Reverse", true);
    model.component("comp1").physics("mf").feature("pcond1").set("ConstitutiveRelationBH", "BHCurve");

    model.component("comp1").mesh("mesh1").feature("size").set("hauto", 3);
    model.component("comp1").mesh("mesh1").feature("size").set("custom", "on");
    model.component("comp1").mesh("mesh1").feature("size").set("hmax", "0.27500");
    model.component("comp1").mesh("mesh1").feature("size").set("hmin", "0.022000");
    model.component("comp1").mesh("mesh1").feature("size1").set("hauto", 3);
    model.component("comp1").mesh("mesh1").feature("size1").set("custom", "on");
    model.component("comp1").mesh("mesh1").feature("size1").set("hmax", "0.27500");
    model.component("comp1").mesh("mesh1").feature("size1").set("hmaxactive", true);
    model.component("comp1").mesh("mesh1").feature("size1").set("hmin", "0.0074080");
    model.component("comp1").mesh("mesh1").feature("size1").set("hminactive", true);
    model.component("comp1").mesh("mesh1").feature("size2").set("hauto", 1);
    model.component("comp1").mesh("mesh1").feature("size3").set("hauto", 4);
    model.component("comp1").mesh("mesh1").feature("size4").set("hauto", 1);
    model.component("comp1").mesh("mesh1").feature("size5").set("hauto", 4);
    model.component("comp1").mesh("mesh1").feature("dis1").set("type", "predefined");
    model.component("comp1").mesh("mesh1").run();

    model.study().create("std1");
    model.study("std1").create("ccc", "CoilCurrentCalculation");
    model.study("std1").create("stat", "Stationary");

    model.sol().create("sol1");
    model.sol("sol1").attach("std1");
    model.sol("sol1").create("su1", "StoreSolution");

    model.result().dataset().create("cpl1", "CutPlane");
    model.result().dataset().create("cpt1", "CutPoint3D");
    model.result().dataset().create("cpl2", "CutPlane");
    model.result().dataset().create("cpl3", "CutPlane");
    model.result().create("pg1", "PlotGroup3D");
    model.result("pg1").selection().geom("geom1", 3);
    model.result("pg1").selection().set(14, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32);
    model.result("pg1").create("surf1", "Surface");
    model.result("pg1").create("surf2", "Surface");
    model.result("pg1").create("arws1", "ArrowSurface");
    model.result("pg1").create("surf3", "Surface");
    model.result("pg1").create("arws2", "ArrowSurface");
    model.result("pg1").feature("surf1").set("expr", "mf.Bz");
    model.result().export().create("data1", "Data");

    model.sol("sol1").createAutoSequence("std1");
    model.sol("sol1").feature("su1").label("Solution Store 1.1");
    model.sol("sol2").label("Solution Store 1");

    model.study("std1").runNoGen();

    model.result().dataset("cpl1").set("quickplane", "zx");
    model.result().dataset("cpt1").label("Planar_Cross_Cut");
    model.result().dataset("cpt1").set("method", "grid");
    model.result().dataset("cpt1").set("gridx", "range(-2,0.013377926421404682,2)");
    model.result().dataset("cpt1").set("gridy", 0);
    model.result().dataset("cpt1").set("gridz", "range(-2,0.013377926421404682,2)");
    model.result().dataset("cpl2").set("quickplane", "xy");
    model.result().dataset("cpl3").set("quickplane", "xy");
    model.result().dataset("cpl3").set("quickz", 1.1);
    model.result("pg1").set("data", "cpl1");
    model.result("pg1").feature("surf1").set("colortable", "Wave");
    model.result("pg1").feature("surf1").set("colorscalemode", "linearsymmetric");
    model.result("pg1").feature("surf1").set("evaluationsettings", "parent");
    model.result("pg1").feature("surf1").set("resolution", "normal");
    model.result("pg1").feature("surf2").set("data", "cpl2");
    model.result("pg1").feature("surf2").set("rangecoloractive", true);
    model.result("pg1").feature("surf2").set("rangecolormin", -0.0016634155366644383);
    model.result("pg1").feature("surf2").set("rangecolormax", 0.0018936622835733791);
    model.result("pg1").feature("surf2").set("rangedataactive", true);
    model.result("pg1").feature("surf2").set("rangedatamin", -0.0016634155366644383);
    model.result("pg1").feature("surf2").set("rangedatamax", 0.0018936622835733791);
    model.result("pg1").feature("surf2").set("colortable", "Wave");
    model.result("pg1").feature("surf2").set("colorlegend", false);
    model.result("pg1").feature("surf2").set("colorscalemode", "linearsymmetric");
    model.result("pg1").feature("surf2").set("evaluationsettings", "parent");
    model.result("pg1").feature("surf2").set("resolution", "normal");
    model.result("pg1").feature("arws1").set("data", "cpl2");
    model.result("pg1").feature("arws1").set("evaluationsettings", "parent");
    model.result("pg1").feature("arws1").set("scale", 552.6056565027359);
    model.result("pg1").feature("arws1").set("scaleactive", false);
    model.result("pg1").feature("surf3").set("data", "cpl3");
    model.result("pg1").feature("surf3").set("rangecoloractive", true);
    model.result("pg1").feature("surf3").set("rangecolormin", -0.0016634155366644383);
    model.result("pg1").feature("surf3").set("rangecolormax", 0.0018936622835733791);
    model.result("pg1").feature("surf3").set("rangedataactive", true);
    model.result("pg1").feature("surf3").set("rangedatamin", -0.0016634155366644383);
    model.result("pg1").feature("surf3").set("rangedatamax", 0.0018936622835733791);
    model.result("pg1").feature("surf3").set("colortable", "Wave");
    model.result("pg1").feature("surf3").set("colorlegend", false);
    model.result("pg1").feature("surf3").set("colorscalemode", "linearsymmetric");
    model.result("pg1").feature("surf3").set("evaluationsettings", "parent");
    model.result("pg1").feature("surf3").set("resolution", "normal");
    model.result("pg1").feature("arws2").set("data", "cpl3");
    model.result("pg1").feature("arws2").set("evaluationsettings", "parent");
    model.result("pg1").feature("arws2").set("scale", 257.83076629922493);
    model.result("pg1").feature("arws2").set("scaleactive", false);
    model.result().export("data1").label("Planar_Cross_Cut");
    model.result().export("data1").set("data", "cpt1");
    model.result().export("data1").set("expr", new String[]{"mf.Bx", "mf.By", "mf.Bz"});
    model.result().export("data1").set("unit", new String[]{"T", "T", "T"});
    model.result().export("data1")
         .set("descr", new String[]{"Magnetic flux density, x-component", "Magnetic flux density, y-component", "Magnetic flux density, z-component"});
    model.result().export("data1")
         .set("filename", "C:\\Users\\'ej221'\\OneDrive - Imperial College London\\PhD\\21 Design and Procurement\\21-2 EM Coils\\COMSOL\\2Coil_andYoke_OneCoilExcitation.txt");
    model.result().export("data1").set("alwaysask", true);
    model.result().export("data1").set("resolution", "fine");
    model.result().export("data1").set("separator", ",");

    model.component("comp1").geom("geom1").export().setType("stlbin");

    model.component("comp1").view("view1").hideObjects().create("hide1");
    model.component("comp1").view("view1").hideObjects("hide1").init();
    model.component("comp1").view("view1").hideObjects("hide1").add("blk6");

    model.component("comp1").geom("geom1").export().selection().set("par1", "uni1");

    model.label("TwoCoil_andYoke.mph");

    return model;
  }

  public static void main(String[] args) {
    Model model = run();
    run2(model);
  }

}
