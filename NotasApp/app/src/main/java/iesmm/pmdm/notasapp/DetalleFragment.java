package iesmm.pmdm.notasapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
public class DetalleFragment extends Fragment {

    private EditText etTitulo, etContenido;
    private Spinner spinner;
    private Button btnGuardar, btnEliminar;
    private TextView tvFechaCreacion;

    private Nota notaActual; // Objeto nota: null si es nueva, con datos si es edición

    // Método estático para instanciar el fragmento con argumentos
    public static DetalleFragment newInstance(Nota nota) {
        DetalleFragment fragment = new DetalleFragment();
        Bundle args = new Bundle();
        if (nota != null) {
            args.putSerializable("NOTA_KEY", nota);
        }
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            notaActual = (Nota) getArguments().getSerializable("NOTA_KEY");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflamos el layout fragment_crear_nota.xml
        View view = inflater.inflate(R.layout.fragment_crear_nota, container, false);

        // Referencias a los componentes visuales
        etTitulo = view.findViewById(R.id.etTitulo);
        etContenido = view.findViewById(R.id.etContenido);
        spinner = view.findViewById(R.id.spinnerPrioridad);
        btnGuardar = view.findViewById(R.id.btnGuardar);
        btnEliminar = view.findViewById(R.id.btnEliminar); // Botón rojo
        tvFechaCreacion = view.findViewById(R.id.tvFechaCreacion);

        // Configurar el Spinner con los valores del Enum Prioridad
        spinner.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                Prioridad.values()));

        // --- LÓGICA DE VISUALIZACIÓN ---
        if (notaActual != null) {
            // MODO EDICIÓN: Rellenar campos
            etTitulo.setText(notaActual.getTitulo());
            etContenido.setText(notaActual.getContenido());
            spinner.setSelection(notaActual.getPrioridad().ordinal());

            // Mostrar fecha de creación
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            tvFechaCreacion.setText("Creada: " + sdf.format(new Date(notaActual.getFechaCreacion())));
            tvFechaCreacion.setVisibility(View.VISIBLE);

            // MOSTRAR botón Eliminar
            btnEliminar.setVisibility(View.VISIBLE);
            btnEliminar.setOnClickListener(v -> eliminarNota());

        } else {
            // MODO CREACIÓN: Campos vacíos
            tvFechaCreacion.setVisibility(View.GONE); // Ocultar fecha
            btnEliminar.setVisibility(View.GONE);     // OCULTAR botón Eliminar
        }

        // Listener para Guardar
        btnGuardar.setOnClickListener(v -> guardarNota());

        return view;
    }

    private void guardarNota() {
        String titulo = etTitulo.getText().toString().trim();
        String contenido = etContenido.getText().toString().trim();

        // Validación básica
        if (titulo.isEmpty() || contenido.isEmpty()) {
            Toast.makeText(getContext(), "El título y contenido son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        Prioridad prioridad = (Prioridad) spinner.getSelectedItem();

        // Si es edición mantenemos el ID y fecha, si es nueva generamos nuevos
        String id = (notaActual != null) ? notaActual.getId() : String.valueOf(System.currentTimeMillis());
        long fecha = (notaActual != null) ? notaActual.getFechaCreacion() : System.currentTimeMillis();

        Nota nuevaNota = new Nota(id, titulo, contenido, prioridad, fecha);

        // Proceso de guardado en fichero
        List<Nota> listaNotas = FileHelper.cargarNotas(requireContext());
        List<Nota> listaActualizada = new ArrayList<>();

        // Si estamos editando, excluimos la versión vieja de la lista
        for (Nota n : listaNotas) {
            if (!n.getId().equals(id)) {
                listaActualizada.add(n);
            }
        }

        // Añadimos la nueva/editada al principio o final
        listaActualizada.add(0, nuevaNota); // Añadir al principio para que salga arriba

        // Guardar en disco
        FileHelper.guardarNotas(requireContext(), listaActualizada);

        Toast.makeText(getContext(), "Nota guardada", Toast.LENGTH_SHORT).show();

        // Volver atrás
        if (getParentFragmentManager() != null) {
            getParentFragmentManager().popBackStack();
        }
    }

    private void eliminarNota() {
        if (notaActual == null) return;

        // Cargar lista y filtrar la nota actual
        List<Nota> listaNotas = FileHelper.cargarNotas(requireContext());
        List<Nota> listaSinNota = new ArrayList<>();

        for (Nota n : listaNotas) {
            if (!n.getId().equals(notaActual.getId())) {
                listaSinNota.add(n);
            }
        }

        // Guardar la nueva lista
        FileHelper.guardarNotas(requireContext(), listaSinNota);

        Toast.makeText(getContext(), "Nota eliminada", Toast.LENGTH_SHORT).show();

        // Volver atrás
        if (getParentFragmentManager() != null) {
            getParentFragmentManager().popBackStack();
        }
    }
}