package iesmm.pmdm.notasapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotasAdapter extends RecyclerView.Adapter<NotasAdapter.NotaViewHolder> {

    private List<Nota> notas;
    private final OnNotaClickListener listener;

    // Interfaz para manejar el click en la nota
    public interface OnNotaClickListener {
        void onNotaClick(Nota nota);
    }

    public NotasAdapter(List<Nota> notas, OnNotaClickListener listener) {
        this.notas = notas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NotaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflamos el diseño de la tarjeta (item_nota.xml)
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_nota, parent, false);
        return new NotaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotaViewHolder holder, int position) {
        Nota nota = notas.get(position);
        holder.bind(nota, listener);
    }

    @Override
    public int getItemCount() {
        return notas.size();
    }

    public void actualizarLista(List<Nota> nuevasNotas) {
        this.notas = nuevasNotas;
        notifyDataSetChanged();
    }

    // Clase interna ViewHolder
    static class NotaViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvFecha, tvEtiquetaPrioridad;
        View viewBarraColor;

        public NotaViewHolder(@NonNull View itemView) {
            super(itemView);
            // Vinculamos con los IDs del XML item_nota.xml
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvEtiquetaPrioridad = itemView.findViewById(R.id.tvEtiquetaPrioridad);
            viewBarraColor = itemView.findViewById(R.id.viewBarraColor);
        }

        public void bind(final Nota nota, final OnNotaClickListener listener) {
            Context context = itemView.getContext();

            // 1. Asignar Título
            tvTitulo.setText(nota.getTitulo());

            // 2. Formatear y asignar Fecha
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            tvFecha.setText(sdf.format(new Date(nota.getFechaCreacion())));

            // 3. Configurar Prioridad (Texto y Color)
            // Capitalizamos la primera letra (ej: "ALTA" -> "Alta")
            String nombrePrioridad = nota.getPrioridad().name();
            String textoFormateado = nombrePrioridad.substring(0, 1).toUpperCase() +
                    nombrePrioridad.substring(1).toLowerCase();
            tvEtiquetaPrioridad.setText(textoFormateado);

            // Determinar color según la prioridad
            int colorRes;
            switch (nota.getPrioridad()) {
                case ALTA:
                    colorRes = R.color.prio_alta; // Rojo (Definido en colors.xml)
                    break;
                case MEDIA:
                    colorRes = R.color.prio_media; // Naranja
                    break;
                default:
                    colorRes = R.color.prio_baja; // Verde
                    break;
            }

            int colorReal = ContextCompat.getColor(context, colorRes);

            // Aplicar color a la barra lateral
            viewBarraColor.setBackgroundColor(colorReal);

            // Aplicar color de fondo a la etiqueta (texto blanco se define en el XML)
            tvEtiquetaPrioridad.setBackgroundColor(colorReal);

            // 4. Click Listener
            itemView.setOnClickListener(v -> listener.onNotaClick(nota));
        }
    }
}