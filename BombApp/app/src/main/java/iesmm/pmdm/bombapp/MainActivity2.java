package iesmm.pmdm.bombapp;

import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class MainActivity2 extends AppCompatActivity {

    private TextView tvCronometer;
    private ImageView imageView;
    private int secondsInput;
    private MediaPlayer mediaPlayer;
    private boolean isExploded = false; // Bandera para evitar múltiples explosiones si el usuario rota la pantalla, etc.

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2); // Layout correcto

        tvCronometer = findViewById(R.id.cronometer);
        imageView = findViewById(R.id.imageView);

        secondsInput = getIntent().getIntExtra("SECONDS_KEY", 0);

        tvCronometer.setText(String.valueOf(secondsInput));
        imageView.setImageResource(R.drawable.bomb); // Imagen inicial

        updateExecutionCount();
        startCountdownAsync();
    }

    private void updateExecutionCount() {
        SharedPreferences prefs = getSharedPreferences("BombAppConfig", MODE_PRIVATE);
        int times = prefs.getInt("times_executed", 0);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("times_executed", times + 1);
        editor.apply();
        Log.d("BombApp", "Ejecuciones totales: " + (times + 1));
    }

    private void startCountdownAsync() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                for (int i = secondsInput; i >= 0; i--) {
                    if (isExploded) break; // Seguridad

                    final int currentSecond = i;

                    // Actualizar UI
                    handler.post(() -> tvCronometer.setText(String.valueOf(currentSecond)));

                    if (i > 0) {
                        Thread.sleep(1000);
                    }
                }

                // Al llegar a 0, explotar
                handler.post(this::triggerExplosion);

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
    }

    private void triggerExplosion() {
        if (isExploded) return;
        isExploded = true;

        // Cambiar a imagen de explosión
        imageView.setImageResource(R.drawable.explotion);

        // Reproducir sonido
        playSound();
    }

    private void playSound() {
        if (mediaPlayer != null) mediaPlayer.release();

        mediaPlayer = MediaPlayer.create(this, R.raw.bomb);
        if (mediaPlayer != null) {
            mediaPlayer.start();
            mediaPlayer.setOnCompletionListener(MediaPlayer::release);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        isExploded = true;
    }
}