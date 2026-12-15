package de.waldnavigator.deister;

import android.content.Context;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static de.waldnavigator.deister.RouteEngine.P;

final class OfflineData {
    static final class Biotope { final String id,label,species; final P p; Biotope(JSONObject j)throws JSONException{id=j.getString("id");label=j.getString("label");species=j.getString("species");p=P.gps(j.getDouble("longitude"),j.getDouble("latitude"));} }
    static final class Shape { final List<P> points; final String type; final boolean routeable; Shape(List<P> p,String t,boolean r){points=p;type=t;routeable=r;} }
    static final class Poi { final P p; final String type,label; Poi(P p,String type,String label){this.p=p;this.type=type;this.label=label;} }
    final List<Biotope> trees=new ArrayList<>(); final Map<String,Biotope> byId=new HashMap<>(); final List<Shape> paths=new ArrayList<>(),areas=new ArrayList<>(); final List<Poi> pois=new ArrayList<>(); final RouteEngine engine;
    static String read(Context c,String file)throws IOException{try(InputStream in=c.getAssets().open(file);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);return new String(out.toByteArray(),StandardCharsets.UTF_8);}}
    static P p(JSONArray a)throws JSONException{return P.gps(a.getDouble(0),a.getDouble(1));}
    static List<P> line(JSONArray a)throws JSONException{List<P> l=new ArrayList<>();for(int i=0;i<a.length();i++)l.add(p(a.getJSONArray(i)));return l;}
    OfflineData(Context c)throws Exception{
        JSONArray data=new JSONArray(read(c,"biotope.json"));for(int i=0;i<data.length();i++){Biotope b=new Biotope(data.getJSONObject(i));if(byId.put(b.id,b)!=null)throw new IOException("Doppelte Biotopnummer");trees.add(b);}if(trees.size()!=3072)throw new IOException("Unvollständige Biotopdaten");
        JSONObject map=new JSONObject(read(c,"offline-map.json"));JSONArray features=map.getJSONObject("paths").getJSONArray("features");for(int i=0;i<features.length();i++){JSONObject f=features.getJSONObject(i),t=f.getJSONObject("properties");paths.add(new Shape(line(f.getJSONObject("geometry").getJSONArray("coordinates")),t.optString("highway"),t.optBoolean("routeable")));}
        features=map.getJSONObject("areas").getJSONArray("features");for(int i=0;i<features.length();i++){JSONObject f=features.getJSONObject(i),g=f.getJSONObject("geometry"),t=f.getJSONObject("properties");if(!g.getString("type").equals("Polygon"))continue;String kind=t.optString("landuse",t.optString("natural",t.has("building")?"building":t.optString("amenity")));areas.add(new Shape(line(g.getJSONArray("coordinates").getJSONArray(0)),kind,false));}
        features=map.getJSONObject("points").getJSONArray("features");for(int i=0;i<features.length();i++){JSONObject f=features.getJSONObject(i),t=f.getJSONObject("properties");String type=t.optString("amenity",t.optString("information",t.optString("tourism","info")));String name=t.optString("name",type.equals("parking")?"Parkplatz":type.equals("toilets")?"WC":type.equals("bench")?"Bank":type.equals("bicycle_parking")?"Fahrradstellplatz":"Information");pois.add(new Poi(p(f.getJSONObject("geometry").getJSONArray("coordinates")),type,name));}
        JSONObject graph=map.getJSONObject("graph"),ns=graph.getJSONObject("nodes");List<P> nodes=new ArrayList<>();Map<String,Integer> ids=new HashMap<>();Iterator<String> it=ns.keys();while(it.hasNext()){String k=it.next();ids.put(k,nodes.size());nodes.add(p(ns.getJSONArray(k)));}JSONArray es=graph.getJSONArray("edges");List<RouteEngine.Edge> edges=new ArrayList<>();for(int i=0;i<es.length();i++){JSONObject e=es.getJSONObject(i);edges.add(new RouteEngine.Edge(ids.get(e.getString("a")),ids.get(e.getString("b")),e.getDouble("length"),e.getBoolean("forward"),e.getBoolean("backward")));}engine=new RouteEngine(nodes,edges);
    }
}
