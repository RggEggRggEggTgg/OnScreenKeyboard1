package org.onscreen.keyboard;
import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;
public class Overlay extends Service {
 WindowManager wm; SharedPreferences p; ArrayList<View> views=new ArrayList<>(); View panel;
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);p=getSharedPreferences("cfg",0);
 if(Build.VERSION.SDK_INT>=26){NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("overlay","Keyboard overlay",NotificationManager.IMPORTANCE_LOW));Notification n=new Notification.Builder(this,"overlay").setContentTitle("OnScreen Keyboard active").setContentText("Open app to stop overlay").setSmallIcon(android.R.drawable.ic_menu_edit).setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE)).build();startForeground(1,n);}}
 public int onStartCommand(Intent i,int flags,int id){clear();if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
 if(p.getInt("mode",1)==1){Button b=button("⌨");add(b,"icon",20,120,()->toggle());}else{int n=p.getInt("count",0);for(int j=0;j<n;j++){final int k=j;Button b=button(p.getString("label"+j,"Button"));add(b,"btn"+j,20,120+j*70,()->send(p.getString("keys"+k,"")));}}return START_NOT_STICKY;}
 Button button(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setMinWidth(0);return b;}
 void send(String s){if(Keys.active==null||!Keys.active.send(s))Toast.makeText(this,"Select OnScreen Keyboard and focus an input field",Toast.LENGTH_SHORT).show();}
 WindowManager.LayoutParams params(int w,int h,int x,int y){WindowManager.LayoutParams a=new WindowManager.LayoutParams(w,h,Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);a.gravity=Gravity.TOP|Gravity.LEFT;a.x=x;a.y=y;return a;}
 void add(View v,String id,int x,int y,Runnable click){WindowManager.LayoutParams a=params(-2,-2,p.getInt(id+"x",x),p.getInt(id+"y",y));try{wm.addView(v,a);views.add(v);}catch(Exception e){return;}
 v.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;public boolean onTouch(View v,MotionEvent e){switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:sx=e.getRawX();sy=e.getRawY();ox=a.x;oy=a.y;moved=false;return true;case MotionEvent.ACTION_MOVE:float dx=e.getRawX()-sx,dy=e.getRawY()-sy;if(Math.abs(dx)+Math.abs(dy)>8)moved=true;if(moved){a.x=Math.max(0,ox+(int)dx);a.y=Math.max(0,oy+(int)dy);try{wm.updateViewLayout(v,a);}catch(Exception ignored){}}return true;case MotionEvent.ACTION_UP:if(moved)p.edit().putInt(id+"x",a.x).putInt(id+"y",a.y).apply();else click.run();return true;case MotionEvent.ACTION_CANCEL:return true;}return true;}});}
 void toggle(){if(panel!=null){try{wm.removeView(panel);}catch(Exception ignored){}panel=null;return;}
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xff20242c);
 for(String row:new String[]{"Q W E R T Y U I O P","A S D F G H J K L","Z X C V B N M","CTRL ALT SHIFT SPACE BACKSPACE ENTER"}){LinearLayout line=new LinearLayout(this);root.addView(line);for(String k:row.split(" ")){Button b=button(k);b.setTextSize(10);b.setMinimumWidth(0);b.setMinWidth(0);b.setPadding(0,0,0,0);line.addView(b,new LinearLayout.LayoutParams(0,56,1));b.setOnClickListener(v->send(k));}}
 int width=getResources().getDisplayMetrics().widthPixels;WindowManager.LayoutParams a=params(width,-2,0,Math.max(0,getResources().getDisplayMetrics().heightPixels-300));try{wm.addView(root,a);panel=root;}catch(Exception ignored){}}
 void clear(){if(panel!=null){try{wm.removeView(panel);}catch(Exception ignored){}panel=null;}for(View v:views)try{wm.removeView(v);}catch(Exception ignored){}views.clear();}
 public void onDestroy(){clear();super.onDestroy();}
}
