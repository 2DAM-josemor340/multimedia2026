package iesmm.pmdm.pmdm_t4_users;

import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private User currentUser;
    private ArrayList<User> allUsers;
    private TextView tvUserInfo, tvUserEmail, tvUserPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // 1. Inicializar vistas del layout
        tvUserInfo = findViewById(R.id.tvUserInfo);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvUserPhone = findViewById(R.id.tvUserPhone);

        // 2. Recuperar los datos enviados desde el Login
        currentUser = (User) getIntent().getSerializableExtra("user");
        allUsers = (ArrayList<User>) getIntent().getSerializableExtra("allUsers");

        // 3. Mostrar la información del usuario logueado en la parte superior
        if (currentUser != null) {
            tvUserInfo.setText("Usuario: " + currentUser.name);
            tvUserEmail.setText("Email: " + currentUser.email);
            tvUserPhone.setText("Teléfono: " + currentUser.phone);
        }

        // 4. Cargar el fragmento del mapa
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Geocoder para convertir direcciones de texto (ej: "olivares") a Lat/Lng
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());

        if (allUsers != null) {
            for (User user : allUsers) {
                try {
                    // Concatenamos ", Sevilla, Spain" para ayudar al Geocoder a ser más preciso
                    List<Address> addresses = geocoder.getFromLocationName(user.address + ", Sevilla, Spain", 1);

                    if (addresses != null && !addresses.isEmpty()) {
                        Address addressFound = addresses.get(0);
                        LatLng position = new LatLng(addressFound.getLatitude(), addressFound.getLongitude());

                        // Caso A: Es el usuario logueado actualmente
                        if (user.email.equals(currentUser.email)) {
                            mMap.addMarker(new MarkerOptions()
                                    .position(position)
                                    .title(user.name)
                                    .snippet("Email: " + user.email + " | Tel: " + user.phone));

                            // Centrar cámara en el usuario logueado
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 12));
                        }
                        // Caso B: Son el resto de usuarios
                        else {
                            mMap.addMarker(new MarkerOptions()
                                    .position(position)
                                    .title(user.name));
                        }
                    }
                } catch (IOException e) {
                    showErrorDialog("Error al localizar a " + user.name + ": " + e.getMessage());
                }
            }
        }
    }

    private void showErrorDialog(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Error de Geocodificación")
                .setMessage(message)
                .setPositiveButton("Aceptar", null)
                .show();
    }
}