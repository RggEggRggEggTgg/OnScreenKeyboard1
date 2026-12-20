package org.onscreen.keyboard;
import android.inputmethodservice.InputMethodService;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import android.os.*;
public class Keys extends InputMethodService {
 static Keys active;
 public void onStartInput(EditorInfo info,boolean restart){super.onStartInput(info,restart);active=this;}
 public void onFinishInput(){super.onFinishInput();if(active==this)active=null;}
 public void onDestroy(){if(active==this)active=null;super.onDestroy();}
 public boolean send(String spec){InputConnection c=getCurrentInputConnection();if(c==null)return false;
 String[] parts=spec.toUpperCase(java.util.Locale.ROOT).split(",");int meta=0;java.util.ArrayList<Integer> codes=new java.util.ArrayList<>();
 for(String part:parts){String k=part.trim();int code=key(k);if(code<0)return false;codes.add(code);}
 long t=SystemClock.uptimeMillis();for(int code:codes){c.sendKeyEvent(new KeyEvent(t,t,KeyEvent.ACTION_DOWN,code,0,meta));meta|=modifier(code);}
 for(int i=codes.size()-1;i>=0;i--){int code=codes.get(i);c.sendKeyEvent(new KeyEvent(t,SystemClock.uptimeMillis(),KeyEvent.ACTION_UP,code,0,meta));meta&=~modifier(code);}return true;}
 int modifier(int c){switch(c){case KeyEvent.KEYCODE_CTRL_LEFT:return KeyEvent.META_CTRL_ON|KeyEvent.META_CTRL_LEFT_ON;case KeyEvent.KEYCODE_SHIFT_LEFT:return KeyEvent.META_SHIFT_ON|KeyEvent.META_SHIFT_LEFT_ON;case KeyEvent.KEYCODE_ALT_LEFT:return KeyEvent.META_ALT_ON|KeyEvent.META_ALT_LEFT_ON;}return 0;}
 int key(String s){if(s.equals("CTRL"))return KeyEvent.KEYCODE_CTRL_LEFT;if(s.equals("SHIFT"))return KeyEvent.KEYCODE_SHIFT_LEFT;if(s.equals("ALT"))return KeyEvent.KEYCODE_ALT_LEFT;if(s.equals("SPACE"))return KeyEvent.KEYCODE_SPACE;if(s.equals("ENTER"))return KeyEvent.KEYCODE_ENTER;if(s.equals("BACKSPACE"))return KeyEvent.KEYCODE_DEL;
 if(s.length()==1){char c=s.charAt(0);if(c>='A'&&c<='Z')return KeyEvent.KEYCODE_A+c-'A';if(c>='0'&&c<='9')return KeyEvent.KEYCODE_0+c-'0';}
 int k=KeyEvent.keyCodeFromString("KEYCODE_"+s);return k==KeyEvent.KEYCODE_UNKNOWN?-1:k;}
 public View onCreateInputView(){return keyboard();}
 View keyboard(){LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xff20242c);for(String row:new String[]{"Q W E R T Y U I O P","A S D F G H J K L","Z X C V B N M","CTRL ALT SHIFT SPACE BACKSPACE ENTER"}){LinearLayout line=new LinearLayout(this);root.addView(line);for(String k:row.split(" ")){Button b=new Button(this);b.setText(k);b.setTextSize(10);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(0,0,0,0);line.addView(b,new LinearLayout.LayoutParams(0,56,1));b.setOnClickListener(v->send(k));}}return root;}
}
