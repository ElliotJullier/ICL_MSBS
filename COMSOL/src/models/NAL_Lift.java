/*
 * NAL_Lift.java
 */

import com.comsol.model.*;
import com.comsol.model.util.*;

/** Model exported on Oct 30 2026, 08:47 by COMSOL 6.4.0.429. */
public class NAL_Lift {

  public static Model run() {
    Model model = ModelUtil.create("Model");

    model
         .modelPath("D:\\OneDrive - Imperial College London\\PhD\\21 Design and Procurement\\21-2 EM Coils\\COMSOL\\COMSOL Files");

    model.component().create("comp1", true);

    model.component("comp1").geom().create("geom1", 3);
    model.component("comp1").geom("geom1").geomRep("cadps");
    model.component("comp1").geom("geom1").designBooleans(false);

    model.component("comp1").mesh().create("mesh1");
    model.component("comp1").mesh("mesh1").contribute("geom/detail", true);

    model.component("comp1").physics().create("mf", "InductionCurrents", "geom1");

    model.study().create("std1");
    model.study("std1").create("ccc", "CoilCurrentCalculation");
    model.study("std1").feature("ccc").set("CoilName", "1");
    model.study("std1").feature("ccc").set("outputmap", new String[]{});
    model.study("std1").feature("ccc").set("ngenAUX", "1");
    model.study("std1").feature("ccc").set("goalngenAUX", "1");
    model.study("std1").feature("ccc").set("ngenAUX", "1");
    model.study("std1").feature("ccc").set("goalngenAUX", "1");

    model.param().set("smol_side", "200 [mm]");
    model.param().descr("smol_side", "Char size of non axial coils");
    model.param().set("big_size", "620 [mm]");
    model.param().descr("big_size", "Char size of axial coils");
    model.param().set("axisl_turns", "50");
    model.param().descr("axisl_turns", "Number of turns of axial");
    model.param().rename("axisl_turns", "axial_turns");
    model.param().set("Lift_turns", "200");
    model.param().descr("Lift_turns", "Number of turns in the lift coils");
    model.param().set("side_turns", "100");
    model.param().descr("side_turns", "Number of turns in the side coils");
    model.param().set("I_drag", "220 [A]");
    model.param().descr("I_drag", "I_drag");
    model.param().set("I_side", "98.5 [A]");
    model.param().descr("I_side", "I_side");
    model.param().set("I_list", "80.8 [A]");
    model.param().descr("I_list", "I_lift");
    model.param().rename("I_list", "I_lift");
    model.param().set("I_pitch", "80.1 [A]");
    model.param().descr("I_pitch", "I_pitch");
    model.param().set("I_yaw", "98.5 [A]");
    model.param().descr("I_yaw", "I_yaw");
    model.param().set("smol_inner_size", "smol_side/2");
    model.param().rename("big_size", "big_side");
    model.param().descr("smol_inner_size", "Assumed inner diameter of smol coils");
    model.param().set("smol_height", "smol_side/2");
    model.param().descr("smol_height", "Assumed height of smol coils");
    model.param().set("axial_width", "3/8*smol_side");
    model.param().descr("axial_width", "Assumed width of axial coils");
    model.param().set("yoke_thickness", "smol_height/2");
    model.param().descr("yoke_thickness", "Assumed thickness of yoke");
    model.param().set("yoke_width", "3smol_side");
    model.param().remove("yoke_width");

    model.component("comp1").geom("geom1").create("blk1", "Block");
    model.component("comp1").geom("geom1").feature("blk1").label("Domain");
    model.component("comp1").geom("geom1").feature("blk1").set("size", new double[]{2.5, 2.5, 2.5});
    model.component("comp1").geom("geom1").feature("blk1").set("base", "center");
    model.component("comp1").geom("geom1").feature("blk1").set("layerleft", true);
    model.component("comp1").geom("geom1").feature("blk1").set("layerright", true);
    model.component("comp1").geom("geom1").feature("blk1").set("layerfront", true);
    model.component("comp1").geom("geom1").feature("blk1").set("layerback", true);
    model.component("comp1").geom("geom1").feature("blk1").set("layertop", true);
    model.component("comp1").geom("geom1").feature("blk1").setIndex("layer", 0.2, 0);
    model.component("comp1").geom("geom1").runPre("fin");

    model.param().set("axial_sep", "2* smol_side");
    model.param().descr("axial_sep", "Assumed separation between front and rear coil sets");

    model.component("comp1").geom("geom1").create("blk2", "Block");
    model.component("comp1").geom("geom1").feature("blk2").set("size", new String[]{"smol_side", "smol_side", "1"});
    model.component("comp1").geom("geom1").feature("blk2").setIndex("size", "smol_height", 2);
    model.component("comp1").geom("geom1").feature("blk2").set("base", "center");
    model.component("comp1").geom("geom1").feature("blk2")
         .set("pos", new String[]{"axial_sep", "0", "big_side/2 + smol_height/2"});
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk2").label("Coil1 Outer");
    model.component("comp1").geom("geom1").create("blk3", "Block");
    model.component("comp1").geom("geom1").feature("blk3").label("Coil1 Inner");
    model.component("comp1").geom("geom1").feature("blk3").set("size", new String[]{"smol_inner_size", "1", "1"});
    model.component("comp1").geom("geom1").feature("blk3").setIndex("size", "smol_inn", 1);
    model.component("comp1").geom("geom1").feature("blk3").setIndex("size", "smol_inner_size", 1);
    model.component("comp1").geom("geom1").feature("blk3").setIndex("size", "smol_height", 2);
    model.component("comp1").geom("geom1").feature("blk3").set("base", "center");
    model.component("comp1").geom("geom1").feature("blk3").set("pos", new String[]{"axial_sep", "0", "0"});
    model.component("comp1").geom("geom1").feature("blk2").setIndex("pos", "axial_sep/2+smol_side/2", 0);
    model.component("comp1").geom("geom1").feature("blk3")
         .set("pos", new String[]{"axial_sep/2 + smol_side/2", "0", "0"});
    model.component("comp1").geom("geom1").feature("blk3").setIndex("pos", "big_side/2 + smol_height/2", 2);
    model.component("comp1").geom("geom1").runPre("fin");

    model.component("comp1").view("view1").hideObjects().create("hide1");
    model.component("comp1").view("view1").hideObjects("hide1").init(3);
    model.component("comp1").view("view1").hideObjects("hide1").add("blk1", 11);
    model.component("comp1").view("view1").hideObjects("hide1").add("blk1", 14);

    model.component("comp1").geom("geom1").create("dif1", "Difference");
    model.component("comp1").geom("geom1").feature("dif1").selection("input").set("blk2");
    model.component("comp1").geom("geom1").feature("dif1").selection("input2").set("blk3");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").create("mir1", "Mirror");
    model.component("comp1").geom("geom1").feature("mir1").selection("input").set("dif1");
    model.component("comp1").geom("geom1").feature("mir1").set("keep", true);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("mir1").label("Coil3 Mirror");
    model.component("comp1").geom("geom1").feature("dif1").label("Coil1 Final");
    model.component("comp1").geom("geom1").create("blk4", "Block");
    model.component("comp1").geom("geom1").feature("blk4").label("Coil2 Outer");
    model.component("comp1").geom("geom1").feature("blk4").set("size", new String[]{"smol_side", "smol_side", "1"});
    model.component("comp1").geom("geom1").feature("blk4").setIndex("size", "smol_height", 2);
    model.component("comp1").geom("geom1").feature("blk4").set("base", "center");
    model.component("comp1").geom("geom1").feature("blk4")
         .set("pos", new String[]{"axial_sep/2 + smol_side/2", "0", "0"});
    model.component("comp1").geom("geom1").feature("blk4").set("axistype", "x");
    model.component("comp1").geom("geom1").feature("blk4").set("rot", 90);
    model.component("comp1").geom("geom1").feature("blk4").setIndex("pos", "big_side/2 + smol_height/2", 2);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk4").setIndex("pos", "", 2);
    model.component("comp1").geom("geom1").feature("blk4").setIndex("pos", "big_side/2 + smol_height/2", 1);
    model.component("comp1").geom("geom1").feature("blk4").setIndex("pos", 0, 2);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk4").set("rot", 0);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").run("blk4");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk4").set("rot", 10);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk4").set("rot", 0);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk4").set("axistype", "z");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").create("rot1", "Rotate");
    model.component("comp1").geom("geom1").feature("rot1").set("axistype", "x");
    model.component("comp1").geom("geom1").feature("rot1").set("rot", 90);
    model.component("comp1").geom("geom1").run("blk4");
    model.component("comp1").geom("geom1").feature("rot1").selection("input").set("blk4");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("rot1").set("specify", "eulerang");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("rot1").set("eulerang", new double[]{0, 0, 90});
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("rot1").set("specify", "axis");
    model.component("comp1").geom("geom1").feature("blk4").setIndex("pos", 0, 1);
    model.component("comp1").geom("geom1").feature("blk4").setIndex("pos", "big_side/2 + smol_height/2", 2);
    model.component("comp1").geom("geom1").runPre("fin");

    model.component("comp1").view("view1").hideObjects().clear();
    model.component("comp1").view("view1").hideObjects().create("hide1");
    model.component("comp1").view("view1").hideObjects("hide1").init(3);
    model.component("comp1").view("view1").hideObjects("hide1").add("blk1", 23);
    model.component("comp1").view("view1").hideObjects("hide1").add("blk1", 14);
    model.component("comp1").view("view1").hideObjects("hide1").add("blk1", 17);
    model.component("comp1").view("view1").hideObjects("hide1").add("blk1", 26);

    model.component("comp1").geom("geom1").feature("rot1").set("rot", -90);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").create("blk5", "Block");
    model.component("comp1").geom("geom1").feature("blk5").label("Coil2 Inner");
    model.component("comp1").geom("geom1").feature("blk5").set("size", new String[]{"smol_inner_size", "1", "1"});
    model.component("comp1").geom("geom1").feature("blk5").setIndex("size", "smol_inner_size", 1);
    model.component("comp1").geom("geom1").feature("blk5").setIndex("size", "smol_height", 2);
    model.component("comp1").geom("geom1").feature("blk5").set("base", "center");
    model.component("comp1").geom("geom1").feature("blk5")
         .set("pos", new String[]{"axial_sep/2 + smol_side/2", "0", "0"});
    model.component("comp1").geom("geom1").feature("blk5").setIndex("pos", "big_side/2 + smol_height/2", 2);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature().move("blk5", 6);
    model.component("comp1").geom("geom1").run("blk5");
    model.component("comp1").geom("geom1").create("dif2", "Difference");
    model.component("comp1").geom("geom1").feature("dif2").selection("input").set("blk4");
    model.component("comp1").geom("geom1").feature("dif2").selection("input2").set("blk5");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("dif2").label("Coil2 Diff");
    model.component("comp1").geom("geom1").feature("rot1").label("Coil 2 Rotate");
    model.component("comp1").geom("geom1").create("mir2", "Mirror");
    model.component("comp1").geom("geom1").feature("mir2").selection("input").set("rot1");
    model.component("comp1").geom("geom1").feature("mir2").set("keep", true);
    model.component("comp1").geom("geom1").feature("mir2").set("axis", new double[]{0, 1, 0});
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("mir2").label("Coil 4 Mirror");
    model.component("comp1").geom("geom1").create("blk6", "Block");
    model.component("comp1").geom("geom1").feature("blk6").set("size", new String[]{"smol_inner_size", "1", "1"});
    model.component("comp1").geom("geom1").feature("blk6").setIndex("size", "yoke_thickness", 2);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk6").set("base", "center");
    model.component("comp1").geom("geom1").feature("blk6")
         .set("pos", new String[]{"axial_sep/2 + smol_side/2", "0", "0"});
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk6").setIndex("pos", "big_side/2 + smol_height/2 + 5[mm]", 2);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk6").setIndex("pos", "big_side/2 + smol_height + 5[mm]", 2);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk6").setIndex("size", "2*yoke_thickness", 2);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk6").setIndex("size", "yoke_thickness", 2);
    model.component("comp1").geom("geom1").feature("blk6")
         .setIndex("pos", "big_side/2 + smol_height + yoke_thickness/2+ 5[mm]", 2);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk6")
         .setIndex("pos", "big_side/2 + smol_height + yoke_thickness/2+ 0[mm]", 2);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk6")
         .setIndex("pos", "big_side/2 + smol_height + yoke_thickness/2+ 5[mm]", 2);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk6")
         .setIndex("size", "big_side + 2*smol_height+ 2* yoke_thickness", 1);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk6")
         .setIndex("size", "big_side + 2*smol_height+ 2* yoke_thickness + 10 [mm]", 1);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk6").label("FrontYoke_Top");
    model.component("comp1").geom("geom1").create("blk7", "Block");
    model.component("comp1").geom("geom1").feature("blk7").set("size", new String[]{"smol_inner_size", "1", "1"});
    model.component("comp1").geom("geom1").feature("blk7").setIndex("size", "smol_inner_size", 1);
    model.component("comp1").geom("geom1").feature("blk7").setIndex("size", "smol_height + 5[mm]", 2);
    model.component("comp1").geom("geom1").feature("blk7").set("base", "center");
    model.component("comp1").geom("geom1").feature("blk7")
         .set("pos", new String[]{"axial_sep/2 + smol_side/2", "0", "0"});
    model.component("comp1").geom("geom1").feature("blk7")
         .setIndex("pos", "big_side/2 + smol_height/2 + 2.5 [mm]", 2);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk7").setIndex("size", "0.9*smol_inner_size", 0);
    model.component("comp1").geom("geom1").feature("blk7").setIndex("size", "0.9*smol_inner_size", 1);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk6").setIndex("size", "0.9*smol_inner_size", 0);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk6")
         .setIndex("pos", "big_side/2 + smol_height + 0.9*yoke_thickness/2+ 5[mm]", 2);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk6")
         .setIndex("pos", "big_side/2 + smol_height + yoke_thickness/2+ 5[mm]", 2);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk7").label("Coil1 Core");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").create("uni1", "Union");
    model.component("comp1").geom("geom1").feature("uni1").selection("input").set("blk6", "blk7");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("uni1").label("Coil1 Core and Top Yoke");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").create("mir3", "Mirror");
    model.component("comp1").geom("geom1").feature("mir3").selection("input").set("uni1");
    model.component("comp1").geom("geom1").feature("mir3").set("keep", true);
    model.component("comp1").geom("geom1").feature("mir3").label("Coil3 Core and Yoke Mirror");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").create("rot2", "Rotate");
    model.component("comp1").geom("geom1").feature("rot2").selection("input").set("uni1");
    model.component("comp1").geom("geom1").feature("rot2").set("keep", true);
    model.component("comp1").geom("geom1").feature("rot2").set("axistype", "x");
    model.component("comp1").geom("geom1").feature("rot2").set("rot", -90);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("rot2").label("Coil2 Core and Yoke");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").create("mir4", "Mirror");
    model.component("comp1").geom("geom1").feature("mir4").selection("input").set("rot2");
    model.component("comp1").geom("geom1").feature("mir4").set("keep", true);
    model.component("comp1").geom("geom1").feature("mir4").set("axis", new double[]{0, 1, 0});
    model.component("comp1").geom("geom1").feature("mir4").label("Coil4 Core and Mirror");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").create("uni2", "Union");
    model.component("comp1").geom("geom1").feature("uni2").selection("input").set("mir3", "mir4", "rot2", "uni1");
    model.component("comp1").geom("geom1").feature("uni2").label("Front Yoke and Core Union");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").create("blk8", "Block");
    model.component("comp1").geom("geom1").feature("blk8").label("Coil 0 Outer");
    model.component("comp1").geom("geom1").feature("blk8")
         .set("size", new String[]{"big_size + 2*axial_width", "1", "1"});
    model.component("comp1").geom("geom1").feature("blk8").setIndex("size", 0.1, 1);
    model.component("comp1").geom("geom1").feature("blk8").setIndex("size", 0.2, 2);
    model.component("comp1").geom("geom1").run("uni2");
    model.component("comp1").geom("geom1").feature("blk8")
         .set("size", new String[]{"big_side + 2*axial_width", "0.1", "0.2"});
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk8")
         .set("size", new String[]{"", "big_side + 2*axial_width", "0.2"});
    model.component("comp1").geom("geom1").feature("blk8").setIndex("size", "big_side + 2*axial_width", 2);
    model.component("comp1").geom("geom1").feature("blk8").setIndex("size", "axial_width", 0);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk8").set("base", "center");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk8")
         .set("pos", new String[]{"axial_sep/2 + smol_side + 20 [mm]", "0", "0"});
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("blk8")
         .set("pos", new String[]{"axial_sep/2 + smol_side + axial_width/2 + 20 [mm]", "0", "0"});
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature().duplicate("blk9", "blk8");
    model.component("comp1").geom("geom1").feature("blk9").label("Coil 0 Inner");
    model.component("comp1").geom("geom1").feature("blk9").setIndex("size", "big_side", 1);
    model.component("comp1").geom("geom1").feature("blk9").setIndex("size", "big_side", 2);
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").create("dif3", "Difference");
    model.component("comp1").geom("geom1").feature("dif3").selection("input").set("blk8");
    model.component("comp1").geom("geom1").feature("dif3").selection("input2").set("blk9");
    model.component("comp1").geom("geom1").feature("dif3").label("Coil 0 Final");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").create("wp1", "WorkPlane");
    model.component("comp1").geom("geom1").feature("wp1").set("unite", true);
    model.component("comp1").geom("geom1").feature("wp1").label("Work Plane Coils 0 2 and 4");
    model.component("comp1").geom("geom1").run("wp1");
    model.component("comp1").geom("geom1").create("wp2", "WorkPlane");
    model.component("comp1").geom("geom1").feature("wp2").set("unite", true);
    model.component("comp1").geom("geom1").feature("wp2").set("quickplane", "zx");
    model.component("comp1").geom("geom1").feature("wp2").label("Work Plane Coils 1 and 3");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").create("par1", "Partition");
    model.component("comp1").geom("geom1").feature("par1").selection("input").set("dif1");
    model.component("comp1").geom("geom1").feature("par1").selection("input").init();
    model.component("comp1").geom("geom1").feature("par1").selection("input").set("dif3", "mir2", "rot1");
    model.component("comp1").geom("geom1").feature("par1").set("partitionwith", "workplane");
    model.component("comp1").geom("geom1").feature("par1").set("workplane", "wp1");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").feature("par1").label("Partition Coils 0 2 and 4");
    model.component("comp1").geom("geom1").create("par2", "Partition");
    model.component("comp1").geom("geom1").feature("par2").selection("input").set("dif1", "mir1");
    model.component("comp1").geom("geom1").feature("par2").set("partitionwith", "workplane");
    model.component("comp1").geom("geom1").feature("par2").label("Partition Coils 1 and 3");
    model.component("comp1").geom("geom1").runPre("fin");
    model.component("comp1").geom("geom1").create("mir5", "Mirror");
    model.component("comp1").geom("geom1").feature("mir5").selection("input").set("par1", "par2", "uni2");
    model.component("comp1").geom("geom1").feature("mir5").label("Rear Section Mirror");
    model.component("comp1").geom("geom1").feature("mir5").set("keep", true);
    model.component("comp1").geom("geom1").feature("mir5").set("axis", new double[]{1, 0, 0});
    model.component("comp1").geom("geom1").run("mir5");

    model.component("comp1").view("view1").hideObjects("hide1").add("blk1", 11);
    model.component("comp1").view("view1").hideObjects("hide1").add("blk1", 20);
    model.component("comp1").view("view1").hideObjects().clear();
    model.component("comp1").view("view1").hideObjects().create("hide1");
    model.component("comp1").view("view1").hideObjects("hide1").init(3);
    model.component("comp1").view("view1").hideObjects("hide1").add("blk1", 20);
    model.component("comp1").view("view1").hideObjects("hide1").add("blk1", 11);
    model.component("comp1").view("view1").hideObjects("hide1").add("blk1", 23);
    model.component("comp1").view("view1").hideObjects("hide1").add("blk1", 14);
    model.component("comp1").view("view1").hideObjects("hide1").add("par1(1)", 2);
    model.component("comp1").view("view1").hideObjects("hide1").add("par1(1)", 1);

    model.param().set("yoke_thickness", "1.2/2* smol_height");

    model.component("comp1").geom("geom1").run("fin");

    model.component("comp1").view("view1").hideObjects().clear();
    model.component("comp1").view("view1").hideObjects().create("hide1");
    model.component("comp1").view("view1").hideObjects("hide1").init(3);
    model.component("comp1").view("view1").hideObjects("hide1").add("fin", 67);
    model.component("comp1").view("view1").hideObjects("hide1").add("fin", 64);
    model.component("comp1").view("view1").hideObjects("hide1").add("fin", 14);
    model.component("comp1").view("view1").hideObjects("hide1").add("fin", 11);

    model.param().set("axial_width", "1/8*smol_side");

    model.component("comp1").geom("geom1").run("fin");
    model.component("comp1").geom("geom1").feature("blk8")
         .set("pos", new String[]{"axial_sep/2 + smol_side + axial_width/2 + 10 [mm]", "0", "0"});
    model.component("comp1").geom("geom1").feature("blk9")
         .set("pos", new String[]{"axial_sep/2 + smol_side + axial_width/2 + 10 [mm]", "0", "0"});
    model.component("comp1").geom("geom1").runPre("fin");

    model.component("comp1").coordSystem().create("ie1", "InfiniteElement");

    model.component("comp1").geom("geom1").run();

    model.component("comp1").view("view1").hideObjects().clear();
    model.component("comp1").view("view1").hideEntities().clear();

    model.component("comp1").coordSystem("ie1").selection()
         .set(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 15, 16, 17, 18, 63, 64, 65, 66, 67, 68, 69, 70, 71);

    model.component("comp1").material().create("mat1", "Common");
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

    return model;
  }

  public static Model run2(Model model) {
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

    model.component("comp1").view("view1").hideEntities().create("hide1");
    model.component("comp1").view("view1").hideEntities("hide1").geom(3);
    model.component("comp1").view("view1").hideEntities("hide1").add(70);
    model.component("comp1").view("view1").hideEntities("hide1").add(71);
    model.component("comp1").view("view1").hideEntities("hide1").add(67);
    model.component("comp1").view("view1").hideEntities("hide1").add(68);
    model.component("comp1").view("view1").hideEntities("hide1").add(15);
    model.component("comp1").view("view1").hideEntities("hide1").add(18);
    model.component("comp1").view("view1").hideEntities("hide1").add(17);
    model.component("comp1").view("view1").hideEntities("hide1").add(14);

    model.component("comp1").material().create("mat2", "Common");
    model.component("comp1").material("mat2").propertyGroup()
         .create("Enu", "Enu", "Young's modulus and Poisson's ratio");
    model.component("comp1").material("mat2").propertyGroup().create("linzRes", "linzRes", "Linearized resistivity");
    model.component("comp1").material("mat2").label("Copper");
    model.component("comp1").material("mat2").set("family", "copper");
    model.component("comp1").material("mat2").propertyGroup("def")
         .set("relpermeability", new String[]{"1", "0", "0", "0", "1", "0", "0", "0", "1"});
    model.component("comp1").material("mat2").propertyGroup("def")
         .set("electricconductivity", new String[]{"5.998e7[S/m]", "0", "0", "0", "5.998e7[S/m]", "0", "0", "0", "5.998e7[S/m]"});
    model.component("comp1").material("mat2").propertyGroup("def").set("heatcapacity", "385[J/(kg*K)]");
    model.component("comp1").material("mat2").propertyGroup("def")
         .set("relpermittivity", new String[]{"1", "0", "0", "0", "1", "0", "0", "0", "1"});
    model.component("comp1").material("mat2").propertyGroup("def").set("emissivity", "0.5");
    model.component("comp1").material("mat2").propertyGroup("def").set("density", "8940[kg/m^3]");
    model.component("comp1").material("mat2").propertyGroup("def")
         .set("thermalconductivity", new String[]{"400[W/(m*K)]", "0", "0", "0", "400[W/(m*K)]", "0", "0", "0", "400[W/(m*K)]"});
    model.component("comp1").material("mat2").propertyGroup("Enu").set("E", "126e9[Pa]");
    model.component("comp1").material("mat2").propertyGroup("Enu").set("nu", "0.34");
    model.component("comp1").material("mat2").propertyGroup("linzRes").set("rho0", "1.667e-8[ohm*m]");
    model.component("comp1").material("mat2").propertyGroup("linzRes").set("alpha", "3.862e-3[1/K]");
    model.component("comp1").material("mat2").propertyGroup("linzRes").set("Tref", "293.15[K]");
    model.component("comp1").material("mat2").propertyGroup("linzRes").addInput("temperature");
    model.component("comp1").material("mat2").selection().set();

    model.component("comp1").selection().create("sel1", "Explicit");
    model.component("comp1").selection("sel1")
         .set(19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 41, 42, 43, 44, 45, 46, 47, 48, 61, 62);
    model.component("comp1").selection("sel1").label("All Coils");
    model.component("comp1").selection().create("sel2", "Explicit");
    model.component("comp1").selection("sel2").set(49, 50, 51, 52, 53, 54, 55, 56, 57, 58, 59, 60);
    model.component("comp1").selection("sel2").label("Yoke 1");
    model.component("comp1").selection().create("sel3", "Explicit");
    model.component("comp1").selection("sel3").set(29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40);
    model.component("comp1").selection("sel3").label("Yoke 2");

    model.component("comp1").material("mat2").selection().named("sel1");
    model.component("comp1").material().create("mat3", "Common");
    model.component("comp1").material("mat3").propertyGroup().create("BHCurve", "BHCurve", "B-H Curve");
    model.component("comp1").material("mat3").propertyGroup("BHCurve").func().create("BH", "Interpolation");
    model.component("comp1").material("mat3").propertyGroup()
         .create("EffectiveBHCurve", "EffectiveBHCurve", "Effective B-H Curve");
    model.component("comp1").material("mat3").propertyGroup("EffectiveBHCurve").func()
         .create("BHeff", "Interpolation");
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
    model.component("comp1").material("mat3").selection().named("sel2");
    model.component("comp1").material("mat3").selection().named("sel1");
    model.component("comp1").material("mat3").selection().named("sel2");
    model.component("comp1").material("mat3").selection().named("sel3");
    model.component("comp1").material("mat3").selection().set(1);

    model.component("comp1").selection("sel2").label("Yoke_1");
    model.component("comp1").selection("sel3").label("Yoke_2");

    model.component("comp1").material("mat3").selection()
         .set(29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 49, 50, 51, 52, 53, 54, 55, 56, 57, 58, 59, 60);

    model.component("comp1").physics("mf").create("coil1", "Coil", 3);
    model.component("comp1").physics("mf").feature("coil1").selection().set(44, 46);
    model.component("comp1").physics("mf").feature("coil1").set("ConductorModel", "Multi");
    model.component("comp1").physics("mf").feature("coil1").feature("ccc1").feature("ct1").selection().set(353);

    model.component("comp1").view("view1").hideEntities().create("hide2");
    model.component("comp1").view("view1").hideEntities("hide2").geom(2);
    model.component("comp1").view("view1").hideEntities("hide2").add(362);
    model.component("comp1").view("view1").hideEntities("hide2").add(360);
    model.component("comp1").view("view1").hideEntities("hide2").add(364);
    model.component("comp1").view("view1").hideEntities("hide2").add(363);
    model.component("comp1").view("view1").hideEntities("hide2").add(361);
    model.component("comp1").view("view1").hideEntities("hide2").add(359);
    model.component("comp1").view("view1").hideEntities("hide2").add(358);
    model.component("comp1").view("view1").hideEntities("hide2").add(226);
    model.component("comp1").view("view1").hideEntities("hide2").add(357);
    model.component("comp1").view("view1").hideEntities("hide2").add(224);
    model.component("comp1").view("view1").hideEntities("hide2").add(223);
    model.component("comp1").view("view1").hideEntities("hide2").add(222);
    model.component("comp1").view("view1").hideEntities("hide2").add(220);
    model.component("comp1").view("view1").hideEntities("hide2").add(218);
    model.component("comp1").view("view1").hideEntities("hide2").add(217);
    model.component("comp1").view("view1").hideEntities("hide2").add(219);
    model.component("comp1").view("view1").hideEntities("hide2").add(221);
    model.component("comp1").view("view1").hideEntities("hide2").add(382);
    model.component("comp1").view("view1").hideEntities("hide2").add(381);
    model.component("comp1").view("view1").hideEntities("hide2").add(84);
    model.component("comp1").view("view1").hideEntities("hide2").add(83);

    model.component("comp1").physics("mf").feature("coil1").feature("ccc1").feature("ct1").set("Reverse", true);
    model.component("comp1").physics("mf").feature("coil1").set("ICoil", "I_lift");
    model.component("comp1").physics("mf").feature("coil1").set("N", "Lift_turns");
    model.component("comp1").physics("mf").create("coil2", "Coil", 3);
    model.component("comp1").physics("mf").feature("coil2").selection().set(43, 45);
    model.component("comp1").physics("mf").feature("coil2").label("Domain Coil 3");
    model.component("comp1").physics("mf").feature("coil2").set("ConductorModel", "Multi");
    model.component("comp1").physics("mf").feature("coil2").set("ICoil", "I_lift");
    model.component("comp1").physics("mf").feature("coil2").set("N", "Lift_turns");
    model.component("comp1").physics("mf").feature("coil2").feature("ccc1").feature("ct1").selection().set(351);
    model.component("comp1").physics("mf").feature("coil2").feature("ccc1").feature("ct1").set("Reverse", true);
    model.component("comp1").physics("mf").create("coil3", "Coil", 3);
    model.component("comp1").physics("mf").feature("coil3").selection().set(47, 48);
    model.component("comp1").physics("mf").feature("coil3").label("Domain Coil 2");
    model.component("comp1").physics("mf").feature("coil3").set("ConductorModel", "Multi");
    model.component("comp1").physics("mf").feature("coil3").set("ICoil", "I_side");
    model.component("comp1").physics("mf").feature("coil3").set("N", "side_turns");
    model.component("comp1").physics("mf").feature("coil3").feature("ccc1").feature("ct1").selection().set(356);
    model.component("comp1").physics("mf").feature("coil3").set("ICoil", "0 [A]");
    model.component("comp1").physics("mf").create("coil4", "Coil", 3);
    model.component("comp1").physics("mf").feature("coil4").selection().set(41, 42);
    model.component("comp1").physics("mf").feature("coil4").set("ConductorModel", "Multi");
    model.component("comp1").physics("mf").feature("coil4").set("ICoil", "0[A]");
    model.component("comp1").physics("mf").feature("coil4").set("N", "side_turns");
    model.component("comp1").physics("mf").create("coil5", "Coil", 3);
    model.component("comp1").physics("mf").feature("coil5").selection().set(61, 62);
    model.component("comp1").physics("mf").feature("coil5").label("Domain Coil 0");
    model.component("comp1").physics("mf").feature("coil2").set("CoilName", "3");
    model.component("comp1").physics("mf").feature("coil3").set("CoilName", "2");
    model.component("comp1").physics("mf").feature("coil5").set("CoilName", "0");
    model.component("comp1").physics("mf").feature("coil5").set("ConductorModel", "Multi");
    model.component("comp1").physics("mf").feature("coil5").set("ICoil", "0[A]");
    model.component("comp1").physics("mf").feature("coil5").set("N", "axial_turns");
    model.component("comp1").physics("mf").feature("coil5").feature("ccc1").feature("ct1").selection().set(378);
    model.component("comp1").physics("mf").feature("coil5").feature("ccc1").feature("ct1").set("Reverse", true);
    model.component("comp1").physics("mf").feature().move("coil5", 3);
    model.component("comp1").physics("mf").feature().move("coil3", 5);
    model.component("comp1").physics("mf").create("coil6", "Coil", 3);
    model.component("comp1").physics("mf").feature("coil6").selection().set(24, 26);
    model.component("comp1").physics("mf").feature("coil6").label("Domain Coil 5");
    model.component("comp1").physics("mf").feature("coil6").set("ConductorModel", "Multi");
    model.component("comp1").physics("mf").feature("coil6").set("ICoil", "-I_lift");
    model.component("comp1").physics("mf").feature("coil6").set("N", "Lift_turns");
    model.component("comp1").physics("mf").feature("coil6").feature("ccc1").feature("ct1").selection().set(213);
    model.component("comp1").physics("mf").feature("coil6").feature("ccc1").feature("ct1").set("Reverse", true);
    model.component("comp1").physics("mf").create("coil7", "Coil", 3);
    model.component("comp1").physics("mf").feature("coil7").selection().set(27, 28);
    model.component("comp1").physics("mf").feature("coil7").label("Domain Coil 6");
    model.component("comp1").physics("mf").feature("coil7").set("ConductorModel", "Multi");
    model.component("comp1").physics("mf").feature("coil7").set("ICoil", "0[A]");
    model.component("comp1").physics("mf").feature("coil7").set("N", "side_turns");
    model.component("comp1").physics("mf").feature("coil7").feature("ccc1").feature("ct1").selection().set(216);
    model.component("comp1").physics("mf").feature("coil4").feature("ccc1").feature("ct1").selection().set(347);
    model.component("comp1").physics("mf").create("coil8", "Coil", 3);
    model.component("comp1").physics("mf").feature("coil8").selection().set(23, 25);
    model.component("comp1").physics("mf").feature("coil8").label("Domain Coil 7");
    model.component("comp1").physics("mf").feature("coil8").set("ConductorModel", "Multi");
    model.component("comp1").physics("mf").feature("coil8").set("ICoil", "-I_lift");
    model.component("comp1").physics("mf").feature("coil8").set("N", "Lift_turns");
    model.component("comp1").physics("mf").feature("coil8").feature("ccc1").feature("ct1").selection().set(211);
    model.component("comp1").physics("mf").feature("coil8").feature("ccc1").feature("ct1").set("Reverse", true);
    model.component("comp1").physics("mf").create("coil9", "Coil", 3);
    model.component("comp1").physics("mf").feature("coil9").selection().set(21, 22);
    model.component("comp1").physics("mf").feature("coil9").label("Domain Coil 8");
    model.component("comp1").physics("mf").feature("coil9").set("ConductorModel", "Multi");
    model.component("comp1").physics("mf").feature("coil9").set("ICoil", "0 [A]");
    model.component("comp1").physics("mf").feature("coil9").set("N", "side_turns");
    model.component("comp1").physics("mf").feature("coil9").feature("ccc1").feature("ct1").selection().set(207);
    model.component("comp1").physics("mf").create("coil10", "Coil", 3);
    model.component("comp1").physics("mf").feature("coil10").selection().set(19, 20);
    model.component("comp1").physics("mf").feature("coil10").label("Domain Coil 9");
    model.component("comp1").physics("mf").feature("coil10").set("ConductorModel", "Multi");
    model.component("comp1").physics("mf").feature("coil10").set("ICoil", "0[A]");
    model.component("comp1").physics("mf").feature("coil10").set("N", "axial_turns");
    model.component("comp1").physics("mf").feature("coil10").feature("ccc1").feature("ct1").selection().set(80);
    model.component("comp1").physics("mf").feature("coil10").feature("ccc1").feature("ct1").set("Reverse", true);
    model.component("comp1").physics("mf").create("pcond1", "PassiveConductor", 3);
    model.component("comp1").physics("mf").feature("pcond1").selection().named("sel2");
    model.component("comp1").physics("mf").feature("pcond1").set("ConstitutiveRelationBH", "BHCurve");
    model.component("comp1").physics("mf").create("pcond2", "PassiveConductor", 3);
    model.component("comp1").physics("mf").feature("pcond2").selection().named("sel3");
    model.component("comp1").physics("mf").feature("pcond2").set("ConstitutiveRelationBH", "BHCurve");

    model.component("comp1").mesh("mesh1").run();

    model.study("std1").create("stat", "Stationary");
    model.study("std1").createAutoSequences("all");

    model.result().create("pg1", "PlotGroup3D");
    model.result("pg1").label("Magnetic Flux Density (mf)");
    model.result("pg1").set("frametype", "spatial");
    model.result("pg1").set("showlegendsmaxmin", true);
    model.result("pg1").feature().create("mslc1", "Multislice");
    model.result("pg1").feature("mslc1").set("solutionparams", "parent");
    model.result("pg1").feature("mslc1").set("multiplanexmethod", "coord");
    model.result("pg1").feature("mslc1").set("xcoord", "mf.CPx");
    model.result("pg1").feature("mslc1").set("multiplaneymethod", "coord");
    model.result("pg1").feature("mslc1").set("ycoord", "mf.CPy");
    model.result("pg1").feature("mslc1").set("multiplanezmethod", "coord");
    model.result("pg1").feature("mslc1").set("zcoord", "mf.CPz");
    model.result("pg1").feature("mslc1").set("colortable", "Prism");
    model.result("pg1").feature("mslc1").set("colortabletrans", "nonlinear");
    model.result("pg1").feature("mslc1").set("colorcalibration", -0.8);
    model.result("pg1").feature("mslc1").set("evaluationsettings", "parent");
    model.result("pg1").feature("mslc1").set("data", "parent");
    model.result("pg1").feature().create("strmsl1", "StreamlineMultislice");
    model.result("pg1").feature("strmsl1").set("solutionparams", "parent");
    model.result("pg1").feature("strmsl1").set("multiplanexmethod", "coord");
    model.result("pg1").feature("strmsl1").set("xcoord", "mf.CPx");
    model.result("pg1").feature("strmsl1").set("multiplaneymethod", "coord");
    model.result("pg1").feature("strmsl1").set("ycoord", "mf.CPy");
    model.result("pg1").feature("strmsl1").set("multiplanezmethod", "coord");
    model.result("pg1").feature("strmsl1").set("zcoord", "mf.CPz");

    return model;
  }

  public static Model run3(Model model) {
    model.result("pg1").feature("strmsl1").set("titletype", "none");
    model.result("pg1").feature("strmsl1").set("posmethod", "uniform");
    model.result("pg1").feature("strmsl1").set("udensity", 8);
    model.result("pg1").feature("strmsl1").set("color", "black");
    model.result("pg1").feature("strmsl1").set("evaluationsettings", "parent");
    model.result("pg1").feature("strmsl1").set("maxlen", 0.4);
    model.result("pg1").feature("strmsl1").set("maxtime", Double.POSITIVE_INFINITY);
    model.result("pg1").feature("strmsl1").set("inheritcolor", false);
    model.result("pg1").feature("strmsl1").set("maxtime", Double.POSITIVE_INFINITY);
    model.result("pg1").feature("strmsl1").set("data", "parent");
    model.result("pg1").feature("strmsl1").set("inheritplot", "mslc1");
    model.result("pg1").feature("strmsl1").feature().create("tran1", "Transparency");
    model.result("pg1").feature("strmsl1").feature("tran1").set("transparency", 0.9);
    model.result("pg1").feature("strmsl1").feature().create("filt1", "Filter");
    model.result("pg1").feature("strmsl1").feature("filt1").set("expr", "!isScalingSystemDomain");
    model.result("pg1").run();

    model.component("comp1").view("view1").hideObjects().clear();
    model.component("comp1").view("view1").hideEntities().clear();

    model.result("pg1").run();

    return model;
  }

  public static void main(String[] args) {
    Model model = run();
    model = run2(model);
    run3(model);
  }

}
