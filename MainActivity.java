package com.zeus.asistente;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int SPEECH_REQUEST = 10;
    private static final int AUDIO_PERMISSION = 11;
    private TextView status;
    private TextToSpeech tts;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        status = findViewById(R.id.status);
        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) tts.setLanguage(new Locale("es", "BO"));
        });
        Button listen = findViewById(R.id.listenButton);
        listen.setOnClickListener(v -> startListening());
        Button alarm = findViewById(R.id.testAlarmButton);
        alarm.setOnClickListener(v -> scheduleAlarm(60));
    }

    private void startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, AUDIO_PERMISSION);
            return;
        }
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-BO");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla con ZEUS");
        try { startActivityForResult(intent, SPEECH_REQUEST); }
        catch (Exception e) { say("No encuentro un servicio de reconocimiento de voz."); }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == SPEECH_REQUEST && result == RESULT_OK && data != null) {
            ArrayList<String> matches = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (matches == null || matches.isEmpty()) return;
            String phrase = matches.get(0).toLowerCase(new Locale("es", "BO"));
            status.setText("Te escuché: " + matches.get(0));
            if (phrase.contains("alarma") && phrase.contains("minuto")) {
                scheduleAlarm(60);
            } else {
                say("Te escuché. En esta primera versión puedo hacer una prueba de alarma de un minuto.");
            }
        }
    }

    private void scheduleAlarm(int seconds) {
        AlarmManager manager = (AlarmManager) getSystemService(ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(this, 1001, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        long when = System.currentTimeMillis() + seconds * 1000L;
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            if (android.os.Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms()) {
                status.setText("Activa el permiso de alarmas exactas en Ajustes.");
                say("Necesito permiso para programar alarmas exactas.");
                return;
            }
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, pending);
        } else {
            manager.setExact(AlarmManager.RTC_WAKEUP, when, pending);
        }
        status.setText("Alarma de prueba programada para dentro de un minuto.");
        say("Alarma programada para dentro de un minuto.");
    }

    private void say(String message) {
        if (tts != null) tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "ZEUS");
    }

    @Override public void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
