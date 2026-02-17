package iesmm.pmdm.notasapp;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Cargar Fragmento inicial
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new ListaFragment())
                    .commit();
        }
    }

    // --- Menú ---
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_nueva) {
            navegarADetalle(null); // Crear nueva
            return true;
        } else if (id == R.id.action_eliminar_todas) {
            mostrarDialogoEliminar();
            return true;
        } else if (id == R.id.action_acerca_de) {
            Toast.makeText(this, "NotasApp Java - v1.0", Toast.LENGTH_LONG).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // --- Navegación ---
    public void navegarADetalle(Nota nota) {
        DetalleFragment fragment = DetalleFragment.newInstance(nota);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null) // Permite volver atrás
                .commit();
    }

    private void mostrarDialogoEliminar() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar todas")
                .setMessage("¿Estás seguro de que deseas borrar todo?")
                .setPositiveButton("Sí", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Guardar lista vacía
                        FileHelper.guardarNotas(MainActivity.this, new ArrayList<>());

                        // Refrescar lista si es visible
                        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
                        if (currentFragment instanceof ListaFragment) {
                            ((ListaFragment) currentFragment).cargarDatos();
                        }
                        Toast.makeText(MainActivity.this, "Notas eliminadas", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }
}