package com.ejemplo.tomate;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public final class TomateOverlayService extends Service implements RecognitionListener {
    private static final String CHANNEL = "tomate_agent";
    private static final int NOTIFICATION_ID = 41;
    private WindowManager windowManager;
    private TomateView tomato;
    private WindowManager.LayoutParams windowParams;
    private SpeechRecognizer recognizer;
    private TextToSpeech tts;
    private boolean ttsReady;
    private boolean listening;
    private float downX, downY;
    private int initialX, initialY;
    private long downAt;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(NOTIFICATION_ID, buildNotification());
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int languageStatus = tts.setLanguage(new Locale("es", "ES"));
                ttsReady = languageStatus >= TextToSpeech.LANG_AVAILABLE;
                tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override public void onStart(String utteranceId) {
                        if (tomato != null) tomato.post(() -> tomato.setTalking(true));
                    }
                    @Override public void onDone(String utteranceId) {
                        if (tomato != null) tomato.post(() -> tomato.setTalking(false));
                    }
                    @Override public void onError(String utteranceId) {
                        if (tomato != null) tomato.post(() -> tomato.setTalking(false));
                    }
                });
            }
        });
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(this);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Concede el permiso de ventana flotante.", Toast.LENGTH_LONG).show();
            stopSelf();
            return;
        }
        addTomato();
    }

    private void addTomato() {
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        tomato = new TomateView(this);
        int size = Math.round(78 * getResources().getDisplayMetrics().density);
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        windowParams = new WindowManager.LayoutParams(size, size, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        windowParams.gravity = Gravity.TOP | Gravity.START;
        windowParams.x = dp(18);
        windowParams.y = dp(120);
        tomato.setOnTouchListener(this::onTomatoTouch);
        windowManager.addView(tomato, windowParams);
    }

    private boolean onTomatoTouch(View view, MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getRawX();
                downY = event.getRawY();
                initialX = windowParams.x;
                initialY = windowParams.y;
                downAt = System.currentTimeMillis();
                return true;
            case MotionEvent.ACTION_MOVE:
                windowParams.x = initialX + Math.round(event.getRawX() - downX);
                windowParams.y = initialY + Math.round(event.getRawY() - downY);
                windowManager.updateViewLayout(tomato, windowParams);
                return true;
            case MotionEvent.ACTION_UP:
                float moved = Math.abs(event.getRawX() - downX) + Math.abs(event.getRawY() - downY);
                if (moved < dp(12) && System.currentTimeMillis() - downAt < 700) startListening();
                return true;
            default:
                return true;
        }
    }

    private void startListening() {
        if (recognizer == null || listening) {
            if (recognizer == null) say("No encuentro un servicio de reconocimiento de voz.");
            return;
        }
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES");
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
        listening = true;
        tomato.setTalking(false);
        try {
            recognizer.startListening(intent);
        } catch (RuntimeException e) {
            listening = false;
            say("El micrófono no está listo. Prueba otra vez.");
        }
    }

    @Override
    public void onResults(android.os.Bundle results) {
        listening = false;
        ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        String text = matches == null || matches.isEmpty() ? "" : matches.get(0).toLowerCase(new Locale("es", "ES"));
        if (text.contains("salta") || text.contains("juega")) {
            if (TomateAccessibilityService.performJump()) {
                say("¡Hecho! Un toque. No soy tu entrenador personal.");
            } else {
                say("No tengo permiso de accesibilidad. Actívalo en ajustes, por favor.");
            }
        } else if (text.contains("hola")) {
            say("Hola. Soy un tomate con más iniciativa que tu calendario.");
        } else if (text.contains("para") || text.contains("silencio")) {
            say("Me callo. Disfruta de tu gloriosa autonomía.");
        } else if (!text.isEmpty()) {
            say("No entendí. Di «salta» para dar un toque, o «para» para cerrar el pico.");
        } else {
            say("No te oí. Intenta otra vez, humano.");
        }
    }

    private void say(String text) {
        if (ttsReady && tts != null) {
            if (tomato != null) tomato.setTalking(true);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tomate_reply");
            } else {
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null);
            }
        }
    }

    @Override
    public void onDestroy() {
        if (recognizer != null) {
            recognizer.cancel();
            recognizer.destroy();
        }
        if (tts != null) tts.shutdown();
        if (tomato != null) {
            tomato.release();
            if (windowManager != null) windowManager.removeView(tomato);
        }
        super.onDestroy();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) { return START_NOT_STICKY; }
    @Override public IBinder onBind(Intent intent) { return null; }
    @Override public void onReadyForSpeech(android.os.Bundle params) {}
    @Override public void onBeginningOfSpeech() {}
    @Override public void onRmsChanged(float rmsdB) {}
    @Override public void onBufferReceived(byte[] buffer) {}
    @Override public void onEndOfSpeech() {}
    @Override public void onError(int error) {
        listening = false;
        if (error != SpeechRecognizer.ERROR_CLIENT) say("No te oí. Toca otra vez y repite.");
    }
    @Override public void onPartialResults(android.os.Bundle partialResults) {}
    @Override public void onEvent(int eventType, android.os.Bundle params) {}

    private Notification buildNotification() {
        Intent open = new Intent(this, MainActivity.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pending = PendingIntent.getActivity(this, 0, open, flags);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return new Notification.Builder(this, CHANNEL)
                    .setContentTitle("Tomate Agente activo")
                    .setContentText("Toca la mascota para hablar; di «salta» para un toque.")
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentIntent(pending)
                    .build();
        }
        return new Notification.Builder(this)
                .setContentTitle("Tomate Agente activo")
                .setContentText("Toca la mascota para hablar.")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentIntent(pending)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL,
                    "Tomate Agente", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager) getSystemService(NOTIFICATION_SERVICE))
                    .createNotificationChannel(channel);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
