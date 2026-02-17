package iesmm.pmdm.pmdm_t4_agenda;

import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ContactoAdapter adapter;
    private ArrayList<Contacto> listaContactos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Inicializar el RecyclerView
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 2. Cargar los contactos desde el archivo CSV
        cargarContactosDesdeCSV();

        Collections.sort(listaContactos, new Comparator<Contacto>() {
            @Override
            public int compare(Contacto c1, Contacto c2) {
                return c1.getNombre().compareToIgnoreCase(c2.getNombre());
            }
        });

        // 4. Configurar y asignar el Adaptador
        adapter = new ContactoAdapter(listaContactos, this);
        recyclerView.setAdapter(adapter);
    }

    private void cargarContactosDesdeCSV() {
        try {
            // El archivo contactos.csv debe estar en la carpeta src/main/assets
            InputStream is = getAssets().open("contactos.csv");
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            String linea;

            while ((linea = reader.readLine()) != null) {
                // Suponiendo formato: Nombre;Telefono;Email
                String[] partes = linea.split(";");
                if (partes.length >= 3) {
                    listaContactos.add(new Contacto(partes[0], partes[1], partes[2]));
                }
            }
            reader.close();
        } catch (IOException e) {
            // Tratamiento de control de errores (Cuadro de diálogo informativo)
            mostrarError("Error crítico", "No se ha podido recuperar el fichero contactos.csv de la memoria secundaria.");
        }
    }

    private void mostrarError(String titulo, String mensaje) {
        new AlertDialog.Builder(this)
                .setTitle(titulo)
                .setMessage(mensaje)
                .setPositiveButton("Aceptar", null)
                .show();
    }
}