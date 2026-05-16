package lala.margaryan.alians;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    EditText etSearch;

    Button btnSearch;
    Button btnWifi;
    Button btnAtm;
    Button btnStudy;
    Button btnWc;
    Button btnAiAssistant;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        etSearch = findViewById(R.id.etSearch);

        btnSearch = findViewById(R.id.btnSearch);
        btnWifi = findViewById(R.id.btnWifi);
        btnAtm = findViewById(R.id.btnAtm);
        btnStudy = findViewById(R.id.btnStudy);
        btnWc = findViewById(R.id.btnWc);
        btnAiAssistant = findViewById(R.id.btnAiAssistant);

        // SEARCH BUTTON
        btnSearch.setOnClickListener(v -> {

            String text = etSearch.getText().toString().trim();

            if (text.isEmpty()) {
                text = "interesting places nearby";
            }

            openMap(text);

        });

        // FOOD
        btnWifi.setOnClickListener(v -> {

            openMap("fast food");

        });

        // BANKS
        btnAtm.setOnClickListener(v -> {

            openMap(
                    "Ardshinbank, ACBA Bank, Ameriabank, Inecobank, Evocabank, Converse Bank, IDBank"
            );

        });

        // MALLS
        btnStudy.setOnClickListener(v -> {

            openMap("mall");

        });

        // SUPERMARKETS
        btnWc.setOnClickListener(v -> {

            openMap("supermarket");

        });

        // AI ASSISTANT
        btnAiAssistant.setOnClickListener(v -> {

            Intent intent = new Intent(HomeActivity.this, AiActivity.class);
            startActivity(intent);

        });

    }

    private void openMap(String query) {

        Intent intent = new Intent(HomeActivity.this, MapActivity.class);

        intent.putExtra("query", query);

        startActivity(intent);

    }

}





