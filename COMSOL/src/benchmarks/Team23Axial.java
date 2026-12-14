import com.comsol.model.Model;
import com.comsol.model.util.ModelUtil;
import java.nio.file.Path;
import java.io.PrintWriter;

import java.util.Locale;

public class Team23Axial {
  private static final double[] GAPS = {0,.014,.034,.054,.074,.094,.114,.134,.154,.174,.194,.214,
      .234,.254,.274,.294,.314,.334,.354,.374,.394,.414,.434,.454,.474,.494,.508,.514};
  private static final double[] CURRENTS = {0,10,20,30,40,50,60,70,80,90,100};

  public static void main(String[] args) throws Exception {
    String kind = "__CASE__";
    boolean small = kind.startsWith("small");
    boolean nd = kind.contains("_nd");
    boolean sampleOnly = kind.endsWith("_probe");
    double[] radii = small ? new double[]{.762,1.5875,.8} : new double[]{1.524,1.9812,1.4986};
    double length = small ? .8128 : 1.6;
    double br = nd ? 1.22 : 1.02;
    double hc = nd ? 820000 : 720000;
    Model m = create(radii, length, br, hc);
    { PrintWriter csv = new PrintWriter(System.out, true);
      csv.println("TEAM23_CSV,series,gap_mm,current_mA,hmax_mm,outer_mm,triangles,coil_force_N,magnet_force_N");
      solve(m,csv,"verification",.234,50,.12,18);
      solve(m,csv,"zero_check",.234,0,.12,18);
      solve(m,csv,"verification",.234,50,.06,18);
      solve(m,csv,"zero_check",.234,0,.06,18);
      solve(m,csv,"verification",.234,50,.06,30);
      solve(m,csv,"zero_check",.234,0,.06,30);
      if (!sampleOnly) {
        for (double gap : GAPS) solve(m,csv,"gap",gap,50,.08,18);
        for (double current : CURRENTS) solve(m,csv,"current",.254,current,.08,18);
        solve(m,csv,"saved_model",.254,50,.08,18);
      }
    }
    m.label(kind+".mph");
    m.save(Path.of("__MODELS__",kind+".mph").toString());
    ModelUtil.remove("Team23");
  }

  private static Model create(double[] r, double length, double br, double hc) {
    Model m = ModelUtil.create("Team23");
    m.component().create("comp1", true);
    var comp = m.component("comp1");
    comp.geom().create("geom1",2);
    var g = comp.geom("geom1");
    g.axisymmetric(true);
    m.param().set("delta","0.234[mm]","Displacement from the spool end");
    m.param().set("Icoil","50[mA]","Current per turn");
    m.param().set("outer","18[mm]","Far boundary half-width");
    m.param().set("rInner",r[0]+"[mm]");
    m.param().set("rOuter",r[1]+"[mm]");
    m.param().set("lCoil","1.524[mm]");
    m.param().set("Jw","-280*Icoil/((rOuter-rInner)*lCoil)","Signed azimuthal drive for repulsion");
    m.param().set("Br0",br+"[T]");
    m.param().set("murRecoil","Br0/(4*pi*1e-7[N/A^2]*"+hc+"[A/m])");
    rect(m,"air","0","-outer","outer","2*outer");
    rect(m,"near","0","-3[mm]","5[mm]","9[mm]");
    rect(m,"mag","0","0",r[2]+"[mm]",length+"[mm]");
    rect(m,"stressBox","0","-0.06[mm]",(r[2]+.06)+"[mm]",(length+.12)+"[mm]");
    rect(m,"coil","rInner",length+"[mm]+0.127[mm]+delta","rOuter-rInner","lCoil");
    g.run();
    comp.material().create("base","Common");
    comp.material("base").label("Permeability of air, winding and brass");
    comp.material("base").propertyGroup("def").set("relpermeability",new String[]{"1"});
    comp.material("base").propertyGroup("def").set("electricconductivity",new String[]{"0"});
    comp.material("base").propertyGroup("def").set("relpermittivity",new String[]{"1"});
    comp.physics().create("mf","InductionCurrents","geom1");
    var mf = comp.physics("mf");
    mf.create("source","ExternalCurrentDensity",2);
    mf.feature("source").selection().named("geom1_coil_dom");
    mf.feature("source").set("Je",new String[]{"0","Jw","0"});
    mf.create("maglaw","Magnet",2);
    var mag = mf.feature("maglaw");
    mag.selection().named("geom1_mag_dom");
    mag.set("ConstitutiveRelationBH","RemanentFluxDensity");
    
    mag.set("mur_crel_BH_RemanentFluxDensity_mat","userdef");
    mag.set("mur_crel_BH_RemanentFluxDensity",new String[]{"murRecoil","0","0","0","murRecoil","0","0","0","murRecoil"});
    mag.set("normBr_crel_BH_RemanentFluxDensity_mat","userdef");
    mag.set("normBr_crel_BH_RemanentFluxDensity","Br0"); mag.set("DirectionMethod","UserDefined"); mag.set("directionInput",new String[]{"0","0","1"});
    mf.prop("ShapeProperty").set("order_magneticvectorpotential",2);

    var mesh = comp.mesh().create("mesh1");
    mesh.automatic(false);
    mesh.feature("size").set("custom","on");
    mesh.feature("size").set("hmax","outer/5");
    mesh.feature("size").set("hgrad",1.35);
    mesh.feature("ftri1").create("local","Size");
    mesh.feature("ftri1").feature("local").selection().named("geom1_near_dom");
    mesh.feature("ftri1").feature("local").set("custom","on");
    mesh.feature("ftri1").feature("local").set("hmin",.000008);

    m.study().create("std1");
    m.study("std1").setGenPlots(false);
    m.study("std1").create("stat","Stationary");
    m.study("std1").createAutoSequences("sol");
    var stat = m.sol("sol1").feature("s1");
    stat.feature("dDef").set("linsolver","pardiso");
    stat.feature("fc1").set("linsolver","dDef");
    m.result().numerical().create("lorentz","IntSurface");
    m.result().numerical("lorentz").selection().named("geom1_coil_dom");
    m.result().numerical("lorentz").set("expr",new String[]{"-2*pi*r*Jw*mf.Br"});

    stressSegment(m,"bottom",new String[]{"-1[um]", "-0.061[mm]"},
      new String[]{(r[2]+.061)+"[mm]", "-0.059[mm]"},"-(mf.Bz^2-0.5*mf.normB^2)");
    stressSegment(m,"top",new String[]{"-1[um]", (length+.059)+"[mm]"},
      new String[]{(r[2]+.061)+"[mm]", (length+.061)+"[mm]"},"mf.Bz^2-0.5*mf.normB^2");
    stressSegment(m,"side",new String[]{(r[2]+.059)+"[mm]", "-0.061[mm]"},
      new String[]{(r[2]+.061)+"[mm]", (length+.061)+"[mm]"},"mf.Br*mf.Bz");
    return m;
  }

  private static void solve(Model m, PrintWriter csv, String series, double gap, double current,
                            double element, double outer) {
    m.param().set("delta",gap+"[mm]");
    m.param().set("Icoil",current+"[mA]");
    m.param().set("outer",outer+"[mm]");
    var comp = m.component("comp1");
    var mesh = comp.mesh("mesh1");
    mesh.feature("ftri1").feature("local").set("hmax",element/1000);
    comp.geom("geom1").run();
    mesh.run();
    m.sol("sol1").runAll();
    double coil = m.result().numerical("lorentz").getReal()[0][0];
    double mag = 0; for (String tag : new String[]{"bottom","top","side"}) mag += m.result().numerical(tag).getReal()[0][0];
    if (!Double.isFinite(coil) || !Double.isFinite(mag)) throw new IllegalStateException("Invalid force");
    csv.printf(Locale.ROOT,"TEAM23_CSV,%s,%.3f,%.1f,%.3f,%.1f,%d,%.12g,%.12g%n",
        series,gap,current,element,outer,mesh.getNumElem(),coil,mag);
    csv.flush();
    if (Math.abs(current-50)<1e-6)
      System.out.printf(Locale.ROOT,"TEAM23 %s %.3f %.5g %.5g%n",series,gap,coil,mag);
  }


  private static void stressSegment(Model m,String tag,String[] min,String[] max,String term) {
    var comp=m.component("comp1");
    comp.selection().create(tag,"Box");
    var box=comp.selection(tag);
    box.set("entitydim",1);
    box.set("condition","inside");
    box.set("xmin",min[0]);
    box.set("xmax",max[0]);
    box.set("ymin",min[1]);
    box.set("ymax",max[1]);
    m.result().numerical().create(tag,"IntLine");
    m.result().numerical(tag).selection().named(tag);
    m.result().numerical(tag).set("expr",new String[]{"2*pi*r*("+term+")/(4*pi*1e-7[N/A^2])"});
  }
  private static void rect(Model m, String id, String r, String z, String width, String height) {
    var g = m.component("comp1").geom("geom1");
    g.create(id,"Rectangle");
    g.feature(id).set("pos",new String[]{r,z});
    g.feature(id).set("size",new String[]{width,height});
    g.feature(id).set("selresult","on");
  }
}








