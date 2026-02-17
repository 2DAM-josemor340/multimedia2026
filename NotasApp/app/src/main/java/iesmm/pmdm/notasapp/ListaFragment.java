package iesmm.pmdm.notasapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ListaFragment extends Fragment {

    private RecyclerView recyclerView;
    private NotasAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lista, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarDatos();
    }

    public void cargarDatos() {
        List<Nota> notas = FileHelper.cargarNotas(getContext());
        adapter = new NotasAdapter(notas, new NotasAdapter.OnNotaClickListener() {
            @Override
            public void onNotaClick(Nota nota) {
                // Navegar al detalle pasando la nota seleccionada
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navegarADetalle(nota);
                }
            }
        });
        recyclerView.setAdapter(adapter);
    }
}
