package com.Kate.Wordy;
public class Word {
    private String word;

    public Word() {}

    public Word(String word) {
        this.word = word.toLowerCase();
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }
}
