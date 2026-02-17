package iesmm.pmdm.wordsapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvTitle, tvTotal, tvVowels, tvLongest, tvResults;
    private EditText etSearch;
    private Button btnSearch, btnMatches;

    private String username;
    private List<String> wordList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // 1. Vincular Vistas
        tvTitle = findViewById(R.id.tvTitle);
        tvTotal = findViewById(R.id.tvTotal);
        tvVowels = findViewById(R.id.tvVowels);
        tvLongest = findViewById(R.id.tvLongest);
        tvResults = findViewById(R.id.tvResults);
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnMatches = findViewById(R.id.btnMatches);

        // 2. Recuperar datos del Intent (enviados desde MainActivity)
        username = getIntent().getStringExtra("USER_KEY");
        String[] receivedArray = getIntent().getStringArrayExtra("WORDS_KEY");

        // Convertir Array a Lista para facilitar manejo
        if (receivedArray != null) {
            wordList = Arrays.asList(receivedArray);
        } else {
            wordList = new ArrayList<>();
        }

        // 3. Calcular y mostrar estadísticas iniciales
        calculateStatistics();

        // 4. Configurar botones
        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performSearch(true); // true = búsqueda exacta
            }
        });

        btnMatches.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performSearch(false); // false = coincidencias (matches)
            }
        });
    }

    private void calculateStatistics() {
        // Título
        tvTitle.setText(getString(R.string.stats_title, username));

        // A. Total palabras
        tvTotal.setText(getString(R.string.lbl_total, wordList.size()));

        // B. Palabras que acaban en vocal (incluyendo acentos)
        int vowelCount = 0;
        for (String word : wordList) {
            // Regex: termina en a,e,i,o,u (mayus o minus) o acentuadas
            if (word.matches("(?i).*[aeiouáéíóú]$")) {
                vowelCount++;
            }
        }
        tvVowels.setText(getString(R.string.lbl_vowels, vowelCount));

        // C. Palabra(s) más larga(s)
        int maxLength = 0;
        for (String word : wordList) {
            if (word.length() > maxLength) {
                maxLength = word.length();
            }
        }

        StringBuilder longestWords = new StringBuilder();
        for (String word : wordList) {
            if (word.length() == maxLength) {
                if (longestWords.length() > 0) longestWords.append(", ");
                longestWords.append(word);
            }
        }
        tvLongest.setText(getString(R.string.lbl_longest, longestWords.toString()));
    }

    private void performSearch(boolean isExactSearch) {
        String query = etSearch.getText().toString().trim();

        if (query.isEmpty()) {
            Toast.makeText(this, "Please enter a word", Toast.LENGTH_SHORT).show();
            return;
        }

        // Guardar persistencia (Requisito del ejercicio)
        saveSearchToPreferences(query);

        if (isExactSearch) {
            // --- BÚSQUEDA EXACTA ("Search word") ---
            boolean found = false;
            for (String word : wordList) {
                if (word.equalsIgnoreCase(query)) {
                    found = true;
                    break;
                }
            }
            if (found) {
                tvResults.setText(getString(R.string.msg_found) + " (" + query + ")");
            } else {
                tvResults.setText(getString(R.string.msg_not_found));
            }

        } else {
            // --- COINCIDENCIAS ("Matches") ---
            StringBuilder matches = new StringBuilder();
            for (String word : wordList) {
                // Contiene el texto (case insensitive)
                if (word.toLowerCase().contains(query.toLowerCase())) {
                    if (matches.length() > 0) matches.append("\n");
                    matches.append(word);
                }
            }

            if (matches.length() > 0) {
                tvResults.setText(matches.toString());
            } else {
                tvResults.setText(getString(R.string.msg_not_found));
            }
        }
    }

    // Guardar en SharedPreferences: Usuario, Fecha/Hora, Palabra buscada
    private void saveSearchToPreferences(String query) {
        SharedPreferences prefs = getSharedPreferences("WordsAppPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        String timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        editor.putString("last_user", username);
        editor.putString("last_search_word", query);
        editor.putString("last_search_time", timeStamp);

        editor.apply(); // Guardar asíncronamente
    }
}