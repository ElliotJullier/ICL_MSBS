import com.comsol.model.*;
import com.comsol.model.util.ModelUtil;
import java.nio.file.Path;
import java.util.Arrays;

public class SquareCoilWindingBenchmark {
  public static void main(String[] args) throws Exception {
    Path output = Path.of("__MODELS__");
    for (String name : new String[]{"__CASE__"}) {
      boolean circular = name.equals("Circle_v5_h4p5_p2");
      boolean local = name.equals("Square_v5_r30_corner4p5_straight7_p2");
      if (!circular && !local && !name.equals("Square_v5_r30_h7_p2")) {
        throw new IllegalArgumentException("Unknown winding case " + name);
      }
      double hmax = circular ? 4.5 : 7.0;
      int passes = 2;
      System.out.println("Benchmark starting " + name);
      Model model = build(circular, local, hmax);
      long start = System.nanoTime();
      model.study("std1").createAutoSequences("sol");
      model.sol("sol1").feature("s1").feature("se1").set("segiter", passes);
      for (String step : model.sol("sol1").feature("s1").feature("se1").feature().tags()) {
        if (model.sol("sol1").feature("s1").feature("se1").feature(step).getType().equals("SegregatedStep")) {
          model.sol("sol1").feature("s1").feature("se1").feature(step).set("linsolver", "dDef");
        }
      }
      model.sol("sol1").run("s1", false);
      System.out.printf(java.util.Locale.ROOT, "GEOMETRY_SOLVE_SECONDS %.3f%n", (System.nanoTime() - start) / 1e9);
      if (model.sol("sol1").isEmpty()) {
        throw new IllegalStateException("Empty Coil Geometry Analysis solution for " + name);
      }
      model.label(name + ".mph");
      model.save(output.resolve(name + ".mph").toString());
      ModelUtil.remove("Square");
      System.out.println("Benchmark completed " + name);
    }
  }


  private static Model build(boolean circular, boolean local, double hmax) {
    double outerRadius = circular ? 0 : 30;
    Model model = ModelUtil.create("Square");
    model.component().create("comp1", true);
    model.component("comp1").geom().create("geom1", 3);
    model.component("comp1").geom("geom1").create("profile", "WorkPlane");
    GeomSequence profile = model.component("comp1").geom("geom1").feature("profile").geom();
    String outer = "outer";
    if (circular) {
      profile.create("outer", "Circle");
      profile.feature("outer").set("r", 0.100);
      profile.create("hole", "Circle");
      profile.feature("hole").set("r", 0.050);
    } else {
      profile.create("outer", "Rectangle");
      profile.feature("outer").set("base", "center");
      profile.feature("outer").set("size", new double[]{0.20, 0.20});
      profile.create("hole", "Rectangle");
      profile.feature("hole").set("base", "center");
      profile.feature("hole").set("size", new double[]{0.10, 0.10});
      profile.create("outerfillet", "Fillet");
      profile.feature("outerfillet").selection("point").set("outer(1)", new int[]{1, 2, 3, 4});
      profile.feature("outerfillet").set("radius", outerRadius / 1000.0);
      outer = "outerfillet";
    }

    profile.create("ring", "Difference");
    profile.feature("ring").selection("input").set(outer);
    profile.feature("ring").selection("input2").set("hole");

    model.component("comp1").geom("geom1").run("profile");
    model.component("comp1").geom("geom1").create("ext1", "Extrude");
    model.component("comp1").geom("geom1").feature("ext1").set("distance", 0.1);
    model.component("comp1").geom("geom1").create("section", "WorkPlane");
    model.component("comp1").geom("geom1").feature("section").set("quickplane", "zx");
    model.component("comp1").geom("geom1").create("split", "PartitionDomains");
    model.component("comp1").geom("geom1").feature("split").selection("domain").set("ext1", 1);
    model.component("comp1").geom("geom1").run();

    GeomSequence geom = model.component("comp1").geom("geom1");
    if (geom.getNDomains() != 2) {
      throw new IllegalStateException("Expected two half-ring domains, got " + geom.getNDomains());
    }
    int cut = findInputCut(geom);
    model.component("comp1").material().create("copper", "Common");
    model.component("comp1").material("copper").label("Copper");
    model.component("comp1").material("copper").propertyGroup("def").set("relpermeability", "1");
    model.component("comp1").material("copper").propertyGroup("def").set("relpermittivity", "1");
    model.component("comp1").material("copper").propertyGroup("def").set("electricconductivity", "5.998e7[S/m]");
    model.component("comp1").material("copper").selection().all();

    model.component("comp1").physics().create("mf", "InductionCurrents", "geom1");
    model.component("comp1").physics("mf").create("coil1", "Coil", 3);
    model.component("comp1").physics("mf").feature("coil1").selection().set(1, 2);
    model.component("comp1").physics("mf").feature("coil1").set("ConductorModel", "Multi");
    model.component("comp1").physics("mf").feature("coil1").set("ICoil", "80.8[A]");
    model.component("comp1").physics("mf").feature("coil1").set("N", 200);
    model.component("comp1").physics("mf").feature("coil1").feature("ccc1").feature("ct1")
        .selection().set(cut);
    model.component("comp1").physics("mf").feature("coil1").feature("ccc1").feature("ct1")
        .set("SlantedCut", false);

    model.component("comp1").mesh().create("mesh1");
    model.component("comp1").mesh("mesh1").automatic(false);
    model.component("comp1").mesh("mesh1").feature("size").set("custom", "on");
    model.component("comp1").mesh("mesh1").feature("size").set("hmax", hmax / 1000.0);
    model.component("comp1").mesh("mesh1").feature("size").set("hmin", hmax / 4000.0);
    if (local) {
      model.component("comp1").mesh("mesh1").feature("ftet1").create("cornerSize", "SizeExpression");
      model.component("comp1").mesh("mesh1").feature("ftet1").feature("cornerSize")
          .set("sizeexpr", "0.007[m]-0.0025[m]*flc2hs(min(abs(x),abs(y))-0.040[m],0.005[m])");
      model.component("comp1").mesh("mesh1").feature("ftet1").feature("cornerSize").set("cellsize", 0.003);
    }
    model.component("comp1").mesh("mesh1").run();
    System.out.println("MIN_QUALITY " + model.component("comp1").mesh("mesh1").getMinQuality());
    double volume = model.component("comp1").mesh("mesh1").getVolume();
    double expectedVolume = circular ? Math.PI * (0.10 * 0.10 - 0.05 * 0.05) * 0.1
        : (0.03 - (4 - Math.PI) * Math.pow(outerRadius / 1000.0, 2)) * 0.1;
    if (Math.abs(volume / expectedVolume - 1) > 0.01) {
      throw new IllegalStateException("Coil volume " + volume + " differs from expected " + expectedVolume);
    }
    System.out.println("BENCHMARK_GEOMETRY input=" + cut + ", volume_m3=" + volume
        + ", elements=" + model.component("comp1").mesh("mesh1").getNumElem()
        + ", hmax_mm=" + hmax);
    model.study().create("std1");
    model.study("std1").create("ccc", "CoilCurrentCalculation");
    return model;
  }

  private static int findInputCut(GeomSequence geom) {
    double[][] points = geom.getVertexCoord();
    int cut = 0;
    for (int face = 1; face <= geom.getNBoundaries(); face++) {
      if (geom.getAdj(2, 3, face).length != 2) { continue; }
      int[] vertices = geom.getAdj(2, 0, face);
      if (vertices.length > 0 && Arrays.stream(vertices).allMatch(
          vertex -> points[0][vertex - 1] > 0 && Math.abs(points[1][vertex - 1]) < 1e-9)) {
        if (cut != 0) { throw new IllegalStateException("Ambiguous geometry-analysis input cut."); }
        cut = face;
      }
    }
    if (cut == 0) { throw new IllegalStateException("Missing geometry-analysis input cut."); }
    return cut;
  }
}



