package ca.brocku.gisrun;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.PopupMenu;

import com.mapbox.mapboxsdk.camera.CameraUpdateFactory;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.mapbox.mapboxsdk.Mapbox;
import com.mapbox.mapboxsdk.camera.CameraPosition;
import com.mapbox.mapboxsdk.geometry.LatLng;
import com.mapbox.mapboxsdk.maps.MapView;

public class MainActivity extends AppCompatActivity {

    private MapView mapView;
    private double zoomStep = 0.5;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Must run before the layout containing MapView is inflated

        Mapbox.getInstance(this);
        setContentView(R.layout.activity_main);

        ImageView menuButton = findViewById(R.id.dropdown_menu);
        menuButton.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, v, Gravity.END);
            popup.getMenuInflater().inflate(R.menu.options, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.accountView) {
                    // startActivity(new Intent(this, AccountActivity.class));
                    return true;
                } else if (id == R.id.previousRuns) {
                    // startActivity(new Intent(this, PreviousRunsActivity.class));
                    return true;
                } else if (id == R.id.about) {
                    // startActivity(new Intent(this, AboutActivity.class));
                    return true;
                }
                return false;
            });
            popup.show();
        });

        mapView = findViewById(R.id.mapView);
        mapView.onCreate(savedInstanceState);

        mapView.getMapAsync(map -> {
            map.setStyle("https://tiles.openfreemap.org/styles/liberty");
            map.setCameraPosition(new CameraPosition.Builder()
                    .target(new LatLng(43.1598, -79.2469)) // Downtown
                    .zoom(15.0)  // close enough to see street names
                    .build());
            // Zoom buttons
            findViewById(R.id.zoomInButton).setOnClickListener(v ->
                    map.animateCamera(CameraUpdateFactory.zoomBy(zoomStep)));

            findViewById(R.id.zoomOutButton).setOnClickListener(v ->
                    map.animateCamera(CameraUpdateFactory.zoomBy(-zoomStep)));
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        mapView.onStart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        mapView.onPause();
        super.onPause();
    }

    @Override
    protected void onStop() {
        mapView.onStop();
        super.onStop();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        mapView.onDestroy();
        super.onDestroy();
    }
}