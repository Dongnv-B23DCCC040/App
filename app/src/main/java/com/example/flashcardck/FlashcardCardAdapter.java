package com.example.flashcardck;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class FlashcardCardAdapter extends RecyclerView.Adapter<FlashcardCardAdapter.CardViewHolder> {

    private List<FlashcardCard> cardList;
    private OnCardDeleteListener deleteListener;

    public interface OnCardDeleteListener {
        void onDelete(int position);
    }

    public FlashcardCardAdapter(OnCardDeleteListener listener) {
        this.cardList = new ArrayList<>();
        this.deleteListener = listener;
        // Thêm 2 thẻ mặc định
        cardList.add(new FlashcardCard());
        cardList.add(new FlashcardCard());
    }

    @NonNull
    @Override
    public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_flashcard_card, parent, false);
        return new CardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CardViewHolder holder, int position) {
        FlashcardCard card = cardList.get(position);
        holder.bind(card, position);
    }

    @Override
    public int getItemCount() {
        return cardList.size();
    }

    public void addCard() {
        cardList.add(new FlashcardCard());
        notifyItemInserted(cardList.size() - 1);
    }

    public void removeCard(int position) {
        if (cardList.size() > 1) {
            cardList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, cardList.size());
        }
    }

    public List<FlashcardCard> getAllCards() {
        return cardList;
    }

    class CardViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewCardNumber;
        private TextInputEditText editTextTerm;
        private TextInputEditText editTextPhonetic;
        private TextInputEditText editTextDefinition;
        private TextInputEditText editTextExample;
        private ImageView imageViewDeleteCard;

        public CardViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewCardNumber = itemView.findViewById(R.id.textViewCardNumber);
            editTextTerm = itemView.findViewById(R.id.editTextTerm);
            editTextPhonetic = itemView.findViewById(R.id.editTextPhonetic);
            editTextDefinition = itemView.findViewById(R.id.editTextDefinition);
            editTextExample = itemView.findViewById(R.id.editTextExample);
            imageViewDeleteCard = itemView.findViewById(R.id.imageViewDeleteCard);
        }

        public void bind(FlashcardCard card, int position) {
            textViewCardNumber.setText(String.valueOf(position + 1));
            
            editTextTerm.setText(card.getTerm());
            editTextPhonetic.setText(card.getPhonetic());
            editTextDefinition.setText(card.getDefinition());
            editTextExample.setText(card.getExample());

            // Lưu dữ liệu khi người dùng nhập
            editTextTerm.setOnFocusChangeListener((v, hasFocus) -> {
                if (!hasFocus) {
                    card.setTerm(editTextTerm.getText().toString());
                }
            });

            editTextPhonetic.setOnFocusChangeListener((v, hasFocus) -> {
                if (!hasFocus) {
                    card.setPhonetic(editTextPhonetic.getText().toString());
                }
            });

            editTextDefinition.setOnFocusChangeListener((v, hasFocus) -> {
                if (!hasFocus) {
                    card.setDefinition(editTextDefinition.getText().toString());
                }
            });

            editTextExample.setOnFocusChangeListener((v, hasFocus) -> {
                if (!hasFocus) {
                    card.setExample(editTextExample.getText().toString());
                }
            });

            // Xóa thẻ
            imageViewDeleteCard.setOnClickListener(v -> {
                if (cardList.size() > 1) {
                    deleteListener.onDelete(position);
                }
            });
        }
    }
}


