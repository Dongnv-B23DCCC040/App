package com.example.flashcardck;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.flashcardck.api.VocabModel;

import java.util.List;

public class VocabAdapter extends RecyclerView.Adapter<VocabAdapter.VocabViewHolder> {
    private List<VocabModel> vocabList;
    private OnVocabClickListener listener;

    public interface OnVocabClickListener {
        void onEditClick(VocabModel vocab);
        void onDeleteClick(VocabModel vocab);
    }

    public VocabAdapter(List<VocabModel> vocabList, OnVocabClickListener listener) {
        this.vocabList = vocabList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VocabViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vocab, parent, false);
        return new VocabViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VocabViewHolder holder, int position) {
        VocabModel vocab = vocabList.get(position);
        holder.bind(vocab);
    }

    @Override
    public int getItemCount() {
        return vocabList.size();
    }

    class VocabViewHolder extends RecyclerView.ViewHolder {
        private TextView tvEnglishWord;
        private TextView tvCorrectMeaning;
        private TextView tvWrongOptions;
        private ImageButton btnEdit;
        private ImageButton btnDelete;

        public VocabViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEnglishWord = itemView.findViewById(R.id.tvEnglishWord);
            tvCorrectMeaning = itemView.findViewById(R.id.tvCorrectMeaning);
            tvWrongOptions = itemView.findViewById(R.id.tvWrongOptions);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(VocabModel vocab) {
            tvEnglishWord.setText(vocab.english_word);
            tvCorrectMeaning.setText("✓ " + vocab.correct_meaning);
            
            // Hiển thị các lựa chọn sai
            String wrongOptions = "Lựa chọn sai: " + vocab.wrong_option1 + ", " + 
                                 vocab.wrong_option2 + ", " + vocab.wrong_option3;
            tvWrongOptions.setText(wrongOptions);

            btnEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onEditClick(vocab);
                    }
                }
            });

            btnDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onDeleteClick(vocab);
                    }
                }
            });
        }
    }
}

