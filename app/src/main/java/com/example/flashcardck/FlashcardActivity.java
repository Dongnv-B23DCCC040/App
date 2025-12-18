package com.example.flashcardck;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.appcompat.app.AppCompatActivity;

import com.example.flashcardck.api.VocabModel;

import java.util.ArrayList;
import java.util.List;

public class FlashcardActivity extends AppCompatActivity {

    private TextView textViewCardNumber;
    private View cardFront, cardBack;
    private TextView textViewFrontWord, textViewBackContent;
    private ImageView imageViewStar, imageViewStarBack;
    private boolean isFlipped = false;
    private boolean isFavorite = false;
    private int currentCard = 1;
    private int totalCards = 0;
    private String setTitle = "";
    private int topicId = -1;
    private String topicName = "";
    private List<VocabModel> vocabulary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flashcard);

        // Get data from intent
        Intent intent = getIntent();
        if (intent != null) {
            topicId = intent.getIntExtra("TOPIC_ID", -1);
            topicName = intent.getStringExtra("TOPIC_NAME");
            setTitle = intent.getStringExtra("set_title");
            
            if (topicName == null && setTitle != null) {
                topicName = setTitle;
            }
            if (setTitle == null) {
                setTitle = topicName != null ? topicName : "";
            }
        }

        // Map setTitle to topicId nếu chưa có topicId
        if (topicId == -1 && setTitle != null) {
            if (setTitle.equalsIgnoreCase("Động vật") || setTitle.equalsIgnoreCase("Dong vat")) {
                topicId = 1;
                topicName = "Động vật";
            } else if (setTitle.equalsIgnoreCase("Gia đình")) {
                topicId = 1; // Map tạm thời cho Gia đình
                topicName = "Gia đình";
            } else if (setTitle.equalsIgnoreCase("Từ vựng tiếng Anh cơ bản")) {
                topicId = 2;
                topicName = "Từ vựng tiếng Anh cơ bản";
            } else if (setTitle.equalsIgnoreCase("Thể thao")) {
                topicId = 3;
                topicName = "Thể thao";
            }
        }

        vocabulary = new ArrayList<>();

        // Initialize views
        textViewCardNumber = findViewById(R.id.textViewCardNumber);
        cardFront = findViewById(R.id.cardFront);
        cardBack = findViewById(R.id.cardBack);
        textViewFrontWord = findViewById(R.id.textViewFrontWord);
        textViewBackContent = findViewById(R.id.textViewBackContent);
        imageViewStar = findViewById(R.id.imageViewStar);
        imageViewStarBack = findViewById(R.id.imageViewStarBack);

        // Luôn load từ vựng local theo chủ đề (không dùng backend)
        loadLocalVocabulary();

        // Back button
        findViewById(R.id.imageViewBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Dropdown menu
        findViewById(R.id.layoutFlashcardHeader).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(FlashcardActivity.this, "Chọn chế độ học", Toast.LENGTH_SHORT).show();
            }
        });

        // Flip card - click on card content areas
        View cardFrontContent = findViewById(R.id.cardFrontContent);
        View cardBackContent = findViewById(R.id.cardBackContent);
        
        if (cardFrontContent != null) {
            cardFrontContent.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    flipCard();
                }
            });
        }
        
        if (cardBackContent != null) {
            cardBackContent.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    flipCard();
                }
            });
        }
        
        // Also allow clicking on the card container itself
        findViewById(R.id.cardContainer).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                flipCard();
            }
        });

        // Show hint - prevent event propagation
        findViewById(R.id.layoutShowHint).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.setClickable(true);
                Toast.makeText(FlashcardActivity.this, "Hiển thị gợi ý", Toast.LENGTH_SHORT).show();
            }
        });

        // Favorite/Star
        View.OnClickListener starClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isFavorite = !isFavorite;
                int resId = isFavorite ? R.drawable.ic_star_filled : R.drawable.ic_star_outline;
                imageViewStar.setImageResource(resId);
                imageViewStarBack.setImageResource(resId);
            }
        };
        imageViewStar.setOnClickListener(starClickListener);
        imageViewStarBack.setOnClickListener(starClickListener);

        // Navigation buttons
        findViewById(R.id.buttonPrevious).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentCard > 1) {
                    currentCard--;
                    updateCard();
                    resetCard();
                }
            }
        });

        findViewById(R.id.buttonNext).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentCard < totalCards) {
                    currentCard++;
                    updateCard();
                    resetCard();
                }
            }
        });

        // Play button
        findViewById(R.id.imageViewPlay).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(FlashcardActivity.this, "Phát âm", Toast.LENGTH_SHORT).show();
            }
        });

        // Fullscreen button
        findViewById(R.id.imageViewFullscreen).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(FlashcardActivity.this, "Toàn màn hình", Toast.LENGTH_SHORT).show();
            }
        });

        // Nút quản lý từ vựng
        View btnManageVocab = findViewById(R.id.btnManageVocab);
        if (btnManageVocab != null) {
            btnManageVocab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (topicId == -1) {
                        Toast.makeText(FlashcardActivity.this, "Vui lòng chọn chủ đề từ danh sách để quản lý từ vựng", Toast.LENGTH_LONG).show();
                        return;
                    }
                    
                    // Mở màn hình quản lý từ vựng
                    Intent manageIntent = new Intent(FlashcardActivity.this, ManageVocabActivity.class);
                    manageIntent.putExtra("TOPIC_ID", topicId);
                    manageIntent.putExtra("TOPIC_NAME", topicName != null ? topicName : setTitle);
                    startActivity(manageIntent);
                }
            });
        }
    }

    private void loadLocalVocabulary() {
        // Load vocabulary based on set title
        List<VocabularyHelper.Question> localVocab;
        if (setTitle != null) {
            if (setTitle.equalsIgnoreCase("Động vật") || setTitle.equalsIgnoreCase("Dong vat")) {
                localVocab = VocabularyHelper.getAnimalVocabulary();
            } else if (setTitle.equalsIgnoreCase("Gia đình")) {
                localVocab = VocabularyHelper.getFamilyVocabulary();
            } else if (setTitle.equalsIgnoreCase("Từ vựng tiếng Anh cơ bản")) {
                localVocab = VocabularyHelper.getBasicEnglishVocabulary();
            } else if (setTitle.equalsIgnoreCase("Thể thao")) {
                localVocab = VocabularyHelper.getSportsVocabulary();
            } else {
                localVocab = VocabularyHelper.getDefaultVocabulary();
            }
        } else {
            localVocab = VocabularyHelper.getDefaultVocabulary();
        }
        
        // Convert to VocabModel format
        vocabulary.clear();
        for (VocabularyHelper.Question q : localVocab) {
            VocabModel vocab = new VocabModel();
            vocab.english_word = q.term;
            vocab.correct_meaning = q.translation;
            if (q.options != null && q.options.length >= 3) {
                vocab.wrong_option1 = q.options[0];
                vocab.wrong_option2 = q.options[1];
                vocab.wrong_option3 = q.options[2];
            } else {
                vocab.wrong_option1 = "Option 1";
                vocab.wrong_option2 = "Option 2";
                vocab.wrong_option3 = "Option 3";
            }
            vocabulary.add(vocab);
        }
        totalCards = vocabulary.size();
        updateCard();
    }

    private void updateCard() {
        textViewCardNumber.setText(currentCard + "/" + totalCards);
        
        if (vocabulary != null && vocabulary.size() > 0) {
            int index = (currentCard - 1) % vocabulary.size();
            VocabModel vocab = vocabulary.get(index);
            textViewFrontWord.setText(vocab.english_word);
            textViewBackContent.setText(vocab.correct_meaning);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload vocabulary when returning từ các màn hình khác (dùng dữ liệu local)
        loadLocalVocabulary();
    }

    private void flipCard() {
        View visibleCard = isFlipped ? cardBack : cardFront;
        View invisibleCard = isFlipped ? cardFront : cardBack;
        
        // Create rotation animation
        ObjectAnimator flipOut = ObjectAnimator.ofFloat(visibleCard, "rotationY", 0f, 90f);
        flipOut.setDuration(200);
        flipOut.setInterpolator(new AccelerateDecelerateInterpolator());
        
        ObjectAnimator flipIn = ObjectAnimator.ofFloat(invisibleCard, "rotationY", -90f, 0f);
        flipIn.setDuration(200);
        flipIn.setInterpolator(new AccelerateDecelerateInterpolator());
        
        flipOut.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                visibleCard.setVisibility(View.GONE);
                invisibleCard.setVisibility(View.VISIBLE);
                flipIn.start();
            }
        });
        
        flipOut.start();
        isFlipped = !isFlipped;
    }

    private void resetCard() {
        isFlipped = false;
        cardFront.setVisibility(View.VISIBLE);
        cardBack.setVisibility(View.GONE);
    }
}

