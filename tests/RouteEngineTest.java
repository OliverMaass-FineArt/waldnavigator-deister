package de.waldnavigator.deister;
import java.nio.file.*;
import java.util.*;
import static de.waldnavigator.deister.RouteEngine.P;
public final class RouteEngineTest {
 static int tests=0;
 static void check(boolean b,String m){tests++;if(!b)throw new AssertionError(m);}
 static void close(double a,double b){check(Math.abs(a-b)<.001,"Länge: "+a+" != "+b);}
 public static void main(String[] args)throws Exception{
    List<P> n=Arrays.asList(new P(0,0),new P(100,0),new P(100,100),new P(300,0),new P(400,0));
    RouteEngine g=new RouteEngine(n,Arrays.asList(new RouteEngine.Edge(0,1,100,true,true),new RouteEngine.Edge(1,2,100,true,true),new RouteEngine.Edge(3,4,100,true,true)));
    RouteEngine.Result r=g.route(new P(20,0),new P(100,80));check(r.ok,"verbundene Route");close(r.length,160);
    r=g.route(new P(20,0),new P(80,0));check(r.ok,"gleiche Kante");close(r.length,60);
    check(!g.route(new P(20,0),new P(350,0)).ok,"getrennte Komponenten");check(!g.route(new P(20,-36),new P(80,0)).ok,"Start zu weit entfernt");check(!g.route(new P(20,0),new P(80,-51)).ok,"Ziel zu weit entfernt");
    r=g.route(new P(20,-10),new P(80,-15));check(r.ok,"Annäherung");close(r.startOffset,10);close(r.endOffset,15);close(r.length,60);close(r.points.get(0).y,0);close(r.points.get(r.points.size()-1).y,0);
    g=new RouteEngine(n,Collections.singletonList(new RouteEngine.Edge(0,1,100,true,false)));check(g.route(new P(20,0),new P(80,0)).ok,"Einbahn vorwärts");check(!g.route(new P(80,0),new P(20,0)).ok,"Einbahn rückwärts");check(g.route(new P(0,0),new P(100,0)).ok,"Endpunkte");check(!g.route(new P(100,0),new P(0,0)).ok,"Endpunkte rückwärts");
    g=new RouteEngine(n,Collections.emptyList());check(!g.route(n.get(0),n.get(1)).ok,"leerer Graph");
    System.out.println(tests+" synthetische Assertions bestanden.");
    List<P> nodes=new ArrayList<>(),targets=new ArrayList<>(),parking=new ArrayList<>();List<RouteEngine.Edge> edges=new ArrayList<>();
    for(String line:Files.readAllLines(Path.of(args[0]))){String[] s=line.split("\t");switch(s[0]){case "N":nodes.add(P.gps(Double.parseDouble(s[1]),Double.parseDouble(s[2])));break;case "E":edges.add(new RouteEngine.Edge(Integer.parseInt(s[1]),Integer.parseInt(s[2]),Double.parseDouble(s[3]),Boolean.parseBoolean(s[4]),Boolean.parseBoolean(s[5])));break;case "T":targets.add(P.gps(Double.parseDouble(s[2]),Double.parseDouble(s[3])));break;case "P":parking.add(P.gps(Double.parseDouble(s[1]),Double.parseDouble(s[2])));break;}}
    g=new RouteEngine(nodes,edges);int near=0;for(P t:targets)if(g.snap(t).offset<=50)near++;check(near==2401,"Abdeckung: "+near);
    for(int i=0;i<parking.size();i++){int ok=0,fail=0;for(P t:targets){r=g.route(parking.get(i),t);if(r.ok){ok++;check(r.length>=0&&Double.isFinite(r.length)&&r.endOffset<=50&&r.startOffset<=35,"gültige Route");check(r.points.get(r.points.size()-1).distance(t)<=50.001,"Annäherungspunkt");}else fail++;}System.out.println("Parkplatz "+(i+1)+": "+ok+" berechenbar, "+fail+" abgelehnt.");check(ok==2401&&fail==671,"Abweichende Abdeckung");}
    System.out.println("6.144 reale Graph-Simulationen abgeschlossen; kein Praxistest.");
 }
}
