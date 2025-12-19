package com.example.flashcardck;

public class FlashcardCard {
    private String term = "";
    private String phonetic = "";
    private String definition = "";
    private String example = "";

    public FlashcardCard() {
    }

    public FlashcardCard(String term, String phonetic, String definition, String example) {
        this.term = term;
        this.phonetic = phonetic;
        this.definition = definition;
        this.example = example;
    }

    public String getTerm() {
        return term;
    }

    public void setTerm(String term) {
        this.term = term;
    }

    public String getPhonetic() {
        return phonetic;
    }

    public void setPhonetic(String phonetic) {
        this.phonetic = phonetic;
    }

    public String getDefinition() {
        return definition;
    }

    public void setDefinition(String definition) {
        this.definition = definition;
    }

    public String getExample() {
        return example;
    }

    public void setExample(String example) {
        this.example = example;
    }

    public boolean isEmpty() {
        return term.isEmpty() && phonetic.isEmpty() && definition.isEmpty() && example.isEmpty();
    }
}


