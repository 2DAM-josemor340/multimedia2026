package iesmm.pmdm.wordsapp;

import android.content.Context;
import android.util.Log;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;

public class FileUtils {
    private static final String FILE_NAME = "words.csv";

    // Copia el fichero desde assets a memoria interna si no existe
    public static void initializeFile(Context context) {
        File file = new File(context.getFilesDir(), FILE_NAME);
        if (!file.exists()) {
            try {
                InputStream in = context.getAssets().open(FILE_NAME);
                OutputStream out = new FileOutputStream(file);

                byte[] buffer = new byte[1024];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
                in.close();
                out.flush();
                out.close();
                Log.d("WordsApp", "Fichero copiado a memoria interna correctamente.");
            } catch (IOException e) {
                Log.e("WordsApp", "Error al copiar fichero desde assets: " + e.getMessage());
            }
        }
    }

    // Busca usuario y devuelve sus palabras o null si falla
    // Formato esperado: usuario:password@palabra1,palabra2...
    public static String[] validateUser(Context context, String userInput, String passInput) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(context.openFileInput(FILE_NAME)))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Separamos credenciales de palabras usando '@'
                // Parte 0: usuario:password
                // Parte 1: palabra1,palabra2...
                String[] mainParts = line.split("@");

                if (mainParts.length >= 2) {
                    String credentialsPart = mainParts[0];
                    String wordsPart = mainParts[1];

                    // Separamos usuario y contraseña usando ':'
                    String[] creds = credentialsPart.split(":");

                    if (creds.length >= 2) {
                        String fileUser = creds[0].trim();
                        String filePass = creds[1].trim();

                        // Comprobación de credenciales
                        if (fileUser.equals(userInput) && filePass.equals(passInput)) {
                            // Retornamos las palabras separadas por coma
                            return wordsPart.split(",");
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e("WordsApp", "Error leyendo fichero: " + e.getMessage());
        }
        return null; // Usuario no encontrado o error
    }
}
