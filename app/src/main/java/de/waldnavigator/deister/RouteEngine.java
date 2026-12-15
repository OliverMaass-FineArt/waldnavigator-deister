package de.waldnavigator.deister;

import java.util.*;

/** Metric local projection and shortest path over actual OSM edges only. */
public final class RouteEngine {
    private static final double R = 6371008.8, LAT0 = 52.2404, LON0 = 9.6237;
    private static final double Y = Math.PI / 180 * R, X = Y * Math.cos(Math.toRadians(LAT0));
    public static final class P {
        public final double x,y;
        public P(double x,double y){this.x=x;this.y=y;}
        public static P gps(double lon,double lat){return new P((lon-LON0)*X,(lat-LAT0)*Y);}
        public double distance(P p){return Math.hypot(x-p.x,y-p.y);}
        public P mix(P p,double t){return new P(x+(p.x-x)*t,y+(p.y-y)*t);}
    }
    public static final class Edge {
        final int a,b; final double length; final boolean forward,backward;
        public Edge(int a,int b,double length,boolean forward,boolean backward){this.a=a;this.b=b;this.length=length;this.forward=forward;this.backward=backward;}
    }
    private static final class Link { final int to; final double cost; Link(int t,double c){to=t;cost=c;} }
    public static final class Snap {
        final int index; final double t; public final double offset; public final P point;
        Snap(int i,double t,double offset,P p){index=i;this.t=t;this.offset=offset;point=p;}
    }
    public static final class Result {
        public final boolean ok; public final String reason; public final List<P> points; public final double length,startOffset,endOffset;
        Result(boolean ok,String reason,List<P> points,double length,double startOffset,double endOffset){this.ok=ok;this.reason=reason;this.points=points;this.length=length;this.startOffset=startOffset;this.endOffset=endOffset;}
    }
    final List<P> nodes; final List<Edge> edges; final List<List<Link>> base;
    public RouteEngine(List<P> nodes,List<Edge> edges){this.nodes=new ArrayList<>(nodes);this.edges=new ArrayList<>(edges);base=new ArrayList<>();for(int i=0;i<nodes.size();i++)base.add(new ArrayList<>());for(Edge e:edges){if(e.forward)base.get(e.a).add(new Link(e.b,e.length));if(e.backward)base.get(e.b).add(new Link(e.a,e.length));}}
    public Snap snap(P p){Snap best=null;for(int i=0;i<edges.size();i++){Edge e=edges.get(i);P a=nodes.get(e.a),b=nodes.get(e.b);double dx=b.x-a.x,dy=b.y-a.y,d=dx*dx+dy*dy;if(d==0)continue;double t=Math.max(0,Math.min(1,((p.x-a.x)*dx+(p.y-a.y)*dy)/d));P q=a.mix(b,t);double off=p.distance(q);if(best==null||off<best.offset)best=new Snap(i,t,off,q);}return best;}
    private Result fail(String why,Snap s,Snap t){return new Result(false,why,Collections.emptyList(),0,s==null?Double.NaN:s.offset,t==null?Double.NaN:t.offset);}
    private static void add(List<List<Link>> adj,int a,int b,double cost){adj.get(a).add(new Link(b,cost));}
    public Result route(P start,P end){Snap s=snap(start),t=snap(end);if(s==null||t==null)return fail("Kein Wegenetz verfügbar.",s,t);if(s.offset>35)return fail("Start zu weit vom erfassten Wegenetz entfernt.",s,t);if(t.offset>50)return fail("Ziel zu weit vom erfassten Wegenetz entfernt.",s,t);
        int n=nodes.size(),S=n,T=n+1;List<List<Link>> adj=new ArrayList<>();for(List<Link> l:base)adj.add(new ArrayList<>(l));adj.add(new ArrayList<>());adj.add(new ArrayList<>());Edge a=edges.get(s.index),b=edges.get(t.index);
        if(a.forward)add(adj,S,a.b,(1-s.t)*a.length);if(a.backward)add(adj,S,a.a,s.t*a.length);if(b.forward)add(adj,b.a,T,t.t*b.length);if(b.backward)add(adj,b.b,T,(1-t.t)*b.length);
        if(s.t<1e-8)add(adj,S,a.a,0);if(s.t>1-1e-8)add(adj,S,a.b,0);if(t.t<1e-8)add(adj,b.a,T,0);if(t.t>1-1e-8)add(adj,b.b,T,0);
        if(s.index==t.index&&((s.t<=t.t&&a.forward)||(s.t>=t.t&&a.backward)))add(adj,S,T,Math.abs(s.t-t.t)*a.length);
        double[] d=new double[n+2];Arrays.fill(d,Double.POSITIVE_INFINITY);int[] prev=new int[n+2];Arrays.fill(prev,-1);d[S]=0;
        PriorityQueue<double[]> q=new PriorityQueue<>(Comparator.comparingDouble(v->v[1]));q.add(new double[]{S,0});while(!q.isEmpty()){double[] cur=q.poll();int u=(int)cur[0];if(cur[1]>d[u])continue;if(u==T)break;for(Link l:adj.get(u)){double nd=d[u]+l.cost;if(nd<d[l.to]){d[l.to]=nd;prev[l.to]=u;q.add(new double[]{l.to,nd});}}}
        if(!Double.isFinite(d[T]))return fail("Keine durchgängige Route im erfassten Wegenetz.",s,t);List<P> points=new ArrayList<>();for(int i=T;i!=-1;i=prev[i])points.add(i==T?t.point:i==S?s.point:nodes.get(i));Collections.reverse(points);return new Result(true,"",points,d[T],s.offset,t.offset);
    }
}
