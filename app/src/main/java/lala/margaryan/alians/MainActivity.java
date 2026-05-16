package lala.margaryan.alians;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnSignIn, btnGuest;
    Button btnEN, btnHY, btnRU;
    TextView tvMyLocation;

    FusedLocationProviderClient fusedLocationClient;

    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    checkIfLocationEnabled();
                } else {
                    tvMyLocation.setText("Տեղորոշումը մերժված է");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        LocaleHelper.setLocale(this, LocaleHelper.getSavedLanguage(this));

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnSignIn = findViewById(R.id.btnSignIn);
        btnGuest = findViewById(R.id.btnGuest);

        btnEN = findViewById(R.id.btnEN);
        btnHY = findViewById(R.id.btnHY);
        btnRU = findViewById(R.id.btnRU);

        tvMyLocation = findViewById(R.id.tvMyLocation);

        askLocationPermission();

        btnEN.setOnClickListener(v -> changeLang("en"));
        btnHY.setOnClickListener(v -> changeLang("hy"));
        btnRU.setOnClickListener(v -> changeLang("ru"));

        btnSignIn.setOnClickListener(v -> {
            startActivity(new Intent(this, HomeActivity.class));
        });

        btnGuest.setOnClickListener(v -> {
            startActivity(new Intent(this, HomeActivity.class));
        });
    }

    // 📍 Step 1 - Permission
    private void askLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            checkIfLocationEnabled();
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    // 📍 Step 2 - Check GPS ON/OFF
    private void checkIfLocationEnabled() {
        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        boolean gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);

        if (!gpsEnabled) {
            showEnableLocationDialog();
        } else {
            getUserLocation();
        }
    }

    // 📍 Step 3 - Ask user to enable GPS
    private void showEnableLocationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Միացրու տեղորոշումը")
                .setMessage("Ծրագիրը պետք է օգտագործի քո տեղադրությունը։ Միացնե՞լ հիմա։")
                .setCancelable(false)
                .setPositiveButton("Այո", (dialog, which) -> {
                    startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                })
                .setNegativeButton("Ոչ", (dialog, which) -> {
                    tvMyLocation.setText("Location անջատված է");
                })
                .show();
    }

    // 📍 Step 4 - Get location
    private void getUserLocation() {
        tvMyLocation.setText("Տեղադրությունը որոշվում է...");

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        CancellationTokenSource tokenSource = new CancellationTokenSource();

        fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                tokenSource.getToken()
        ).addOnSuccessListener(location -> {
            if (location != null) {
                showLocation(location);
            } else {
                tvMyLocation.setText("Չհաջողվեց գտնել տեղադրությունը");
            }
        }).addOnFailureListener(e -> {
            tvMyLocation.setText("Սխալ տեղորոշման մեջ");
        });
    }

    private void showLocation(Location location) {
        String text = String.format(
                Locale.US,
                "Դու այստեղ ես՝ %.5f, %.5f",
                location.getLatitude(),
                location.getLongitude()
        );

        tvMyLocation.setText(text);
    }

    private void changeLang(String lang) {
        LocaleHelper.setLocale(this, lang);
        recreate();
    }
}