package iesmm.pmdm.bombapp;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etNumero;
    private Button btnStart;
    private static final String FILE_NAME = "historial_bomba.txt";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Layout proporcionado: activity_main.xml

        etNumero = findViewById(R.id.numero);
        btnStart = findViewById(R.id.button);

        Toast.makeText(this, "Introduce el número máximo de segundos", Toast.LENGTH_SHORT).show();

        btnStart.setOnClickListener(v -> {
            String input = etNumero.getText().toString();

            if (input.isEmpty()) {
                etNumero.setError("Debes introducir un número");
                return;
            }

            int seconds = Integer.parseInt(input);
            if (seconds < 1) {
                etNumero.setError("El tiempo mínimo es 1 segundo");
                return;
            }

            saveToInternalStorage(seconds);

            Intent intent = new Intent(MainActivity.this, MainActivity2.class);
            intent.putExtra("SECONDS_KEY", seconds);
            startActivity(intent);
        });
    }

    private void saveToInternalStorage(int seconds) {
        String timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        String dataToSave = "Inicio: " + timeStamp + " - Segundos: " + seconds + "";

        try (FileOutputStream fos = openFileOutput(FILE_NAME, Context.MODE_APPEND)) {
            fos.write(dataToSave.getBytes());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}