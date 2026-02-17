package iesmm.pmdm.wordsapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // Variables para los componentes de la interfaz
    private EditText etUser;
    private EditText etPass;
    private Button btnSign;

    // Contador de intentos de inicio de sesión (Requisito: 3 intentos)
    private int attempts = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Inicializar el fichero 'words.csv' en memoria interna
        // (Copia desde assets si es la primera vez que se abre la app)
        FileUtils.initializeFile(this);

        // 2. Vincular las vistas con los IDs definidos en tu activity_main.xml
        etUser = findViewById(R.id.username);
        etPass = findViewById(R.id.password);
        btnSign = findViewById(R.id.button);

        // 3. Configurar el listener del botón "Sign in"
        btnSign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });
    }

    private void attemptLogin() {
        // Obtener los textos de los campos y quitar espacios en blanco
        String user = etUser.getText().toString().trim();
        String pass = etPass.getText().toString().trim();

        // VALIDACIÓN 1: Campos vacíos
        if (user.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, getString(R.string.err_empty_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        // VALIDACIÓN 2: Comprobar credenciales en el fichero
        // Llama al método estático de la clase auxiliar FileUtils
        String[] words = FileUtils.validateUser(this, user, pass);

        if (words != null) {
            // --- ÉXITO: Usuario encontrado y contraseña correcta ---

            // Crear el Intent para ir a la Actividad 2 (Dashboard)
            Intent intent = new Intent(MainActivity.this, DashboardActivity.class);

            // Pasar los datos necesarios a la siguiente pantalla
            intent.putExtra("USER_KEY", user);      // Pasamos el nombre de usuario
            intent.putExtra("WORDS_KEY", words);    // Pasamos el array de palabras recuperado del CSV

            // Iniciar la actividad
            startActivity(intent);

            // Cerrar Login para que el usuario no pueda volver atrás pulsando 'Back'
            finish();

        } else {
            // --- ERROR: Credenciales incorrectas ---

            attempts--; // Restar un intento

            if (attempts > 0) {
                // Aún quedan intentos: Mostrar mensaje y limpiar contraseña
                String msg = getString(R.string.err_login_failed, attempts);
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                etPass.setText("");

            } else {
                // Se acabaron los intentos: Bloquear el botón
                btnSign.setEnabled(false);
                Toast.makeText(this, getString(R.string.err_login_blocked), Toast.LENGTH_LONG).show();
            }
        }
    }
}