package iesmm.pmdm.numbersapp;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    // Componentes de la interfaz
    private TextView tvNumber;
    private ImageView imageView;

    // Configuración de la simulación
    private static final int TOTAL_NUMBERS = 10; // Cantidad de números a generar
    private static final int MIN_RANGE = 20;     // Límite inferior del intervalo
    private static final int MAX_RANGE = 80;     // Límite superior del intervalo
    private static final String FILE_NAME = "resultados_numbers.txt";

    // Variables lógicas
    private int hits = 0; // Contador de aciertos
    private String startTime; // Para registrar cuándo empezó

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Carga tu XML activity_main.xml

        // Vincular vistas
        tvNumber = findViewById(R.id.number);
        imageView = findViewById(R.id.imageView);

        // 1. Mostrar mensaje de inicio con las reglas (Requisito 1)
        String startMsg = "Generando " + TOTAL_NUMBERS + " números. Rango: [" + MIN_RANGE + " - " + MAX_RANGE + "]";
        Toast.makeText(this, startMsg, Toast.LENGTH_LONG).show();

        // Guardar la hora de inicio para el fichero
        startTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        // 2. Iniciar la secuencia como tarea asíncrona
        startNumberSequence();
    }

    private void startNumberSequence() {
        // ExecutorService crea un hilo separado para no congelar la app
        ExecutorService executor = Executors.newSingleThreadExecutor();
        // Handler nos permite volver al hilo principal para pintar la UI
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            Random random = new Random();

            for (int i = 0; i < TOTAL_NUMBERS; i++) {
                try {
                    // Simular espera de 1 segundo (Requisito: cada segundo)
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Log.e("NumbersApp", "Error en la espera del hilo: " + e.getMessage());
                }

                // Generar número aleatorio (ej. entre 0 y 100)
                int randomNumber = random.nextInt(101);

                // Determinar si está en el intervalo
                boolean isHit = (randomNumber >= MIN_RANGE && randomNumber <= MAX_RANGE);
                if (isHit) {
                    hits++;
                }

                // Variables finales para pasarlas al hilo de la UI
                final int currentNum = randomNumber;
                final boolean success = isHit;

                // Actualizar la UI en el hilo principal
                handler.post(() -> {
                    tvNumber.setText(String.valueOf(currentNum));

                    // Mostrar imagen correspondiente
                    if (success) {
                        imageView.setImageResource(R.drawable.yes); // Imagen de acierto
                    } else {
                        // Necesitas añadir una imagen 'no.png' a tus drawables
                        imageView.setImageResource(R.drawable.no);
                    }
                });
            }

            // Al finalizar el bucle, ejecutar el cierre en el hilo principal
            handler.post(this::finishSequence);
        });
    }

    private void finishSequence() {
        // 1. Mostrar resultado final en pantalla
        String resultMsg = "Fin. Aciertos totales: " + hits + " de " + TOTAL_NUMBERS;
        Toast.makeText(this, resultMsg, Toast.LENGTH_LONG).show();
        tvNumber.setText("FIN");

        // 2. Guardar en fichero de memoria interna (Requisito persistencia)
        saveResultsToFile();
    }

    private void saveResultsToFile() {
        String dataToSave = "Inicio: " + startTime + " | Aciertos: " + hits + "\n";

        try (FileOutputStream fos = openFileOutput(FILE_NAME, Context.MODE_APPEND)) { // MODE_APPEND para no borrar historial
            fos.write(dataToSave.getBytes());

            // Log para verificar (Control de errores/comprobación)
            Log.i("NumbersApp", "Datos guardados correctamente: " + dataToSave);

        } catch (Exception e) {
            // Control de excepciones
            Log.e("NumbersApp", "Error guardando fichero: " + e.getMessage());
            Toast.makeText(this, "Error al guardar fichero", Toast.LENGTH_SHORT).show();
        }
    }
}