
import com.comsol.model.Model;
import com.comsol.model.util.ModelUtil;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.IntStream;

public class Team20Benchmark {
  private static final double[] B = {0,.01,.025,.05,.10,.15,.20,.30,.40,.50,.60,.70,.80,
      .90,1,1.10,1.20,1.30,1.35,1.40,1.45,1.50,1.55,1.60,1.65,1.70,1.75,1.80,
      1.85,1.90,1.95,2,2.05,2.10,2.15,2.20,2.25,2.30};
  private static final double[] H = {0,27,58,100,153,185,205,233,255,285,320,355,405,470,
      555,673,836,1065,1220,1420,1720,2130,2670,3480,4500,5950,7650,10100,13000,15900,
      21100,26300,32900,42700,61700,84300,110000,135000};

  public static void main(String[] args) throws Exception {
    Model m = ModelUtil.create("Team");
    m.component().create("comp1", true);
    m.component("comp1").geom().create("geom1", 3);
    block(m,"base",new double[]{0,0,0},new double[]{63.5,12.5,25});
    block(m,"arm",new double[]{38.5,0,25},new double[]{25,12.5,100});
    block(m,"lip",new double[]{13.5,0,125},new double[]{50,12.5,25});
    solid(m,"yoke","Union","base","arm","lip");
    block(m,"pole",new double[]{0,0,26.5},new double[]{12.5,5,98.5});
    m.component("comp1").geom("geom1").feature("pole").set("selresult","on");
    roundedSquare(m,"outer",37.5,23);
    roundedSquare(m,"inner",19.5,5);
    var geom = m.component("comp1").geom("geom1");
    geom.create("ring","Difference");
    geom.feature("ring").selection("input").set("outer");
    geom.feature("ring").selection("input2").set("inner");
    block(m,"quarter",new double[]{0,0,26.7},new double[]{40,40,96.6});
    solid(m,"coil","Intersection","ring","quarter");
    block(m,"forceBox",new double[]{0,0,26},new double[]{13,5.5,99.5});
    block(m,"air",new double[]{0,0,-100},new double[]{200,200,350});
    geom.run();
    int[] coil = m.component("comp1").selection("geom1_coil_dom").entities(3);
    int[] pole = m.component("comp1").selection("geom1_pole_dom").entities(3);
    int[] yoke = m.component("comp1").selection("geom1_yoke_dom").entities(3);
    if (coil.length!=1 || pole.length!=1 || yoke.length!=1 || geom.getNDomains()!=5) {
      throw new IllegalStateException("Unexpected geometry. domains="+geom.getNDomains()
        +" coil="+Arrays.toString(coil)+" pole="+Arrays.toString(pole)+" yoke="+Arrays.toString(yoke));
    }
    int[] steel = IntStream.concat(Arrays.stream(pole),Arrays.stream(yoke)).toArray();
    material(m,"airMat","Air",0,null);
    material(m,"copper","Winding",5.7e7,coil);
    material(m,"steel","TEAM 20 steel",6.99e6,steel);
    addCurve(m);
    m.param().set("NI","1000[A]","Winding ampere-turns, represented as integral of current density");
    m.component("comp1").variable().create("coilvars");
    m.component("comp1").variable("coilvars").selection().geom("geom1",3).set(coil);
    m.component("comp1").variable("coilvars").set("coilx","max(x-14.5[mm],0[mm])");
    m.component("comp1").variable("coilvars").set("coily","max(y-14.5[mm],0[mm])");
    m.component("comp1").variable("coilvars").set("coilrad","max(sqrt(coilx^2+coily^2),1[um])");
    m.component("comp1").variable("coilvars").set("Jcoil","NI/(18[mm]*96.6[mm])");
    m.component("comp1").physics().create("mf","InductionCurrents","geom1");
    var mf = m.component("comp1").physics("mf");
    mf.create("source","ExternalCurrentDensity",3);
    mf.feature("source").selection().set(coil);
    mf.feature("source").set("Je",new String[]{"-Jcoil*coily/coilrad","Jcoil*coilx/coilrad","0"});
    mf.create("steelLaw","PassiveConductor",3);
    mf.feature("steelLaw").selection().set(steel);
    mf.feature("steelLaw").set("ConstitutiveRelationBH","BHCurve");
    mf.feature("steelLaw").set("normH_mat","from_mat");
    mf.create("gauge","GaugeFixingA",3);
    mf.feature("gauge").selection().all();
    mf.prop("ShapeProperty").set("order_magneticvectorpotential",1);
    m.component("comp1").sorder("quadratic");
    stressFace(m,"bot",new double[]{0,0,26},new double[]{13,5.5,26});
    stressFace(m,"top",new double[]{0,0,125.5},new double[]{13,5.5,125.5});
    stressFace(m,"right",new double[]{13,0,26},new double[]{13,5.5,125.5});
    stressFace(m,"front",new double[]{0,5.5,26},new double[]{13,5.5,125.5});
    m.study().create("std1");
    m.study("std1").setGenPlots(false);
    m.study("std1").create("stat","Stationary");
    m.study("std1").createAutoSequences("sol");
    var stat = m.sol("sol1").feature("s1");
    stat.feature("fc1").set("maxiter",100);
    stat.feature("fc1").set("termonres","both");
    stat.feature("dDef").set("linsolver","pardiso");
    stat.feature("dDef").set("ooc","auto");
    stat.feature("fc1").set("linsolver","dDef");
    stat.create("ramp","Parametric");
    stat.feature("ramp").set("pname",new String[]{"NI"});
    stat.feature("ramp").set("plistarr",new double[][]{{1000,3000,4500,5000}});
    stat.feature("ramp").set("pcontinuationmode","manual");
    stat.feature("ramp").set("pcontinuation","NI");
    stat.feature("ramp").set("ponerror","stop");
    var mesh = m.component("comp1").mesh().create("mesh1");
    mesh.automatic(false);
    mesh.feature("size").set("custom","on");
    mesh.feature("size").set("hmax",.038);
    mesh.feature("size").set("hmin",.00023);
    mesh.feature("ftet1").create("local","Size");
    mesh.feature("ftet1").feature("local").selection().geom(3)
        .set(IntStream.concat(Arrays.stream(steel),Arrays.stream(coil)).toArray());
    mesh.feature("ftet1").feature("local").set("custom","on");
    mesh.feature("ftet1").feature("local").set("hmax",.0033);
    mesh.feature("ftet1").feature("local").set("hmin",.00023);
    mesh.run();
    System.out.println("TEAM20_MESH " + mesh.getNumElem() + " quality=" + mesh.getMinQuality("tet"));
    m.label("team20_input.mph");
    m.save(Path.of("__MODELS__","team20_input.mph").toString());
    ModelUtil.remove("Team");
  }

  private static void roundedSquare(Model m,String tag,double half,double r) {
    var geom=m.component("comp1").geom("geom1");
    double c=half-r;
    block(m,tag+"x",new double[]{-half,-c,26.7},new double[]{2*half,2*c,96.6});
    block(m,tag+"y",new double[]{-c,-half,26.7},new double[]{2*c,2*half,96.6});
    String[] parts={tag+"x",tag+"y",tag+"c0",tag+"c1",tag+"c2",tag+"c3"};
    for(int i=0;i<4;i++) {
      geom.create(tag+"c"+i,"Cylinder");
      geom.feature(tag+"c"+i).set("r",r*.001);
      geom.feature(tag+"c"+i).set("h",.0966);
      geom.feature(tag+"c"+i).set("pos",mm(new double[]{i<2 ? -c:c,i%2==0 ? -c:c,26.7}));
    }
    solid(m,tag,"Union",parts);
  }

  private static void block(Model m,String tag,double[] pos,double[] size) {
    var geom=m.component("comp1").geom("geom1");
    geom.create(tag,"Block");
    geom.feature(tag).set("pos",mm(pos));
    geom.feature(tag).set("size",mm(size));
  }

  private static void solid(Model m,String tag,String type,String... inputs) {
    var geom=m.component("comp1").geom("geom1");
    geom.create(tag,type);
    geom.feature(tag).selection("input").set(inputs);
    geom.feature(tag).set("intbnd","off");
    geom.feature(tag).set("selresult","on");
  }

  private static double[] mm(double[] values) {
    return Arrays.stream(values).map(v -> .001*v).toArray();
  }

  private static void stressFace(Model m,String tag,double[] low,double[] high) {
    var selection=m.component("comp1").selection().create(tag,"Box");
    selection.set("entitydim",2);
    selection.set("condition","inside");
    for(int i=0;i<3;i++) {
      String axis=new String[]{"x","y","z"}[i];
      selection.set(axis+"min",(low[i]-.0001)*.001);
      selection.set(axis+"max",(high[i]+.0001)*.001);
    }
    System.out.printf("STRESS_FACE %s %s%n",tag,Arrays.toString(selection.entities(2)));
    if(selection.entities(2).length==0) {
      throw new IllegalStateException("Missing stress boundary: "+tag);
    }
  }

  private static void material(Model m,String tag,String label,double sigma,int[] domains) {
    var mat = m.component("comp1").material().create(tag,"Common");
    mat.label(label);
    mat.propertyGroup("def").set("electricconductivity",Double.toString(sigma));
    mat.propertyGroup("def").set("relpermittivity","1");
    mat.propertyGroup("def").set("relpermeability","1");
    if(domains!=null) {
      mat.selection().set(domains);
    }
  }

  private static void addCurve(Model m) {
    var group=m.component("comp1").material("steel").propertyGroup().create("BHCurve","BHCurve","B-H Curve");
    var curve=group.func().create("BH","Interpolation");
    String[][] rows=new String[B.length+2][2];
    for(int i=0;i<B.length;i++) {
      rows[i]=new String[]{Double.toString(H[i]),Double.toString(B[i])};
    }
    for(int i=0;i<2;i++) {
      double h=150000+200000*i;
      rows[B.length+i]=new String[]{Double.toString(h),Double.toString(2.16+4e-7*Math.PI*h)};
    }
    curve.set("table",rows);
    curve.set("interp","__BH_INTERP__");
    curve.set("extrap","linear");
    curve.set("fununit",new String[]{"T"});
    curve.set("argunit",new String[]{"A/m"});
    curve.set("defineinv",true);
    curve.set("defineprimfun",true);
    group.set("normB","BH(normHin)");
    group.set("normH","BH_inv(normBin)");
    group.set("Wpm","BH_prim(normHin)");
    group.addInput("magneticfield");
    group.addInput("magneticfluxdensity");
  }
}


