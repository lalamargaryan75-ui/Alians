package lala.margaryan.alians;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetailsActivity extends AppCompatActivity {

    TextView tvPlaceName, tvPlaceStatus, tvConfidence, tvUpdated;
    Button btnWorking, btnNotWorking, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        LocaleHelper.setLocale(this, LocaleHelper.getSavedLanguage(this));

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        tvPlaceName = findViewById(R.id.tvPlaceName);
        tvPlaceStatus = findViewById(R.id.tvPlaceStatus);
        tvConfidence = findViewById(R.id.tvConfidence);
        tvUpdated = findViewById(R.id.tvUpdated);

        btnWorking = findViewById(R.id.btnWorking);
        btnNotWorking = findViewById(R.id.btnNotWorking);
        btnBack = findViewById(R.id.btnBack);

        String placeName = getIntent().getStringExtra("placeName");
        String status = getIntent().getStringExtra("status");
        String confidence = getIntent().getStringExtra("confidence");
        String updated = getIntent().getStringExtra("updated");

        if (placeName == null) placeName = getString(R.string.unknown_place);
        if (status == null) status = getString(R.string.no_status);
        if (confidence == null) confidence = "0%";
        if (updated == null) updated = getString(R.string.no_update_info);

        String savedStatus = getSharedPreferences("AliansPrefs", MODE_PRIVATE)
                .getString(placeName, status);

        tvPlaceName.setText(placeName);
        tvPlaceStatus.setText(getString(R.string.status_prefix) + savedStatus);
        tvConfidence.setText(getString(R.string.confidence_prefix) + confidence);
        tvUpdated.setText(getString(R.string.updated_prefix) + updated);

        final String finalPlaceName = placeName;

        btnWorking.setOnClickListener(v -> {
            saveStatus(finalPlaceName, getString(R.string.status_working));
            tvPlaceStatus.setText(getString(R.string.status_prefix) + getString(R.string.status_working));
            Toast.makeText(this, getString(R.string.marked_working), Toast.LENGTH_SHORT).show();
        });

        btnNotWorking.setOnClickListener(v -> {
            saveStatus(finalPlaceName, getString(R.string.status_not_working));
            tvPlaceStatus.setText(getString(R.string.status_prefix) + getString(R.string.status_not_working));
            Toast.makeText(this, getString(R.string.marked_not_working), Toast.LENGTH_SHORT).show();
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void saveStatus(String placeName, String status) {
        getSharedPreferences("AliansPrefs", MODE_PRIVATE)
                .edit()
                .putString(placeName, status)
                .apply();
    }
}