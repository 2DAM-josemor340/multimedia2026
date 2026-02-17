package iesmm.pmdm.pmdm_t4_agenda;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ContactoAdapter extends RecyclerView.Adapter<ContactoAdapter.ViewHolder> {

    private List<Contacto> lista;
    private Context context;

    public ContactoAdapter(List<Contacto> lista, Context context) {
        this.lista = lista;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflamos el layout de la tarjeta del contacto
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contacto, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Contacto c = lista.get(position);

        // CORRECCIÓN: Usar getters en lugar de acceso directo a variables
        holder.name.setText(c.getNombre());
        holder.phone.setText(c.getTelefono());

        // Asignamos el icono anónimo (requisito del enunciado)
        holder.icon.setImageResource(android.R.drawable.ic_menu_report_image);

        // Configuración del diálogo al pulsar el contacto
        holder.itemView.setOnClickListener(v -> {
            String[] opciones = {"Llamar", "WhatsApp", "Cancelar"};
            new AlertDialog.Builder(context)
                    .setTitle("Acciones para: " + c.getNombre())
                    .setItems(opciones, (dialog, which) -> {
                        if (which == 0) { // Llamar
                            Intent i = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + c.getTelefono()));
                            context.startActivity(i);
                        } else if (which == 1) { // WhatsApp
                            try {
                                // Formato: https://faq.whatsapp.com/general/chats/how-to-use-click-to-chat
                                String url = "https://api.whatsapp.com/send?phone=" + c.getTelefono();
                                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                                context.startActivity(i);
                            } catch (Exception e) {
                                // Control de errores si no hay app para manejar el link
                                Toast.makeText(context, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }).show();
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, phone;
        ImageView icon; // Añadido para el icono anónimo

        public ViewHolder(View v) {
            super(v);
            name = v.findViewById(R.id.txtName);
            phone = v.findViewById(R.id.txtPhone);
            icon = v.findViewById(R.id.imgProfile); // Asegúrate de tener este ID en item_contacto.xml
        }
    }
}