package lala.margaryan.alians;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MapActivity extends AppCompatActivity {

    TextView tvQueryResult, tvUserLocation;
    TextView tvNearestName, tvNearestDistance, tvNearestStatus, tvNearestConfidence;
    TextView tvPlace1Name, tvPlace1Info, tvPlace2Name, tvPlace2Info, tvPlace3Name, tvPlace3Info;

    Button btnOpenNearestDetails, btnOpenPlace1, btnOpenPlace2, btnOpenPlace3;
    Button btnOpenNearestYandex, btnOpenMyLocationYandex, btnRouteToNearest;

    FusedLocationProviderClient fusedLocationClient;
    Location currentUserLocation;

    String query = "";
    List<Place> places = new ArrayList<>();
    Place nearestPlace;

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    getUserLocation();
                } else {
                    tvUserLocation.setText("Տեղորոշումը մերժված է");
                    loadDataWithoutLocation();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LocaleHelper.setLocale(this, LocaleHelper.getSavedLanguage(this));

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        tvQueryResult = findViewById(R.id.tvQueryResult);
        tvUserLocation = findViewById(R.id.tvUserLocation);

        tvNearestName = findViewById(R.id.tvNearestName);
        tvNearestDistance = findViewById(R.id.tvNearestDistance);
        tvNearestStatus = findViewById(R.id.tvNearestStatus);
        tvNearestConfidence = findViewById(R.id.tvNearestConfidence);

        tvPlace1Name = findViewById(R.id.tvPlace1Name);
        tvPlace1Info = findViewById(R.id.tvPlace1Info);
        tvPlace2Name = findViewById(R.id.tvPlace2Name);
        tvPlace2Info = findViewById(R.id.tvPlace2Info);
        tvPlace3Name = findViewById(R.id.tvPlace3Name);
        tvPlace3Info = findViewById(R.id.tvPlace3Info);

        btnOpenNearestDetails = findViewById(R.id.btnOpenNearestDetails);
        btnOpenPlace1 = findViewById(R.id.btnOpenPlace1);
        btnOpenPlace2 = findViewById(R.id.btnOpenPlace2);
        btnOpenPlace3 = findViewById(R.id.btnOpenPlace3);

        btnOpenNearestYandex = findViewById(R.id.btnOpenNearestYandex);
        btnOpenMyLocationYandex = findViewById(R.id.btnOpenMyLocationYandex);
        btnRouteToNearest = findViewById(R.id.btnRouteToNearest);

        query = getIntent().getStringExtra("query");
        if (query == null || query.trim().isEmpty()) {
            query = "mall";
        }

        tvQueryResult.setText("Որոնվում է՝ " + query);

        askLocation();

        btnOpenNearestDetails.setOnClickListener(v -> {
            if (nearestPlace != null) openDetails(nearestPlace);
        });

        btnOpenPlace1.setOnClickListener(v -> {
            if (places.size() > 0) openPlaceInYandex(places.get(0));
        });

        btnOpenPlace2.setOnClickListener(v -> {
            if (places.size() > 1) openPlaceInYandex(places.get(1));
        });

        btnOpenPlace3.setOnClickListener(v -> {
            if (places.size() > 2) openPlaceInYandex(places.get(2));
        });

        btnOpenNearestYandex.setOnClickListener(v -> {
            if (nearestPlace != null) {
                openPlaceInYandex(nearestPlace);
            } else {
                openSearchInYandex(query);
            }
        });

        btnOpenMyLocationYandex.setOnClickListener(v -> {
            if (currentUserLocation != null) {
                openMyLocationInYandex(currentUserLocation);
            } else {
                Toast.makeText(this, "Քո տեղադրությունը դեռ պատրաստ չէ", Toast.LENGTH_SHORT).show();
            }
        });

        btnRouteToNearest.setOnClickListener(v -> {
            if (currentUserLocation != null && nearestPlace != null) {
                openRouteToPlace(currentUserLocation, nearestPlace);
            } else {
                Toast.makeText(this, "Տեղադրությունը կամ մոտակա տեղը պատրաստ չէ", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void askLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            getUserLocation();
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void getUserLocation() {
        tvUserLocation.setText("Տեղադրությունը որոշվում է...");

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            loadDataWithoutLocation();
            return;
        }

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        currentUserLocation = location;

                        tvUserLocation.setText(String.format(
                                Locale.US,
                                "Դու այստեղ ես՝ %.5f, %.5f",
                                location.getLatitude(),
                                location.getLongitude()
                        ));

                        loadDataWithLocation(location);
                    } else {
                        tvUserLocation.setText("Տեղադրությունը չգտնվեց");
                        loadDataWithoutLocation();
                    }
                })
                .addOnFailureListener(e -> {
                    tvUserLocation.setText("Տեղորոշման սխալ");
                    loadDataWithoutLocation();
                });
    }

    private void loadDataWithLocation(Location location) {
        places = getPlacesForQuery(query);

        if (places.isEmpty()) {
            showGeneralSearchMode();
            return;
        }

        for (Place place : places) {
            float[] result = new float[1];

            Location.distanceBetween(
                    location.getLatitude(),
                    location.getLongitude(),
                    place.getLatitude(),
                    place.getLongitude(),
                    result
            );

            place.setDistanceMeters((int) result[0]);
        }

        places.sort(Comparator.comparingInt(Place::getDistanceMeters));
        nearestPlace = places.get(0);

        showNearestPlace(nearestPlace);
        showPlaceList();
    }

    private void loadDataWithoutLocation() {
        places = getPlacesForQuery(query);

        if (places.isEmpty()) {
            showGeneralSearchMode();
            return;
        }

        nearestPlace = places.get(0);
        showNearestPlace(nearestPlace);
        showPlaceList();
    }

    private List<Place> getPlacesForQuery(String q) {
        List<Place> list = new ArrayList<>();
        String lower = q.toLowerCase().trim();

        if (lower.contains("mall") || lower.contains("мол") || lower.contains("торгов")) {
            list.add(new Place("Yerevan Mall", "mall", "Հասցե՝ Arshakunyats Ave • Rating 5.0", 0, "95%", "now", 40.1540, 44.4980));
            list.add(new Place("Dalma Garden Mall", "mall", "Հասցե՝ Tsitsernakaberd Hwy • Rating 5.0", 0, "93%", "now", 40.1810, 44.4800));
            list.add(new Place("Mega Mall Armenia", "mall", "Հասցե՝ Gai Avenue • Rating 5.0", 0, "92%", "now", 40.2050, 44.5400));
            list.add(new Place("Erebuni Mall", "mall", "Հասցե՝ Erebuni Street • Rating 5.0", 0, "88%", "now", 40.1450, 44.5200));
            list.add(new Place("Rio Mall", "mall", "Հասցե՝ Argishti Street • Rating 5.0", 0, "90%", "now", 40.1720, 44.5100));

        } else if (lower.contains("hospital") || lower.contains("clinic") || lower.contains("больница") || lower.contains("կլինիկ")) {
            list.add(new Place("Wigmore Clinic", "hospital", "Բժշկական կենտրոն • Rating 5.0", 0, "96%", "now", 40.2070, 44.5230));
            list.add(new Place("Nairi Medical Center", "hospital", "Բժշկական կենտրոն • Rating 5.0", 0, "95%", "now", 40.1990, 44.4950));
            list.add(new Place("Astghik Medical Center", "hospital", "Բժշկական կենտրոն • Rating 5.0", 0, "94%", "now", 40.1650, 44.4650));

        } else if (lower.contains("supermarket") || lower.contains("market") || lower.contains("магазин") || lower.contains("սուպեր")) {
            list.add(new Place("Yerevan City", "market", "Սուպերմարկետ • Rating 5.0", 0, "95%", "now", 40.2020, 44.5030));
            list.add(new Place("SAS Supermarket", "market", "Սուպերմարկետ • Rating 5.0", 0, "94%", "now", 40.1810, 44.5080));
            list.add(new Place("Nor Zovq", "market", "Սուպերմարկետ • Rating 5.0", 0, "92%", "now", 40.2060, 44.4990));

        } else if (lower.contains("cafe") || lower.contains("food") || lower.contains("restaurant") || lower.contains("кафе") || lower.contains("սրճ")) {
            list.add(new Place("SAS Food Court", "food", "Սնունդ / Food court • Rating 5.0", 0, "95%", "now", 40.1540, 44.4980));
            list.add(new Place("The Coffee House", "cafe", "Սրճարան • Rating 5.0", 0, "93%", "now", 40.1812, 44.5133));
            list.add(new Place("Loft Coffee", "cafe", "Սրճարան • Rating 5.0", 0, "91%", "now", 40.1778, 44.5054));

        } else if (lower.contains("pharmacy") || lower.contains("аптека") || lower.contains("դեղ")) {
            list.add(new Place("Natali Pharm", "pharmacy", "Դեղատուն • Rating 5.0", 0, "95%", "now", 40.1787, 44.5096));
            list.add(new Place("Alfa Pharm", "pharmacy", "Դեղատուն • Rating 5.0", 0, "93%", "now", 40.1799, 44.5105));
            list.add(new Place("36.6 Pharmacy", "pharmacy", "Դեղատուն • Rating 5.0", 0, "90%", "now", 40.2040, 44.5000));
        }

        return list;
    }

    private void showNearestPlace(Place place) {
        tvNearestName.setText(place.getName());
        tvNearestDistance.setText("Հեռավորություն՝ " + formatDistance(place.getDistanceMeters()));
        tvNearestStatus.setText(place.getStatus());
        tvNearestConfidence.setText("Վստահություն՝ " + place.getConfidence());
    }

    private void showPlaceList() {
        if (places.size() > 0) {
            Place p = places.get(0);
            tvPlace1Name.setText("1. " + p.getName());
            tvPlace1Info.setText(formatDistance(p.getDistanceMeters()) + " • " + p.getStatus());
        }

        if (places.size() > 1) {
            Place p = places.get(1);
            tvPlace2Name.setText("2. " + p.getName());
            tvPlace2Info.setText(formatDistance(p.getDistanceMeters()) + " • " + p.getStatus());
        }

        if (places.size() > 2) {
            Place p = places.get(2);
            tvPlace3Name.setText("3. " + p.getName());
            tvPlace3Info.setText(formatDistance(p.getDistanceMeters()) + " • " + p.getStatus());
        }
    }

    private void showGeneralSearchMode() {
        tvNearestName.setText("Alians Smart Search");
        tvNearestDistance.setText("Որոնում՝ " + query);
        tvNearestStatus.setText("Սեղմիր կարմիր կոճակը՝ Yandex Maps-ում բացելու համար");
        tvNearestConfidence.setText("AI առաջարկ");

        tvPlace1Name.setText("1. Առաջարկ");
        tvPlace1Info.setText("Քո հարցմանը համապատասխան մոտակա վայրեր");

        tvPlace2Name.setText("2. Քարտեզ");
        tvPlace2Info.setText("Yandex-ը կբացի արդյունքները քո տեղադրությանը մոտ");

        tvPlace3Name.setText("3. Ճանապարհ");
        tvPlace3Info.setText("Կկարողանաս կառուցել route դեպի ընտրված տեղը");
    }

    private void openDetails(Place place) {
        Intent intent = new Intent(MapActivity.this, DetailsActivity.class);
        intent.putExtra("placeName", place.getName());
        intent.putExtra("status", place.getStatus());
        intent.putExtra("confidence", place.getConfidence());
        intent.putExtra("updated", place.getUpdated());
        startActivity(intent);
    }

    private void openPlaceInYandex(Place place) {
        String appUrl = String.format(
                Locale.US,
                "yandexmaps://maps.yandex.ru/?pt=%f,%f&z=16&l=map",
                place.getLongitude(),
                place.getLatitude()
        );

        String webUrl = String.format(
                Locale.US,
                "https://yandex.com/maps/?pt=%f,%f&z=16&l=map",
                place.getLongitude(),
                place.getLatitude()
        );

        openSafe(appUrl, webUrl);
    }

    private void openMyLocationInYandex(Location location) {
        String appUrl = String.format(
                Locale.US,
                "yandexmaps://maps.yandex.ru/?ll=%f,%f&z=16",
                location.getLongitude(),
                location.getLatitude()
        );

        String webUrl = String.format(
                Locale.US,
                "https://yandex.com/maps/?ll=%f,%f&z=16",
                location.getLongitude(),
                location.getLatitude()
        );

        openSafe(appUrl, webUrl);
    }

    private void openRouteToPlace(Location userLocation, Place place) {
        String appUrl = String.format(
                Locale.US,
                "yandexmaps://maps.yandex.ru/?rtext=%f,%f~%f,%f&rtt=auto",
                userLocation.getLatitude(),
                userLocation.getLongitude(),
                place.getLatitude(),
                place.getLongitude()
        );

        String webUrl = String.format(
                Locale.US,
                "https://yandex.com/maps/?rtext=%f,%f~%f,%f&rtt=auto",
                userLocation.getLatitude(),
                userLocation.getLongitude(),
                place.getLatitude(),
                place.getLongitude()
        );

        openSafe(appUrl, webUrl);
    }

    private void openSearchInYandex(String searchText) {
        String encoded = Uri.encode(searchText);

        String appUrl;
        String webUrl;

        if (currentUserLocation != null) {
            appUrl = String.format(
                    Locale.US,
                    "yandexmaps://maps.yandex.ru/?text=%s&ll=%f,%f&z=15",
                    encoded,
                    currentUserLocation.getLongitude(),
                    currentUserLocation.getLatitude()
            );

            webUrl = String.format(
                    Locale.US,
                    "https://yandex.com/maps/?text=%s&ll=%f,%f&z=15",
                    encoded,
                    currentUserLocation.getLongitude(),
                    currentUserLocation.getLatitude()
            );
        } else {
            appUrl = "yandexmaps://maps.yandex.ru/?text=" + encoded;
            webUrl = "https://yandex.com/maps/?text=" + encoded;
        }

        openSafe(appUrl, webUrl);
    }

    private void openSafe(String appUrl, String webUrl) {
        try {
            Intent appIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(appUrl));
            startActivity(appIntent);
        } catch (ActivityNotFoundException e) {
            try {
                Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(webUrl));
                startActivity(webIntent);
            } catch (Exception ex) {
                Toast.makeText(this, "Քարտեզը բացել չհաջողվեց", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String formatDistance(int meters) {
        if (meters <= 0) {
            return "որոշվում է";
        }

        if (meters < 1000) {
            return meters + " m";
        }

        return String.format(Locale.US, "%.1f km", meters / 1000.0);
    }
}