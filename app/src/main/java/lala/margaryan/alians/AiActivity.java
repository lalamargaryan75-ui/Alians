package lala.margaryan.alians;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AiActivity extends AppCompatActivity {

    EditText etAiInput;
    Button btnAskAi, btnOption1, btnOption2, btnOption3;
    TextView tvAiAnswer;

    String query1 = "";
    String query2 = "";
    String query3 = "";

    String lang = "en";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai);

        etAiInput = findViewById(R.id.etAiInput);

        btnAskAi = findViewById(R.id.btnAskAi);

        btnOption1 = findViewById(R.id.btnOption1);
        btnOption2 = findViewById(R.id.btnOption2);
        btnOption3 = findViewById(R.id.btnOption3);

        tvAiAnswer = findViewById(R.id.tvAiAnswer);

        hideButtons();

        btnAskAi.setOnClickListener(v -> analyzeUserNeed());

        btnOption1.setOnClickListener(v -> openMap(query1));
        btnOption2.setOnClickListener(v -> openMap(query2));
        btnOption3.setOnClickListener(v -> openMap(query3));
    }

    private void analyzeUserNeed() {

        String text = etAiInput.getText().toString().toLowerCase().trim();

        lang = detectLanguage(text);

        if (text.isEmpty()) {

            tvAiAnswer.setText(
                    t(
                            "Գրիր ինչ ես ուզում գտնել 😊",
                            "Напиши, что хочешь найти 😊",
                            "Write what you want to find 😊"
                    )
            );

            hideButtons();
            return;
        }

        // FOOD

        if (has(text,
                "հաց", "ուտել", "սոված", "սնունդ",
                "еда", "поесть", "голоден",
                "food", "eat", "hungry")) {

            showOptions(

                    t(
                            "Ուտելու համար առաջարկում եմ 👇",
                            "Для еды предлагаю 👇",
                            "For food I suggest 👇"
                    ),

                    t("🍽 Ռեստորան", "🍽 Ресторан", "🍽 Restaurant"),
                    "restaurant near me",

                    t("🍔 Արագ սնունդ", "🍔 Фастфуд", "🍔 Fast Food"),
                    "fast food near me",

                    t("🥐 Հացաբուլկեղեն", "🥐 Пекарня", "🥐 Bakery"),
                    "bakery near me"
            );

            return;
        }

        // CAFE

        if (has(text,
                "սուրճ", "սրճարան",
                "кофе", "кафе",
                "coffee", "cafe")) {

            showOptions(

                    t(
                            "Սուրճի համար 👇",
                            "Для кофе 👇",
                            "For coffee 👇"
                    ),

                    t("☕ Սրճարան", "☕ Кафе", "☕ Cafe"),
                    "cafe near me",

                    t("☕ Coffee shop", "☕ Кофейня", "☕ Coffee Shop"),
                    "coffee shop near me",

                    t("🌿 Հանգիստ սրճարան", "🌿 Тихое кафе", "🌿 Quiet Cafe"),
                    "quiet cafe near me"
            );

            return;
        }

        // CINEMA

        if (has(text,
                "կինո",
                "кино",
                "cinema",
                "movie")) {

            showOptions(

                    t(
                            "Կինոյի համար 👇",
                            "Для кино 👇",
                            "For cinema 👇"
                    ),

                    t("🎬 Կինո", "🎬 Кинотеатр", "🎬 Cinema"),
                    "cinema near me",

                    t("🍿 Ֆիլմեր", "🍿 Фильмы", "🍿 Movies"),
                    "movie theater near me",

                    t("🛍 Mall Cinema", "🛍 Кино в Mall", "🛍 Mall Cinema"),
                    "mall cinema near me"
            );

            return;
        }

        // SPA

        if (has(text,
                "սպա", "մերսում",
                "спа", "массаж",
                "spa", "massage")) {

            showOptions(

                    t(
                            "SPA և հանգստի համար 👇",
                            "Для SPA и отдыха 👇",
                            "For SPA and relaxation 👇"
                    ),

                    t("🧖 SPA Կենտրոն", "🧖 SPA Центр", "🧖 SPA Center"),
                    "spa center near me",

                    t("💆 Մերսում", "💆 Массаж", "💆 Massage"),
                    "massage near me",

                    t("🏨 Hotel SPA", "🏨 SPA Отель", "🏨 Hotel SPA"),
                    "hotel spa near me"
            );

            return;
        }

        // OUTSIDE CITY

        if (has(text,
                "քաղաքից դուրս", "մարզ",
                "за город", "природа",
                "nature", "resort")) {

            showOptions(

                    t(
                            "Քաղաքից դուրս 👇",
                            "За город 👇",
                            "Out of city 👇"
                    ),

                    "🏞 Dilijan",
                    "Dilijan resort",

                    "🌊 Sevan",
                    "Sevan lake resort",

                    "⛰ Tsaghkadzor",
                    "Tsaghkadzor resort"
            );

            return;
        }

        // RELAX

        if (has(text,
                "հանգիստ", "զբոսնել",
                "отдых", "гулять",
                "relax", "walk")) {

            showOptions(

                    t(
                            "Հանգստի համար 👇",
                            "Для отдыха 👇",
                            "For relaxing 👇"
                    ),

                    t("🌙 Հանգիստ վայր", "🌙 Тихое место", "🌙 Lounge"),
                    "lounge near me",

                    t("🌳 Այգի", "🌳 Парк", "🌳 Park"),
                    "park near me",

                    t("☕ Հանգիստ սրճարան", "☕ Тихое кафе", "☕ Quiet Cafe"),
                    "quiet cafe near me"
            );

            return;
        }

        // HOSPITAL

        if (has(text,
                "հիվանդանոց", "դեղատուն",
                "больница", "аптека",
                "hospital", "pharmacy")) {

            showOptions(

                    t(
                            "Առողջության համար 👇",
                            "Для здоровья 👇",
                            "For health 👇"
                    ),

                    t("🏥 Հիվանդանոց", "🏥 Больница", "🏥 Hospital"),
                    "hospital near me",

                    t("💊 Դեղատուն", "💊 Аптека", "💊 Pharmacy"),
                    "pharmacy near me",

                    t("🩺 Կլինիկա", "🩺 Клиника", "🩺 Clinic"),
                    "clinic near me"
            );

            return;
        }

        // SHOPPING

        if (has(text,
                "mall", "մոլ",
                "шопинг", "торговый",
                "shopping")) {

            showOptions(

                    t(
                            "Գնումների համար 👇",
                            "Для покупок 👇",
                            "For shopping 👇"
                    ),

                    "🛍 Yerevan Mall",
                    "Yerevan Mall",

                    "🛍 Dalma Mall",
                    "Dalma Mall",

                    "🛍 Mega Mall",
                    "Mega Mall"
            );

            return;
        }

        // BOOKS

        if (has(text,
                "գիրք", "կարդալ",
                "книга", "читать",
                "book", "read")) {

            showOptions(

                    t(
                            "Կարդալու համար 👇",
                            "Для чтения 👇",
                            "For reading 👇"
                    ),

                    t("📚 Գրադարան", "📚 Библиотека", "📚 Library"),
                    "library near me",

                    t("📖 Գրախանութ", "📖 Книжный магазин", "📖 Bookstore"),
                    "bookstore near me",

                    t("☕ Հանգիստ սրճարան", "☕ Тихое кафе", "☕ Quiet Cafe"),
                    "quiet cafe for reading"
            );

            return;
        }

        // DEFAULT

        showOptions(

                t(
                        "Փորձում եմ գտնել մոտ տարբերակներ 👇",
                        "Пробую найти похожие варианты 👇",
                        "Trying to find similar options 👇"
                ),

                t("📍 Փնտրել", "📍 Искать", "📍 Search"),
                text,

                t("📍 Մոտակայքում", "📍 Рядом", "📍 Near Me"),
                text + " near me",

                t("🗺 Բացել քարտեզը", "🗺 Открыть карту", "🗺 Open Map"),
                text
        );
    }

    private boolean has(String text, String... words) {

        for (String word : words) {

            if (text.contains(word.toLowerCase())) {
                return true;
            }
        }

        return false;
    }

    private String detectLanguage(String text) {

        if (text.matches(".*[ա-ֆԱ-Ֆ].*")) {
            return "hy";
        }

        if (text.matches(".*[а-яА-ЯёЁ].*")) {
            return "ru";
        }

        return "en";
    }

    private String t(String hy, String ru, String en) {

        if ("hy".equals(lang)) return hy;

        if ("ru".equals(lang)) return ru;

        return en;
    }

    private void showOptions(
            String answer,

            String title1,
            String q1,

            String title2,
            String q2,

            String title3,
            String q3
    ) {

        tvAiAnswer.setText(answer);

        query1 = q1;
        query2 = q2;
        query3 = q3;

        btnOption1.setText(title1);
        btnOption2.setText(title2);
        btnOption3.setText(title3);

        btnOption1.setVisibility(View.VISIBLE);
        btnOption2.setVisibility(View.VISIBLE);
        btnOption3.setVisibility(View.VISIBLE);
    }

    private void hideButtons() {

        btnOption1.setVisibility(View.GONE);
        btnOption2.setVisibility(View.GONE);
        btnOption3.setVisibility(View.GONE);
    }

    private void openMap(String query) {

        Intent intent = new Intent(AiActivity.this, MapActivity.class);

        intent.putExtra("query", query);

        startActivity(intent);
    }
}

