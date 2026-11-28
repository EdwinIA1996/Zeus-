package com.zeus.asistente;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

public class AlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (sound == null) sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        final Ringtone ringtone = RingtoneManager.getRingtone(context, sound);
        if (ringtone != null) {
            ringtone.play();
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try { if (ringtone.isPlaying()) ringtone.stop(); } catch (Exception ignored) {}
            }, 30000);
        }
        Toast.makeText(context, "¡ZEUS: hora de levantarse!", Toast.LENGTH_LONG).show();
    }
}
