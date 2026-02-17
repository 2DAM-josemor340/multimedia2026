package iesmm.pmdm.preciosapp;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Componentes UI
    private TextView tvCount, tvMax, tvMin, tvAvg, tvResults;
    private EditText etInput;
    private Button btnSearch, btnFilter;

    // Datos
    private List<Product> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Inicializar Vistas
        initViews();

        // 2. Cargar Datos (Multilenguaje desde resources)
        loadCatalogData();

        // 3. Calcular y Mostrar Estadísticas
        calculateAndShowStats();

        // 4. Configurar Listeners
        setupListeners();
    }

    private void initViews() {
        tvCount = findViewById(R.id.tvCount);
        tvMax = findViewById(R.id.tvMax);
        tvMin = findViewById(R.id.tvMin);
        tvAvg = findViewById(R.id.tvAvg);
        tvResults = findViewById(R.id.tvResults);
        etInput = findViewById(R.id.etInput);
        btnSearch = findViewById(R.id.btnSearch);
        btnFilter = findViewById(R.id.btnFilter);
    }

    private void loadCatalogData() {
        productList = new ArrayList<>();

        // Obtenemos los arrays definidos en strings.xml (se adaptan al idioma auto.)
        String[] names = getResources().getStringArray(R.array.product_names);
        String[] pricesStr = getResources().getStringArray(R.array.product_prices);

        Log.i("PreciosApp", "--- CATALOG LOAD START ---");

        for (int i = 0; i < names.length; i++) {
            try {
                double price = Double.parseDouble(pricesStr[i]);
                Product p = new Product(names[i], price);
                productList.add(p);

                // REQUISITO: Mostrar en Log con formato específico
                Log.d("PreciosApp", "Producto: " + p.getName() + " Precio: " + p.getPrice() + "€");

            } catch (NumberFormatException e) {
                Log.e("PreciosApp", "Error parsing price for: " + names[i]);
            }
        }
        Log.i("PreciosApp", "--- CATALOG LOAD END ---");
    }

    private void calculateAndShowStats() {
        if (productList.isEmpty()) return;

        double max = Double.MIN_VALUE;
        double min = Double.MAX_VALUE;
        double sum = 0;
        Product pMax = null;
        Product pMin = null;

        for (Product p : productList) {
            if (p.getPrice() > max) {
                max = p.getPrice();
                pMax = p;
            }
            if (p.getPrice() < min) {
                min = p.getPrice();
                pMin = p;
            }
            sum += p.getPrice();
        }

        double avg = sum / productList.size();

        // Actualizar UI
        tvCount.setText(String.valueOf(productList.size()));

        if (pMax != null) {
            tvMax.setText(pMax.getName() + " (" + pMax.getPrice() + "€)");
        }
        if (pMin != null) {
            tvMin.setText(pMin.getName() + " (" + pMin.getPrice() + "€)");
        }

        tvAvg.setText(String.format("%.2f €", avg));
    }

    private void setupListeners() {
        // Botón Buscar (Search)
        btnSearch.setOnClickListener(v -> {
            String query = etInput.getText().toString().trim();

            if (query.isEmpty()) {
                etInput.setError(getString(R.string.err_empty));
                return;
            }

            boolean found = false;
            StringBuilder sb = new StringBuilder();

            for (Product p : productList) {
                // Búsqueda insensible a mayúsculas/minúsculas
                if (p.getName().equalsIgnoreCase(query)) {
                    sb.append(getString(R.string.msg_found)).append("\n");
                    sb.append(p.toString()).append("\n");
                    found = true;
                    break; // Asumimos que paramos al encontrar el primero exacto
                }
            }

            if (!found) {
                sb.append(getString(R.string.msg_not_found)).append(": ").append(query);
            }

            tvResults.setText(sb.toString());
        });

        // Botón Filtrar (Filter)
        btnFilter.setOnClickListener(v -> {
            String input = etInput.getText().toString().trim();

            if (input.isEmpty()) {
                etInput.setError(getString(R.string.err_empty));
                return;
            }

            try {
                double limitPrice = Double.parseDouble(input);
                StringBuilder sb = new StringBuilder();
                sb.append(getString(R.string.msg_filtered)).append(" ").append(limitPrice).append("€:\n\n");

                int count = 0;
                for (Product p : productList) {
                    if (p.getPrice() <= limitPrice) {
                        sb.append(p.toString()).append("\n");
                        count++;
                    }
                }

                if (count == 0) {
                    sb.append(getString(R.string.msg_not_found));
                }

                tvResults.setText(sb.toString());

            } catch (NumberFormatException e) {
                etInput.setError(getString(R.string.err_format));
                Toast.makeText(this, getString(R.string.err_format), Toast.LENGTH_SHORT).show();
            }
        });
    }
}