package iesmm.pmdm.pmdm_t4_users;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    // Usamos ArrayList directamente para que sea compatible con el Intent
    private ArrayList<User> userList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Referencias a los componentes del XML
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        // Cargar los datos nada más abrir la app
        loadUsersFromAssets();

        btnLogin.setOnClickListener(v -> {
            String emailInput = etEmail.getText().toString().trim();
            String passInput = etPassword.getText().toString().trim();

            // Validar que no estén vacíos
            if (emailInput.isEmpty() || passInput.isEmpty()) {
                Snackbar.make(v, "Rellena todos los campos", Snackbar.LENGTH_SHORT).show();
                return;
            }

            User authenticatedUser = checkLogin(emailInput, passInput);

            if (authenticatedUser != null) {
                // Ir a la pantalla del Mapa
                Intent intent = new Intent(LoginActivity.this, MapActivity.class);
                intent.putExtra("user", authenticatedUser);
                intent.putExtra("allUsers", userList);
                startActivity(intent);
            } else {
                // Snackbar si falla el login (según enunciado)
                Snackbar.make(v, "Acceso Incorrecto", Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void loadUsersFromAssets() {
        try {
            InputStream is = getAssets().open("users.csv");
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            String line;
            while ((line = reader.readLine()) != null) {
                // Separamos por punto y coma (;)
                String[] data = line.split(";");
                if (data.length >= 5) {
                    userList.add(new User(data));
                }
            }
            reader.close();
        } catch (IOException e) {
            showErrorDialog("No se pudo cargar el archivo users.csv");
        }
    }

    private User checkLogin(String email, String pass) {
        for (User u : userList) {
            if (u.email.equalsIgnoreCase(email) && u.password.equals(pass)) {
                return u;
            }
        }
        return null;
    }

    private void showErrorDialog(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Error de Datos")
                .setMessage(message)
                .setPositiveButton("Aceptar", null)
                .show();
    }
}