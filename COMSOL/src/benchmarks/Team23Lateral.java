import com.comsol.model.Model;
import com.comsol.model.util.ModelUtil;
import java.io.PrintWriter;

import java.nio.file.Path;
import java.util.Locale;

public class Team23Lateral {
  private static final double[] ALL_OFFSETS = {0,.02,.04,.06,.08,.10,.12,.14,.16,.18,.20,.22,.24,.26,
      .28,.30,.32,.34,.36,.38,.40,.42,.44,.46,.48,.50,.508,.520};
  private static final double[] CHECK_OFFSETS = {0,.10,.26,.40,.52};
  public static void main(String[] args) throws Exception {
    String name = "__CASE__";
    boolean small = name.startsWith("small");
    boolean nd = name.contains("_nd");
    double[] radii = small ? new double[]{.762,1.5875,.8} : new double[]{1.524,1.9812,1.4986};
    double length = small ? .8128 : 1.6;
    Model model = create(radii,length,nd ? 1.22 : 1.02,nd ? 820000 : 720000);
    double[] offsets = name.endsWith("_all") ? ALL_OFFSETS : CHECK_OFFSETS;
    { PrintWriter csv = new PrintWriter(System.out, true);
      csv.println("TEAM23_CSV,gap_mm,offset_mm,hmax_mm,tetrahedra,coil_force_x_N,coil_force_z_N");
      for (double offset : offsets) solve(model,csv,.254,offset,.26);
      solve(model,csv,.33,.52,.26);
      solve(model,csv,.254,.52,.17);
    }
    model.label(name+".mph");
    model.save(Path.of("__MODELS__",name+".mph").toString());
    ModelUtil.remove("Team23");
  }
  private static Model create(double[] radii,double length,double br,double hc) {
    Model m=ModelUtil.create("Team23");
    m.component().create("comp1",true);
    var c=m.component("comp1");
    c.geom().create("geom1",3);
    var g=c.geom("geom1");
    m.param().set("delta",".254[mm]");
    m.param().set("offset","0[mm]");
    m.param().set("Jw","-14[A]/("+ (radii[1]-radii[0]) +"[mm]*1.524[mm])","50 mA in 280 turns");
    m.param().set("Br0",br+"[T]");
    m.param().set("murRecoil","Br0/(4*pi*1e-7[N/A^2]*"+hc+"[A/m])");
    block(m,"air",new String[]{"-18[mm]","-18[mm]","-18[mm]"},new String[]{"36[mm]","36[mm]","36[mm]"});
    block(m,"near",new String[]{"-3[mm]","-3[mm]","-1[mm]"},new String[]{"6[mm]","6[mm]","6[mm]"});
    cylinder(m,"mag",radii[2],length,"offset","0");
    cylinder(m,"out",radii[1],1.524,"0",length+"[mm]+.127[mm]+delta");
    cylinder(m,"hole",radii[0],1.524,"0",length+"[mm]+.127[mm]+delta");
    g.create("coil","Difference");
    g.feature("coil").selection("input").set("out");
    g.feature("coil").selection("input2").set("hole");
    g.feature("coil").set("selresult","on");
    g.run();
    c.material().create("base","Common");
    c.material("base").propertyGroup("def").set("relpermeability",new String[]{"1"});
    c.material("base").propertyGroup("def").set("electricconductivity",new String[]{"0"});
    c.material("base").propertyGroup("def").set("relpermittivity",new String[]{"1"});
    c.physics().create("mf","InductionCurrents","geom1");
    var mf=c.physics("mf");
    mf.create("source","ExternalCurrentDensity",3);
    mf.feature("source").selection().named("geom1_coil_dom");
    mf.feature("source").set("Je",new String[]{"-Jw*y/sqrt(x^2+y^2)","Jw*x/sqrt(x^2+y^2)","0"});
    mf.create("maglaw","Magnet",3);
    var mag=mf.feature("maglaw");
    mag.selection().named("geom1_mag_dom");
    mag.set("ConstitutiveRelationBH","RemanentFluxDensity");
    mag.set("mur_crel_BH_RemanentFluxDensity_mat","userdef");
    mag.set("mur_crel_BH_RemanentFluxDensity",new String[]{"murRecoil","0","0","0","murRecoil","0","0","0","murRecoil"});
    mag.set("normBr_crel_BH_RemanentFluxDensity_mat","userdef");
    mag.set("normBr_crel_BH_RemanentFluxDensity","Br0");
    mag.set("DirectionMethod","UserDefined");
    mag.set("directionInput",new String[]{"0","0","1"});
    mf.create("gauge","GaugeFixingA",3);
    mf.feature("gauge").selection().all();
    mf.prop("ShapeProperty").set("order_magneticvectorpotential",1);
    c.sorder("quadratic");

    c.selection().create("localDomains","Union"); c.selection("localDomains").set("entitydim",3); c.selection("localDomains").set("input",new String[]{"geom1_mag_dom","geom1_coil_dom"}); var mesh=c.mesh().create("mesh1");
    mesh.automatic(false);
    mesh.feature("size").set("custom","on");
    mesh.feature("size").set("hmax",.005);
    mesh.feature("size").set("hgrad",1.5);
    mesh.feature("ftet1").create("local","Size");
    mesh.feature("ftet1").feature("local").selection().named("localDomains");
    mesh.feature("ftet1").feature("local").set("custom","on");
    mesh.feature("ftet1").feature("local").set("hmin",.000035);
    m.study().create("std1");
    m.study("std1").setGenPlots(false);
    m.study("std1").create("stat","Stationary");
    m.study("std1").createAutoSequences("sol");
    var stat=m.sol("sol1").feature("s1");
    stat.feature("dDef").set("linsolver","pardiso");
    stat.feature("fc1").set("linsolver","dDef");
    m.result().numerical().create("lorentz","IntVolume");
    m.result().numerical("lorentz").selection().named("geom1_coil_dom");
    m.result().numerical("lorentz").set("expr",new String[]{
        "Jw*x/sqrt(x^2+y^2)*mf.Bz",
        "-Jw*(x*mf.Bx+y*mf.By)/sqrt(x^2+y^2)"});
    return m;
  }
  private static void solve(Model m,PrintWriter csv,double gap,double offset,double h) {
    m.param().set("delta",gap+"[mm]");
    m.param().set("offset",offset+"[mm]");
    var c=m.component("comp1");
    var mesh=c.mesh("mesh1");
    mesh.feature("ftet1").feature("local").set("hmax",h/1000);
    c.geom("geom1").run();
    mesh.run();
    m.sol("sol1").runAll();
    double[][] f=m.result().numerical("lorentz").getReal();
    if (!Double.isFinite(f[0][0]) || !Double.isFinite(f[1][0])) throw new IllegalStateException("Invalid force.");
    csv.printf(Locale.ROOT,"TEAM23_CSV,%.3f,%.3f,%.3f,%d,%.12g,%.12g%n",gap,offset,h,mesh.getNumElem(),f[0][0],f[1][0]);
    csv.flush();
    System.out.printf(Locale.ROOT,"TEAM23 LATERAL %.3f %.3f %.6g %.6g%n",gap,offset,f[0][0],f[1][0]);
  }
  private static void block(Model m,String tag,String[] pos,String[] size) {
    var g=m.component("comp1").geom("geom1");
    g.create(tag,"Block");
    g.feature(tag).set("pos",pos);
    g.feature(tag).set("size",size);
    g.feature(tag).set("selresult","on");
  }
  private static void cylinder(Model m,String tag,double r,double length,String x,String z) {
    var g=m.component("comp1").geom("geom1");
    g.create(tag,"Cylinder");
    g.feature(tag).set("pos",new String[]{x,"0",z});
    g.feature(tag).set("r",r+"[mm]");
    g.feature(tag).set("h",length+"[mm]");
    g.feature(tag).set("selresult","on");
  }
}


