package org.onscreen.keyboard;
import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.provider.Settings;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;
public class Main extends Activity {
 LinearLayout layout;
 android.content.SharedPreferences p;
 void button(String s,Runnable r){Button b=new Button(this); b.setText(s); layout.addView(b); b.setOnClickListener(v->r.run());}
 public void onCreate(Bundle b){super.onCreate(b);p=getSharedPreferences("cfg",0); show();}
 void show(){layout=new LinearLayout(this);layout.setOrientation(1);layout.setPadding(24,24,24,24);ScrollView sc=new ScrollView(this);sc.addView(layout);setContentView(sc);
 TextView t=new TextView(this);t.setText("OnScreen Keyboard\nEnable overlay permission and select this app as your keyboard first.");t.setTextSize(20);layout.addView(t);
 button("1. Allow display over other apps",()->{if(!Settings.canDrawOverlays(this))startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));else Toast.makeText(this,"Permission granted",0).show();});
 button("2. Enable keyboard",()->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
 button("3. Choose keyboard",()->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());
 button("Mode 1: floating keyboard",()->start(1));
 button("Mode 2: custom buttons",()->start(2));
 button("Add custom button",()->edit(-1));
 int n=p.getInt("count",0);for(int i=0;i<n;i++){final int j=i;button("Edit "+p.getString("label"+i,"Button"),()->edit(j));}
 button("Stop overlay",()->stopService(new Intent(this,Overlay.class)));
 }
 void start(int mode){if(!Settings.canDrawOverlays(this)){Toast.makeText(this,"Allow overlay permission first",1).show();return;}p.edit().putInt("mode",mode).apply();startService(new Intent(this,Overlay.class));}
 void edit(int index){LinearLayout l=new LinearLayout(this);l.setOrientation(1);EditText label=new EditText(this);label.setHint("Button label");l.addView(label);EditText keys=new EditText(this);keys.setHint("Key names e.g. CTRL,A or SPACE");l.addView(keys);
 if(index>=0){label.setText(p.getString("label"+index,""));keys.setText(p.getString("keys"+index,""));}
 AlertDialog.Builder a=new AlertDialog.Builder(this).setTitle("Configure button").setView(l).setPositiveButton("Save",(d,w)->{int i=index<0?p.getInt("count",0):index; p.edit().putString("label"+i,label.getText().toString()).putString("keys"+i,keys.getText().toString()).putInt("count",Math.max(p.getInt("count",0),i+1)).apply();show();}).setNegativeButton("Cancel",null);
 if(index>=0)a.setNeutralButton("Delete",(d,w)->{int n=p.getInt("count",0);SharedPreferences.Editor e=p.edit();for(int j=index;j<n-1;j++){e.putString("label"+j,p.getString("label"+(j+1),""));e.putString("keys"+j,p.getString("keys"+(j+1),""));}e.putInt("count",n-1).apply();show();});a.show();}
}
