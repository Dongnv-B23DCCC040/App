package com.example.flashcardck;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class CreateSetActivity extends AppCompatActivity {

    private RecyclerView recyclerViewCards;
    private FlashcardCardAdapter adapter;
    private TextInputEditText editTextSetTitle;
    private TextInputEditText editTextSetDescription;
    private MaterialButton buttonAddCard;
    private MaterialButton buttonCreate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_set);

        // Initialize views
        ImageView imageViewBack = findViewById(R.id.imageViewBack);
        buttonCreate = findViewById(R.id.buttonCreate);
        buttonAddCard = findViewById(R.id.buttonAddCard);
        editTextSetTitle = findViewById(R.id.editTextSetTitle);
        editTextSetDescription = findViewById(R.id.editTextSetDescription);
        recyclerViewCards = findViewById(R.id.recyclerViewCards);

        // Setup RecyclerView
        adapter = new FlashcardCardAdapter(position -> {
            adapter.removeCard(position);
        });
        recyclerViewCards.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewCards.setAdapter(adapter);

        // Back button
        imageViewBack.setOnClickListener(v -> finish());

        // Add card button
        buttonAddCard.setOnClickListener(v -> {
            adapter.addCard();
            recyclerViewCards.smoothScrollToPosition(adapter.getItemCount() - 1);
        });

        // Create button
        buttonCreate.setOnClickListener(v -> {
            String title = editTextSetTitle.getText().toString().trim();
            String description = editTextSetDescription.getText().toString().trim();

            if (title.isEmpty()) {
                editTextSetTitle.setError("Vui lòng nhập tiêu đề học phần");
                editTextSetTitle.requestFocus();
                return;
            }

            // Lấy tất cả các thẻ
            List<FlashcardCard> cards = adapter.getAllCards();
            int validCardCount = 0;
            for (FlashcardCard card : cards) {
                if (!card.isEmpty()) {
                    validCardCount++;
                }
            }

            if (validCardCount == 0) {
                Toast.makeText(this, "Vui lòng thêm ít nhất một thẻ từ vựng", Toast.LENGTH_SHORT).show();
                return;
            }

            // Lưu học phần
            saveRecentSet(title, description, cards, validCardCount);
            Toast.makeText(this, "Đã tạo học phần \"" + title + "\" với " + validCardCount + " thẻ", Toast.LENGTH_SHORT).show();
            finish();
        });

        // Import button (tùy chọn)
        findViewById(R.id.buttonImport).setOnClickListener(v -> {
            Toast.makeText(this, "Tính năng nhập sẽ được phát triển", Toast.LENGTH_SHORT).show();
        });

        // Add diagram button (tùy chọn)
        findViewById(R.id.buttonAddDiagram).setOnClickListener(v -> {
            Toast.makeText(this, "Tính năng thêm sơ đồ sẽ được phát triển", Toast.LENGTH_SHORT).show();
        });
    }

    private void saveRecentSet(String title, String description, List<FlashcardCard> cards, int termCount) {
        SharedPreferences prefs = getSharedPreferences("flashcard_prefs", MODE_PRIVATE);
        String json = prefs.getString("recent_sets", "[]");
        
        try {
            JSONArray array = new JSONArray(json);
            JSONObject obj = new JSONObject();
            obj.put("title", title);
            obj.put("description", description);
            obj.put("termCount", termCount);
            
            // Lưu chi tiết các thẻ
            JSONArray cardsArray = new JSONArray();
            for (FlashcardCard card : cards) {
                if (!card.isEmpty()) {
                    JSONObject cardObj = new JSONObject();
                    cardObj.put("term", card.getTerm());
                    cardObj.put("phonetic", card.getPhonetic());
                    cardObj.put("definition", card.getDefinition());
                    cardObj.put("example", card.getExample());
                    cardsArray.put(cardObj);
                }
            }
            obj.put("cards", cardsArray);
            
            // Thêm lên đầu danh sách
            JSONArray newArray = new JSONArray();
            newArray.put(obj);
            for (int i = 0; i < array.length(); i++) {
                newArray.put(array.getJSONObject(i));
            }
            
            prefs.edit().putString("recent_sets", newArray.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
            // Fallback: lưu đơn giản
            try {
                JSONArray array = new JSONArray();
                JSONObject obj = new JSONObject();
                obj.put("title", title);
                obj.put("description", description);
                obj.put("termCount", termCount);
                array.put(obj);
                prefs.edit().putString("recent_sets", array.toString()).apply();
            } catch (JSONException ex) {
                ex.printStackTrace();
            }
        }
    }
}
