package de.waldnavigator.deister;

import android.content.Context;
import android.graphics.*;
import android.view.*;
import java.util.*;
import static de.waldnavigator.deister.RouteEngine.P;

final class MapView extends View {
    interface Listener {void selected(OfflineData.Biotope b);void moved();}
    final OfflineData data; final Listener listener; final Paint paint=new Paint(3); final ScaleGestureDetector pinch; final GestureDetector gesture; final float density;
    double cx=0,cy=0,scale=1,minScale=.1,maxScale=15; boolean initialized=false, showLabels=true; OfflineData.Biotope selected; P location,previewStart; double accuracy; RouteEngine.Result route; Set<String> favorites=Collections.emptySet();
    MapView(Context c,OfflineData data,Listener l){super(c);this.data=data;listener=l;density=getResources().getDisplayMetrics().density;setContentDescription("Offline-Karte. Biotope können auch über die Suche ausgewählt werden.");setFocusable(true);
        pinch=new ScaleGestureDetector(c,new ScaleGestureDetector.SimpleOnScaleGestureListener(){@Override public boolean onScale(ScaleGestureDetector d){zoom(d.getScaleFactor(),d.getFocusX(),d.getFocusY());listener.moved();return true;}});
        gesture=new GestureDetector(c,new GestureDetector.SimpleOnGestureListener(){@Override public boolean onDown(android.view.MotionEvent e){return true;}@Override public boolean onScroll(android.view.MotionEvent e1,android.view.MotionEvent e2,float dx,float dy){if(!pinch.isInProgress()&&e2.getPointerCount()==1){cx+=dx/scale;cy-=dy/scale;clamp();invalidate();listener.moved();}return true;}@Override public boolean onDoubleTap(android.view.MotionEvent e){zoom(1.7,e.getX(),e.getY());listener.moved();return true;}@Override public boolean onSingleTapConfirmed(android.view.MotionEvent e){OfflineData.Biotope best=null;double dist=dp(22);for(OfflineData.Biotope b:data.trees){double d=Math.hypot(sx(b.p)-e.getX(),sy(b.p)-e.getY());if(d<dist){dist=d;best=b;}}if(best!=null){performClick();listener.selected(best);}return true;}});}
    float dp(float n){return n*density;} float sx(P p){return (float)(getWidth()/2.0+(p.x-cx)*scale);} float sy(P p){return (float)(getHeight()/2.0-(p.y-cy)*scale);}
    @Override public boolean performClick(){super.performClick();return true;}
    @Override public boolean onTouchEvent(android.view.MotionEvent e){pinch.onTouchEvent(e);gesture.onTouchEvent(e);return true;}
    @Override protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);if(w>0&&h>0){minScale=Math.min(w/1400.0,h/1250.0)*.55;maxScale=dp(18);if(!initialized){overview();initialized=true;}else{scale=Math.max(minScale,Math.min(maxScale,scale));invalidate();}}}
    void clamp(){cx=Math.max(-5000,Math.min(5000,cx));cy=Math.max(-5000,Math.min(5000,cy));}
    void overview(){fit(data.trees.stream().map(b->b.p).collect(java.util.stream.Collectors.toList()),55);}
    void fit(List<P> list,int padding){if(list.isEmpty()||getWidth()==0||getHeight()==0)return;double minX=Double.POSITIVE_INFINITY,maxX=-minX,minY=minX,maxY=-minX;for(P p:list){minX=Math.min(minX,p.x);maxX=Math.max(maxX,p.x);minY=Math.min(minY,p.y);maxY=Math.max(maxY,p.y);}cx=(minX+maxX)/2;cy=(minY+maxY)/2;scale=Math.min(maxScale,Math.max(minScale,Math.min(Math.max(1,getWidth()-dp(padding)*2)/Math.max(30,maxX-minX),Math.max(1,getHeight()-dp(padding)*2)/Math.max(30,maxY-minY))));invalidate();}
    void focus(P p){cx=p.x;cy=p.y;scale=Math.max(scale,dp(2.4f));invalidate();}
    void zoom(double factor,float x,float y){double old=scale;scale=Math.max(minScale,Math.min(maxScale,scale*factor));cx+=(x-getWidth()/2.0)*(1/old-1/scale);cy-=(y-getHeight()/2.0)*(1/old-1/scale);clamp();invalidate();}
    void fill(int color){paint.setColor(color);paint.setStyle(Paint.Style.FILL);paint.setPathEffect(null);}
    void stroke(int color,float width){paint.setColor(color);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(width);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);paint.setPathEffect(null);}
    Path path(List<P> pts,boolean close){Path p=new Path();boolean first=true;for(P q:pts){if(first){p.moveTo(sx(q),sy(q));first=false;}else p.lineTo(sx(q),sy(q));}if(close)p.close();return p;}
    int c(String s){return Color.parseColor(s);} void text(Canvas c,String s,float x,float y,float size,int color){fill(color);paint.setTextSize(dp(size));paint.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));c.drawText(s,x,y,paint);}
    boolean visible(P p,float margin){float x=sx(p),y=sy(p);return x>=-margin&&x<=getWidth()+margin&&y>=-margin&&y<=getHeight()+margin;}
    @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);canvas.drawColor(c("#ECEDE2"));
        for(OfflineData.Shape a:data.areas){int color=Arrays.asList("forest","wood","cemetery").contains(a.type)?c("#D0DDC5"):a.type.equals("building")?c("#CEC8B8"):c("#E0E2D4");fill(color);canvas.drawPath(path(a.points,true),paint);stroke(c("#C4CCB9"),dp(.6f));canvas.drawPath(path(a.points,true),paint);}
        for(OfflineData.Shape a:data.paths){Path p=path(a.points,false);boolean wide=!a.type.equals("path")&&!a.type.equals("footway");stroke(c("#B3AB98"),dp(wide?5:3));canvas.drawPath(p,paint);stroke(a.routeable?c("#FFFCF2"):c("#D8C6B9"),dp(wide?3.5f:1.8f));canvas.drawPath(p,paint);}
        float dot=scale>dp(2)?dp(3.5f):scale>dp(.9f)?dp(2.2f):dp(1.5f);for(OfflineData.Biotope b:data.trees){if(!visible(b.p,dp(25)))continue;float x=sx(b.p),y=sy(b.p);fill(favorites.contains(b.id)?c("#B17832"):c("#547A59"));canvas.drawCircle(x,y,dot,paint);if(showLabels&&scale>dp(3.6f)){text(canvas,b.id,x+dp(5),y-dp(3),11,c("#304536"));}}
        for(OfflineData.Poi p:data.pois){boolean parking=p.type.equals("parking");if(!parking&&scale<dp(1.4f))continue;if(!visible(p.p,dp(30)))continue;float x=sx(p.p),y=sy(p.p);fill(c("#FAF8EF"));canvas.drawCircle(x,y,dp(9),paint);stroke(c("#69766C"),dp(1));canvas.drawCircle(x,y,dp(9),paint);String s=parking?"P":p.type.equals("toilets")?"WC":p.type.equals("bench")?"B":"i";text(canvas,s,x-dp(s.length()==2?7:3),y+dp(4),s.length()==2?9:12,c("#354D43"));}
        if(route!=null&&route.ok&&!route.points.isEmpty()){Path p=path(route.points,false);stroke(Color.WHITE,dp(7));canvas.drawPath(p,paint);stroke(c("#286D9B"),dp(4));canvas.drawPath(p,paint);P last=route.points.get(route.points.size()-1);fill(c("#286D9B"));canvas.drawCircle(sx(last),sy(last),dp(5),paint);}
        if(previewStart!=null){fill(c("#976827"));canvas.drawCircle(sx(previewStart),sy(previewStart),dp(7),paint);text(canvas,"Start",sx(previewStart)+dp(10),sy(previewStart),12,c("#60461E"));}
        if(location!=null){float x=sx(location),y=sy(location);fill(0x22406FA8);canvas.drawCircle(x,y,(float)(accuracy*scale),paint);stroke(0x66406FA8,dp(1));canvas.drawCircle(x,y,(float)(accuracy*scale),paint);fill(Color.WHITE);canvas.drawCircle(x,y,dp(9),paint);fill(c("#286D9B"));canvas.drawCircle(x,y,dp(6),paint);}
        if(selected!=null){float x=sx(selected.p),y=sy(selected.p);fill(Color.WHITE);canvas.drawCircle(x,y,dp(11),paint);fill(c("#315B46"));canvas.drawCircle(x,y,dp(8),paint);String s=selected.id;paint.setTextSize(dp(14));float w=paint.measureText(s)+dp(20);RectF r=new RectF(x-w/2,y-dp(41),x+w/2,y-dp(16));fill(c("#315B46"));canvas.drawRoundRect(r,dp(8),dp(8),paint);text(canvas,s,x-(w-dp(20))/2,y-dp(24),14,Color.WHITE);}
        // Scale and north indicator, independent of map zoom.
        double meters= Math.pow(10,Math.floor(Math.log10(dp(70)/scale)));if(meters*scale<dp(35))meters*=2;float width=(float)(meters*scale),bottom=getHeight()-dp(14);fill(0xEFFFFFFF);canvas.drawRoundRect(dp(10),bottom-dp(27),dp(25)+width,bottom+dp(4),dp(5),dp(5),paint);stroke(c("#374B40"),dp(1.5f));canvas.drawLine(dp(17),bottom-dp(3),dp(17)+width,bottom-dp(3),paint);text(canvas,Math.round(meters)+" m",dp(17),bottom-dp(10),10,c("#374B40"));text(canvas,"↑ N",dp(12),dp(23),13,c("#374B40"));
    }
}
