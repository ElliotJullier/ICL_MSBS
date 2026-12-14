import com.comsol.model.*;
import com.comsol.model.util.ModelUtil;
import java.nio.file.Path;
import java.util.Locale;

public class Team20Auditor {
  private static final String[] B={"mf.Bx","mf.By","mf.Bz"};
  public static void main(String[] args) throws Exception {
    for(String tag:new String[]{"team20","team20_fine"}) {
      Model m=ModelUtil.loadCopy("Team",Path.of("__MODELS__",tag+"_result.mph").toString());
      String ds="audit";
      m.result().dataset().create(ds,"Solution");
      m.result().dataset(ds).set("solution","sol1");
      double[] drives=tag.endsWith("fine") ? new double[]{5000} : m.sol("sol1").getPVals();
      var probe=m.result().numerical().create("ip","Interp");
      probe.set("data",ds);
      probe.set("expr",B);
      probe.set("ext",0);
      double[][][] gap=eval(probe,new double[][]{{1e-8,.0125},{1e-8,.005},{.02575,.02575}});
      double[][][] pole=eval(probe,plane(2,.075,0,.0125,0,.005,100,40));
      double[][][] yoke=eval(probe,plane(2,.075,.0385,.0635,0,.0125,140,70));
      for(int i=0;i<drives.length;i++) {
        System.out.printf(Locale.ROOT,"TEAM20_PROBE %s %.0f %.10g %.10g %.10g %.10g%n",
          tag,drives[i],gap[2][i][0],gap[2][i][1],mean(pole[2][i]),mean(yoke[2][i]));
      }
      double[][] line=new double[3][25];
      for(int i=0;i<25;i++) {
        line[0][i]=.013;
        line[1][i]=i<11 ? .004 : Math.max(1e-8,(i-11)*.001);
        line[2][i]=i<11 ? .120+i*.001 : .125;
      }
      double[][][] lines=eval(probe,line);
      for(int i=0;i<drives.length;i++) for (int k=0;k<25;k++) {
        System.out.printf(Locale.ROOT,"TEAM20_LINE %s %.0f %d %.8g %.8g %.8g %.10g%n",
          tag,drives[i],k+1,line[0][k],line[1][k],line[2][k],lines[0][i][k]);
      }
      for(double offset:new double[]{.00025,.0005,.00075}) {
        for(int density:new int[]{1,2}) {
          double x=.0125+offset,y=.005+offset,bottom=.0265-offset,top=.125+offset;
          double[] f=new double[drives.length];
          integrate(f,eval(probe,plane(2,bottom,0,x,0,y,50*density,24*density)),2,-1,x*y);
          integrate(f,eval(probe,plane(2,top,0,x,0,y,50*density,24*density)),2,1,x*y);
          integrate(f,eval(probe,plane(0,x,0,y,bottom,top,24*density,360*density)),0,1,y*(top-bottom));
          integrate(f,eval(probe,plane(1,y,0,x,bottom,top,50*density,360*density)),1,1,x*(top-bottom));
          for(int i=0;i<drives.length;i++) {
            System.out.printf(Locale.ROOT,"TEAM20_STRESS %s %.0f %.3f %d %.9g%n",tag,drives[i],offset*1000,density,f[i]);
          }
        }
      }
      ModelUtil.remove("Team");
    }
    System.out.println("TEAM20_AUDIT_DONE");
  }

  private static double[][][] eval(NumericalFeature p,double[][] xyz) {
    p.setInterpolationCoordinates(xyz);
    var data=p.getData();
    for(var each:data) for(var solution:each) for(double value:solution) {
      if(!Double.isFinite(value)) throw new IllegalStateException("A TEAM 20 evaluation point is outside the solved domain");
    }
    return data;
  }
  private static double[][] plane(int axis,double at,double a0,double a1,double b0,double b1,int na,int nb) {
    int a=axis==0 ? 1 : 0;
    int b=axis==2 ? 1 : 2;
    double[][] xyz=new double[3][na*nb];
    for(int i=0;i<na;i++) for(int j=0;j<nb;j++) {
      int k=i*nb+j;
      xyz[axis][k]=at;
      xyz[a][k]=a0+(i+.5)*(a1-a0)/na;
      xyz[b][k]=b0+(j+.5)*(b1-b0)/nb;
    }
    return xyz;
  }
  private static void integrate(double[] f,double[][][] field,int axis,int sign,double area) {
    for(int i=0;i<f.length;i++) {
      var x=field[0][i]; var y=field[1][i]; var z=field[2][i];
      double sum=0;
      for(int k=0;k<z.length;k++) {
        double projection=field[axis][i][k]*z[k];
        sum+=axis==2 ? projection-(x[k]*x[k]+y[k]*y[k]+z[k]*z[k])/2 : projection;
      }
      f[i]+=4*sign*area*sum/(z.length*4e-7*Math.PI);
    }
  }
  private static double mean(double[] x) { return java.util.Arrays.stream(x).average().orElseThrow(); }
}

