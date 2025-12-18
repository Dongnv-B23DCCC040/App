package com.example.flashcardck;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.flashcardck.api.VocabModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManageVocabActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private LinearLayout layoutEmptyState;
    private VocabAdapter adapter;
    private List<VocabModel> vocabList;
    private int topicId;
    private String topicName;

    // Bộ nhớ tạm cho từng chủ đề trong phiên làm việc (không cần backend)
    private static final Map<String, List<VocabModel>> topicVocabCache = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_vocab);

        // Lấy topicId và topicName từ Intent (topicId hiện tại không dùng nữa)
        topicId = getIntent().getIntExtra("TOPIC_ID", -1);
        topicName = getIntent().getStringExtra("TOPIC_NAME");

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Quản lý từ vựng: " + (topicName != null ? topicName : ""));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize RecyclerView
        recyclerView = findViewById(R.id.recyclerViewVocab);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        vocabList = new ArrayList<>();
        adapter = new VocabAdapter(vocabList, new VocabAdapter.OnVocabClickListener() {
            @Override
            public void onEditClick(VocabModel vocab) {
                showAddEditDialog(vocab);
            }

            @Override
            public void onDeleteClick(VocabModel vocab) {
                showDeleteConfirmDialog(vocab);
            }
        });
        recyclerView.setAdapter(adapter);

        // Nút thêm từ vựng mới
        Button btnAdd = findViewById(R.id.btnAddVocab);
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddEditDialog(null);
            }
        });

        // Load danh sách từ vựng
        loadVocabList();
    }

    private void loadVocabList() {
        // Dùng dữ liệu local, không gọi backend
        vocabList.clear();

        if (topicName != null && topicVocabCache.containsKey(topicName)) {
            // Nếu đã chỉnh sửa trước đó trong phiên làm việc thì lấy từ cache
            vocabList.addAll(topicVocabCache.get(topicName));
        } else {
            // Lần đầu: lấy dữ liệu có sẵn từ VocabularyHelper theo chủ đề
            List<VocabModel> initial = getInitialVocabForTopic(topicName);
            vocabList.addAll(initial);
            if (topicName != null) {
                topicVocabCache.put(topicName, new ArrayList<>(initial));
            }
        }

        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (vocabList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
        }
    }

    private void showAddEditDialog(final VocabModel vocab) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_vocab, null);
        builder.setView(dialogView);

        EditText etEnglishWord = dialogView.findViewById(R.id.etEnglishWord);
        EditText etCorrectMeaning = dialogView.findViewById(R.id.etCorrectMeaning);
        EditText etWrongOption1 = dialogView.findViewById(R.id.etWrongOption1);
        EditText etWrongOption2 = dialogView.findViewById(R.id.etWrongOption2);
        EditText etWrongOption3 = dialogView.findViewById(R.id.etWrongOption3);

        boolean isEdit = vocab != null;
        String title = isEdit ? "Sửa từ vựng" : "Thêm từ vựng mới";
        builder.setTitle(title);

        if (isEdit) {
            etEnglishWord.setText(vocab.english_word);
            etCorrectMeaning.setText(vocab.correct_meaning);
            etWrongOption1.setText(vocab.wrong_option1);
            etWrongOption2.setText(vocab.wrong_option2);
            etWrongOption3.setText(vocab.wrong_option3);
        }

        builder.setPositiveButton("Lưu", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String englishWord = etEnglishWord.getText().toString().trim();
                String correctMeaning = etCorrectMeaning.getText().toString().trim();
                String wrongOption1 = etWrongOption1.getText().toString().trim();
                String wrongOption2 = etWrongOption2.getText().toString().trim();
                String wrongOption3 = etWrongOption3.getText().toString().trim();

                if (englishWord.isEmpty() || correctMeaning.isEmpty() || 
                    wrongOption1.isEmpty() || wrongOption2.isEmpty() || wrongOption3.isEmpty()) {
                    Toast.makeText(ManageVocabActivity.this, "Vui lòng điền đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (isEdit) {
                    updateVocab(vocab.id, englishWord, correctMeaning, wrongOption1, wrongOption2, wrongOption3);
                } else {
                    addVocab(englishWord, correctMeaning, wrongOption1, wrongOption2, wrongOption3);
                }
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void addVocab(String englishWord, String correctMeaning, String wrongOption1,
                         String wrongOption2, String wrongOption3) {
        VocabModel newVocab = new VocabModel();
        newVocab.id = getNextId();
        newVocab.english_word = englishWord;
        newVocab.correct_meaning = correctMeaning;
        newVocab.wrong_option1 = wrongOption1;
        newVocab.wrong_option2 = wrongOption2;
        newVocab.wrong_option3 = wrongOption3;

        vocabList.add(newVocab);
        saveCurrentTopicToCache();
        adapter.notifyDataSetChanged();
        updateEmptyState();
        Toast.makeText(this, "Thêm từ vựng thành công!", Toast.LENGTH_SHORT).show();
    }

    private void updateVocab(int vocabId, String englishWord, String correctMeaning,
                             String wrongOption1, String wrongOption2, String wrongOption3) {
        for (VocabModel item : vocabList) {
            if (item.id == vocabId) {
                item.english_word = englishWord;
                item.correct_meaning = correctMeaning;
                item.wrong_option1 = wrongOption1;
                item.wrong_option2 = wrongOption2;
                item.wrong_option3 = wrongOption3;
                break;
            }
        }
        saveCurrentTopicToCache();
        adapter.notifyDataSetChanged();
        updateEmptyState();
        Toast.makeText(this, "Cập nhật từ vựng thành công!", Toast.LENGTH_SHORT).show();
    }

    private void showDeleteConfirmDialog(final VocabModel vocab) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa từ vựng")
                .setMessage("Bạn có chắc chắn muốn xóa từ \"" + vocab.english_word + "\"?")
                .setPositiveButton("Xóa", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        deleteVocab(vocab.id);
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteVocab(int vocabId) {
        for (int i = 0; i < vocabList.size(); i++) {
            if (vocabList.get(i).id == vocabId) {
                vocabList.remove(i);
                break;
            }
        }
        saveCurrentTopicToCache();
        adapter.notifyDataSetChanged();
        updateEmptyState();
        Toast.makeText(this, "Xóa từ vựng thành công!", Toast.LENGTH_SHORT).show();
    }

    private int getNextId() {
        int maxId = 0;
        for (VocabModel vocab : vocabList) {
            if (vocab.id > maxId) {
                maxId = vocab.id;
            }
        }
        return maxId + 1;
    }

    private void saveCurrentTopicToCache() {
        if (topicName != null) {
            topicVocabCache.put(topicName, new ArrayList<>(vocabList));
        }
    }

    private List<VocabModel> getInitialVocabForTopic(String topicName) {
        List<VocabModel> result = new ArrayList<>();
        List<VocabularyHelper.Question> source;

        if (topicName != null) {
            if (topicName.equalsIgnoreCase("Gia đình")) {
                source = VocabularyHelper.getFamilyVocabulary();
            } else if (topicName.equalsIgnoreCase("Từ vựng tiếng Anh cơ bản")) {
                source = VocabularyHelper.getBasicEnglishVocabulary();
            } else if (topicName.equalsIgnoreCase("Thể thao")) {
                source = VocabularyHelper.getSportsVocabulary();
            } else if (topicName.equalsIgnoreCase("Động vật") || topicName.equalsIgnoreCase("Dong vat")) {
                source = VocabularyHelper.getAnimalVocabulary();
            } else {
                source = VocabularyHelper.getDefaultVocabulary();
            }
        } else {
            source = VocabularyHelper.getDefaultVocabulary();
        }

        int id = 1;
        for (VocabularyHelper.Question q : source) {
            VocabModel vocab = new VocabModel();
            vocab.id = id++;
            vocab.english_word = q.term;
            vocab.correct_meaning = q.translation;

            // Lấy 3 phương án sai từ mảng options (loại bỏ đáp án đúng nếu có thể)
            List<String> wrongOptions = new ArrayList<>();
            if (q.options != null && q.options.length > 0) {
                for (int i = 0; i < q.options.length; i++) {
                    if (i != q.correctAnswer && wrongOptions.size() < 3) {
                        wrongOptions.add(q.options[i]);
                    }
                }
            }
            while (wrongOptions.size() < 3) {
                wrongOptions.add("Option " + (wrongOptions.size() + 1));
            }

            vocab.wrong_option1 = wrongOptions.get(0);
            vocab.wrong_option2 = wrongOptions.get(1);
            vocab.wrong_option3 = wrongOptions.get(2);
            result.add(vocab);
        }

        return result;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

