package iesmm.pmdm.notasapp;

import android.content.Context;
import android.util.Log;
import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class FileHelper {
    private static final String FILE_NAME = "notas.csv";
    private static final String HEADER = "id;titulo;contenido;prioridad;fechaCreacion";

    public static void guardarNotas(Context context, List<Nota> notas) {
        FileOutputStream fos = null;
        try {
            fos = context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE);
            fos.write((HEADER + "\n").getBytes());

            for (Nota nota : notas) {
                fos.write((nota.toCSV() + "\n").getBytes());
            }
            Log.i("NotasApp", "Notas guardadas correctamente. Total: " + notas.size());
        } catch (Exception e) {
            Log.e("NotasApp", "Error al guardar notas: " + e.getMessage());
        } finally {
            try { if (fos != null) fos.close(); } catch (Exception e) { e.printStackTrace(); }
        }
    }

    public static List<Nota> cargarNotas(Context context) {
        List<Nota> lista = new ArrayList<>();
        try {
            // Verificar si existe el archivo (simple try-catch al abrirlo)
            InputStreamReader isr = new InputStreamReader(context.openFileInput(FILE_NAME));
            BufferedReader reader = new BufferedReader(isr);

            String line = reader.readLine(); // Leer cabecera y ignorarla

            while ((line = reader.readLine()) != null) {
                try {
                    Nota nota = Nota.fromCSV(line);
                    if (nota != null) {
                        lista.add(nota);
                    }
                } catch (Exception e) {
                    Log.e("NotasApp", "Error parseando línea: " + line);
                }
            }
            reader.close();
            Log.i("NotasApp", "Notas cargadas. Total: " + lista.size());
        } catch (Exception e) {
            Log.e("NotasApp", "Error leyendo fichero (o no existe aún): " + e.getMessage());
        }
        return lista;
    }
}
