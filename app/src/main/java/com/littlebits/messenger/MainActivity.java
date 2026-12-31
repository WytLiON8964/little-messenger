package com.littlebits.messenger;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.graphics.Color;
public final class MainActivity extends Activity {
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(32,80,32,32);
  TextView title=new TextView(this); title.setText("little MESSENGER"); title.setTextSize(30); title.setTextColor(Color.rgb(220,55,130)); root.addView(title);
  TextView status=new TextView(this); status.setText("v1.5.5 • Development rebuild\n\nMessaging disabled until protocol integration and security validation are complete."); status.setTextSize(18); root.addView(status);
  Button send=new Button(this); send.setText("Send message"); send.setEnabled(false); root.addView(send);
  setContentView(root);
 }
}
