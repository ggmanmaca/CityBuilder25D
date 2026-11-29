package com.citybuilder.android;
import android.app.Activity; import android.os.Bundle; import android.widget.TextView; import android.graphics.Color;
public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> runOnUiThread(() -> {
            TextView tv = new TextView(this); tv.setText("CRASH: " + android.util.Log.getStackTraceString(e));
            tv.setTextColor(Color.RED); tv.setBackgroundColor(Color.BLACK); setContentView(tv);
        }));
        setContentView(new GameView(this));
    }
}