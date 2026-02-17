package iesmm.pmdm.sensormotionapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    // Declaración de componentes
    private TextView tvEnfadado, tvRelajado, tvFrustrado, tvNervioso, tvTolerante;
    private TextView tvResultado;
    private ImageView imgEstado;
    private ImageButton btnCapturar;

    // Formateador para mostrar solo 2 decimales
    private static final DecimalFormat df = new DecimalFormat("0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicialización de Vistas
        tvEnfadado = findViewById(R.id.tvEnfadado);
        tvRelajado = findViewById(R.id.tvRelajado);
        tvFrustrado = findViewById(R.id.tvFrustrado);
        tvNervioso = findViewById(R.id.tvNervioso);
        tvTolerante = findViewById(R.id.tvTolerante);
        tvResultado = findViewById(R.id.tvResultado);
        imgEstado = findViewById(R.id.imgEstado);
        btnCapturar = findViewById(R.id.btnCapturar);

        // Listener del botón
        btnCapturar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                capturarEmociones();
            }
        });
    }

    private void capturarEmociones() {
        // 1. Generar valores aleatorios [0.0 - 1.0]
        Random random = new Random();

        double valEnfadado = random.nextDouble();
        double valRelajado = random.nextDouble();
        double valFrustrado = random.nextDouble();
        double valNervioso = random.nextDouble();
        double valTolerante = random.nextDouble();

        // 2. Mostrar los valores individuales en la UI
        tvEnfadado.setText("Enfadado: " + df.format(valEnfadado));
        tvRelajado.setText("Relajado: " + df.format(valRelajado));
        tvFrustrado.setText("Frustrado: " + df.format(valFrustrado));
        tvNervioso.setText("Nervioso: " + df.format(valNervioso));
        tvTolerante.setText("Tolerante: " + df.format(valTolerante));

        // 3. Calcular Promedio y Porcentaje
        double suma = valEnfadado + valRelajado + valFrustrado + valNervioso + valTolerante;
        double promedio = suma / 5.0;
        double porcentaje = promedio * 100; // Convertir a escala 0-100

        // 4. Determinar Estado Anímico
        String estadoTexto = "";

        if (porcentaje <= 30) {
            // Caso TRISTE (<= 30%)
            estadoTexto = "TRISTE";
            imgEstado.setImageResource(R.drawable.triste);

        } else if (porcentaje > 30 && porcentaje <= 60) {
            // Caso NEUTRO (30% - 60%]
            estadoTexto = "NEUTRO";
            imgEstado.setImageResource(R.drawable.neutro);

        } else {
            // Caso ALTERADO (> 60%)
            estadoTexto = "ALTERADO";
            imgEstado.setImageResource(R.drawable.alterado);
        }

        // 5. Mostrar Resultado Final
        String mensajeFinal = estadoTexto + " (" + df.format(porcentaje) + "%)";
        tvResultado.setText(mensajeFinal);

        // Feedback visual tipo Toast (opcional, pero buena práctica)
        Toast.makeText(this, "Estado detectado: " + estadoTexto, Toast.LENGTH_SHORT).show();
    }
}