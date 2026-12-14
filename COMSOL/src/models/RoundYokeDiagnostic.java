import com.comsol.model.Model;
import com.comsol.model.util.ModelUtil;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.IntStream;

/**
 * Frozen Solver Unit-Test Benchmark (RoundYokeDiagnostic, v1.0.0).
 *
 * Purpose:
 *   Provides a fast 2-pole shared-bridge testbench for A/B testing:
 *     (A) Gauged First-Order A + Direct PARDISO (case prefix "pardiso_")
 *     (B) Ungauged First-Order A + Iterative FGMRES + Auxiliary-Space AMG (case prefix "fgmres_")
 *   with smooth shape-preserving cubic B-H interpolation (__BH_INTERP__ = "piecewisecubic" by default).
 *
 * Note:
 *   This is strictly a numerical solver unit test, NOT a geometric model of the 10-coil NAL 60cm MSBS.
 */
public class RoundYokeDiagnostic {
  private static final String[][] MUMETAL_BH_TABLE = {
      {"0", "0"}, {"0.1", "0.0187528"}, {"0.1584893", "0.0355818"}, {"0.2511886", "0.0774869"},
      {"0.3414549", "0.1723109"}, {"0.4641589", "0.3085405"}, {"0.6309573", "0.403231"},
      {"0.8576959", "0.4618042"}, {"1.1659144", "0.5025845"}, {"1.5848932", "0.5339342"},
      {"2.5118864", "0.571067"}, {"3.9810717", "0.6018535"}, {"6.3095734", "0.6304546"},
      {"10", "0.6596274"}, {"15.8489319", "0.6885191"}, {"25.1188643", "0.7147109"},
      {"39.8107171", "0.734095"}, {"63.0957344", "0.745191"}, {"92.4117967", "0.7497324"},
      {"138.7388219", "0.7519984"}, {"208.2900819", "0.7526045"}, {"358.0656896", "0.7528451"},
      {"615.5407735", "0.753169"}, {"1058.1233207", "0.7537252"}, {"1819.0431036", "0.7546814"},
      {"3127.0580035", "0.7563251"}, {"5375.6786151", "0.7591508"}, {"9654.4739737", "0.7645277"}
  };

  private static final String[][] SOFT_IRON_BH_TABLE = {
      {"0", "0"}, {"663.146", "1.0"}, {"1067.5", "1.1"}, {"1705.23", "1.2"},
      {"2463.11", "1.3"}, {"3841.67", "1.4"}, {"5425.74", "1.5"}, {"7957.75", "1.6"},
      {"12298.3", "1.7"}, {"20462.8", "1.8"}, {"32169.6", "1.9"}, {"61213.4", "2.0"},
      {"111408", "2.1"}, {"188487.757", "2.2"}, {"267930.364", "2.3"}, {"347507.836", "2.4"}
  };

  public static void main(String[] args) throws Exception {
    String caseId = "__CASE__";
    boolean useFgmres = caseId.startsWith("fgmres_");
    boolean useIron = caseId.contains("_iron");
    double solidHmaxMm = caseId.contains("_h7") ? 7.0 : 9.0;

    Model model = ModelUtil.create("RoundYokeDiag");
    model.component().create("comp1", true);
    var geom = model.component("comp1").geom().create("geom1", 3);

    for (int i = 1; i <= 2; i++) {
      double x = (i == 1) ? -0.15 : 0.15;
      cylinder(model, "outer" + i, 0.100, 0.100, x, 0.0);
      cylinder(model, "inner" + i, 0.050, 0.100, x, 0.0);
      geom.create("winding" + i, "Difference");
      geom.feature("winding" + i).selection("input").set("outer" + i);
      geom.feature("winding" + i).selection("input2").set("inner" + i);
      geom.feature("winding" + i).set("selresult", "on");
      cylinder(model, "pole" + i, 0.045, 0.105, x, -0.005);
      geom.feature("pole" + i).set("selresult", "on");
    }
    geom.create("bridge", "Block");
    geom.feature("bridge").set("size", new double[]{0.430, 0.120, 0.060});
    geom.feature("bridge").set("pos", new double[]{-0.215, -0.060, -0.065});
    geom.feature("bridge").set("selresult", "on");

    geom.create("cut", "WorkPlane");
    geom.feature("cut").set("quickplane", "zx");
    geom.create("split", "PartitionDomains");
    geom.feature("split").selection("domain").set("winding1", 1);
    geom.feature("split").selection("domain").add("winding2", 1);
    geom.create("air", "Sphere");
    geom.feature("air").set("r", 0.800);
    geom.run();

    int[] winding1 = model.component("comp1").selection("geom1_winding1_dom").entities(3);
    int[] winding2 = model.component("comp1").selection("geom1_winding2_dom").entities(3);
    int[] coreDomains = Arrays.stream(new String[]{"geom1_pole1_dom", "geom1_pole2_dom", "geom1_bridge_dom"})
        .flatMapToInt(t -> Arrays.stream(model.component("comp1").selection(t).entities(3))).distinct().toArray();
    int[] solids = IntStream.concat(IntStream.concat(Arrays.stream(winding1), Arrays.stream(winding2)),
        Arrays.stream(coreDomains)).distinct().sorted().toArray();

    material(model, "airMat", "Air", 0.0, null);
    material(model, "copperMat", "Copper", 5.998e7,
        IntStream.concat(Arrays.stream(winding1), Arrays.stream(winding2)).toArray());
    material(model, "coreMat", useIron ? "Soft Iron" : "MuMETAL Smooth", useIron ? 1.12e7 : 1.667e6, coreDomains);
    addBhCurve(model, useIron ? SOFT_IRON_BH_TABLE : MUMETAL_BH_TABLE, "__BH_INTERP__");

    var mf = model.component("comp1").physics().create("mf", "InductionCurrents", "geom1");
    mf.prop("ShapeProperty").set("order_magneticvectorpotential", 1);
    model.component("comp1").sorder("quadratic");

    addNumericCoil(model, "coil1", winding1, -0.15, "80.8[A]", 200);
    addNumericCoil(model, "coil2", winding2, 0.15, "0[A]", 200);

    mf.create("coreLaw", "PassiveConductor", 3);
    mf.feature("coreLaw").selection().set(coreDomains);
    mf.feature("coreLaw").set("ConstitutiveRelationBH", "BHCurve");
    mf.feature("coreLaw").set("normH_mat", "from_mat");

    if (!useFgmres) {
      mf.create("gauge", "GaugeFixingA", 3);
      mf.feature("gauge").selection().all();
    }

    var mesh = model.component("comp1").mesh().create("mesh1");
    mesh.automatic(false);
    mesh.feature("size").set("custom", "on");
    mesh.feature("size").set("hmax", 0.120);
    mesh.feature("size").set("hmin", 0.0015);
    mesh.feature("ftet1").create("local", "Size");
    mesh.feature("ftet1").feature("local").selection().geom(3).set(solids);
    mesh.feature("ftet1").feature("local").set("custom", "on");
    mesh.feature("ftet1").feature("local").set("hmin", 0.0015);
    mesh.feature("ftet1").feature("local").set("hmax", solidHmaxMm / 1000.0);
    mesh.run();

    model.study().create("std1");
    model.study("std1").setGenPlots(false);
    model.study("std1").create("ccc", "CoilCurrentCalculation");
    model.study("std1").create("stat", "Stationary");
    model.study("std1").createAutoSequences("sol");

    model.sol("sol1").feature("s1").feature("se1").set("segiter", 2);
    for (String step : model.sol("sol1").feature("s1").feature("se1").feature().tags()) {
      if ("SegregatedStep".equals(model.sol("sol1").feature("s1").feature("se1").feature(step).getType())) {
        model.sol("sol1").feature("s1").feature("se1").feature(step).set("linsolver", "dDef");
      }
    }

    var s2 = model.sol("sol1").feature("s2");
    s2.feature("fc1").set("maxiter", 100);
    s2.feature("fc1").set("termonres", "both");
    if (!useFgmres) {
      s2.feature("dDef").set("linsolver", "pardiso");
      s2.feature("dDef").set("ooc", "auto");
      s2.feature("fc1").set("linsolver", "dDef");
    } else {
      if (!Arrays.asList(s2.feature().tags()).contains("i1")) {
        s2.create("i1", "Iterative");
      }
      var i1 = s2.feature("i1");
      i1.set("linsolver", "fgmres");
      i1.set("itrestart", 50);
      i1.set("maxlinit", 2000);
      i1.set("rhob", 40.0);
      s2.feature("fc1").set("linsolver", "i1");
    }

    System.out.printf(Locale.ROOT, "PREPARED %s solver=%s material=%s interp=%s hmax_mm=%.1f elements=%d%n",
        caseId, useFgmres ? "FGMRES_AMS" : "PARDISO_GAUGED", useIron ? "SoftIron" : "MuMETAL",
        "__BH_INTERP__", solidHmaxMm, mesh.getNumElem());
    model.label(caseId + "_input.mph");
    model.save(Path.of("__MODELS__", caseId + "_input.mph").toString());
    ModelUtil.remove("RoundYokeDiag");
  }

  private static void cylinder(Model m, String tag, double r, double h, double x, double z) {
    var g = m.component("comp1").geom("geom1");
    g.create(tag, "Cylinder");
    g.feature(tag).set("r", r);
    g.feature(tag).set("h", h);
    g.feature(tag).set("pos", new double[]{x, 0.0, z});
  }

  private static void material(Model m, String tag, String label, double sigma, int[] domains) {
    var mat = m.component("comp1").material().create(tag, "Common");
    mat.label(label);
    if (domains == null) mat.selection().all();
    else mat.selection().set(domains);
    mat.propertyGroup("def").set("relpermeability", "1");
    mat.propertyGroup("def").set("relpermittivity", "1");
    mat.propertyGroup("def").set("electricconductivity", sigma + "[S/m]");
  }

  private static void addBhCurve(Model m, String[][] table, String interp) {
    var bh = m.component("comp1").material("coreMat").propertyGroup().create("BHCurve", "BHCurve", "B-H Curve");
    bh.func().create("BH", "Interpolation");
    bh.func("BH").set("table", table);
    bh.func("BH").set("interp", interp);
    bh.func("BH").set("extrap", "linear");
    bh.func("BH").set("fununit", new String[]{"T"});
    bh.func("BH").set("argunit", new String[]{"A/m"});
    bh.func("BH").set("defineinv", true);
    bh.func("BH").set("defineprimfun", true);
    bh.set("normB", "BH(normHin)");
    bh.set("normH", "BH_inv(normBin)");
    bh.set("Wpm", "BH_prim(normHin)");
    bh.addInput("magneticfield");
    bh.addInput("magneticfluxdensity");
  }

  private static void addNumericCoil(Model m, String tag, int[] domains, double xCenter, String current, int turns) {
    var geom = m.component("comp1").geom("geom1");
    double[][] pts = geom.getVertexCoord();
    int cut = 0;
    for (int f = 1; f <= geom.getNBoundaries(); f++) {
      int[] adj = geom.getAdj(2, 3, f);
      if (adj.length != 2 || Arrays.stream(adj).anyMatch(d -> d != domains[0] && d != domains[1])) continue;
      int[] verts = geom.getAdj(2, 0, f);
      if (verts.length > 0 && Arrays.stream(verts).allMatch(v -> pts[0][v - 1] > xCenter && Math.abs(pts[1][v - 1]) < 1e-9)) {
        cut = f;
        break;
      }
    }
    if (cut == 0) throw new IllegalStateException("Missing coil input cut for " + tag);
    var coil = m.component("comp1").physics("mf").create(tag, "Coil", 3);
    coil.selection().set(domains);
    coil.set("ConductorModel", "Multi");
    coil.set("CoilType", "Numeric");
    coil.set("ICoil", current);
    coil.set("N", turns);
    coil.feature("ccc1").feature("ct1").selection().set(cut);
    coil.feature("ccc1").feature("ct1").set("SlantedCut", false);
  }
}
