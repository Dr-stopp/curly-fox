package ca.brocku.gisrun;

import android.os.Bundle;
import android.preference.PreferenceManager;
import androidx.appcompat.app.AppCompatActivity;
import android.Manifest;

import android.widget.ImageButton;
import android.widget.Toast;
import android.content.pm.PackageManager;
import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.MapTileProviderBasic;
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.util.MapTileIndex;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.TilesOverlay;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "ArcGIS_Debug";

    private static final int LOCATION_PERMISSION_REQUEST = 1001;

    // Web Mercator (EPSG:3857) full world bounds in meters
    private static final double ORIGIN_SHIFT = 20037508.342789244;

    private MapView mapView;
    private MyLocationNewOverlay myLocationOverlay;

//    private final OkHttpClient client = new OkHttpClient.Builder()
//            .protocols(Collections.singletonList(Protocol.HTTP_1_1))
//            .connectTimeout(30, TimeUnit.SECONDS)
//            .readTimeout(30, TimeUnit.SECONDS)
//            .writeTimeout(30, TimeUnit.SECONDS)
//            .build();

    private static final String EXPORT_IMAGE_URL =
            "https://ws.geoservices.lrc.gov.on.ca/arcgis5/rest/services/AerialImagery/GEO_Imagery_Data_Service_2023to2027/ImageServer/exportImage";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Required by osmdroid: set a User-Agent before inflating the MapView
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this));
        Configuration.getInstance().setUserAgentValue("OntarioAerialViewer/1.0 (com.example.test_arc)");

        setContentView(R.layout.activity_main);
        mapView = findViewById(R.id.mapView);
        ImageButton myLocation = findViewById(R.id.btnMyLocation);

        layeredMapSetup();
        locationOverlaySetup();

        myLocation.setOnClickListener(v -> {
            if (hasLocationPermission()) {
                GeoPoint myLoc = myLocationOverlay.getMyLocation();
                if (myLoc != null) {
                    mapView.getController().animateTo(myLoc, 17.0, 1000L);
                } else {
                    myLocationOverlay.enableFollowLocation();
                    Toast.makeText(this, "Acquiring GPS fix...", Toast.LENGTH_SHORT).show();
                }
            } else {
                requestLocationPermission();
            }
        });
    }

    private void layeredMapSetup() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);

        // Custom tile source that converts (Zoom, X, Y) into an ArcGIS exportImage bbox URL
        OnlineTileSourceBase ontarioAerialSource = new OnlineTileSourceBase(
                "OntarioAerial2023to2027",
                5,   // Min Zoom (Province-wide overview)
                20,  // Max Zoom (16 cm street-level detail)
                512, // Tile size in pixels (512x512 = fewer requests, sharper imagery)
                ".png",
                new String[]{EXPORT_IMAGE_URL}
        ) {
            @Override
            public String getTileURLString(long pMapTileIndex) {
                int zoom = MapTileIndex.getZoom(pMapTileIndex);
                int x = MapTileIndex.getX(pMapTileIndex);
                int y = MapTileIndex.getY(pMapTileIndex);

                // Calculate Web Mercator (3857) bounding box for this tile
                double numTiles = Math.pow(2.0, zoom);
                double tileWidthMeters = (2.0 * ORIGIN_SHIFT) / numTiles;

                double minX = -ORIGIN_SHIFT + (x * tileWidthMeters);
                double maxX = -ORIGIN_SHIFT + ((x + 1) * tileWidthMeters);
                double maxY = ORIGIN_SHIFT - (y * tileWidthMeters);
                double minY = ORIGIN_SHIFT - ((y + 1) * tileWidthMeters);

                String bbox = minX + "," + minY + "," + maxX + "," + maxY;

                return getBaseUrl()
                        + "?bbox=" + bbox
                        + "&bboxSR=3857"
                        + "&imageSR=3857"
                        + "&size=512,512"
                        + "&format=png32"
                        + "&f=image";
            }
        };

        MapTileProviderBasic aerialProvider = new MapTileProviderBasic(getApplicationContext(), ontarioAerialSource);
        TilesOverlay aerialOverlay = new TilesOverlay(aerialProvider, getApplicationContext());
        aerialOverlay.setLoadingBackgroundColor(Color.TRANSPARENT);
        aerialOverlay.setLoadingLineColor(Color.TRANSPARENT);

        mapView.getOverlays().add(aerialOverlay);

        // Start centered on St. Catharines / Niagara at zoom level 15
        mapView.getController().setZoom(15.0);
        mapView.getController().setCenter(new GeoPoint(43.1550, -79.2425));
    }

    private void locationOverlaySetup() {
        myLocationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(this), mapView);
        myLocationOverlay.enableMyLocation();
        mapView.getOverlays().add(myLocationOverlay);

        if (!hasLocationPermission()) {
            requestLocationPermission();
        }
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                LOCATION_PERMISSION_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            myLocationOverlay.enableMyLocation();
            myLocationOverlay.enableFollowLocation();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }
}
