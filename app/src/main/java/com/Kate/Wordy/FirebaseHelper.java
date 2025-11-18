package com.Kate.Wordy;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FirebaseHelper {
    private DatabaseReference databaseReference;
    private static final String WORDS_PATH = "words";

    public FirebaseHelper() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference(WORDS_PATH);
    }

    // Add a word to Firebase
    public void addWord(String word, OnWordAddedListener listener) {
        String wordKey = word.toLowerCase();

        // Check if word already exists
        databaseReference.child(wordKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    listener.onFailure("Word already exists");
                } else {
                    databaseReference.child(wordKey).setValue(new Word(word))
                            .addOnSuccessListener(aVoid -> listener.onSuccess())
                            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                listener.onFailure(error.getMessage());
            }
        });
    }

    // Get random word
    public void getRandomWord(OnWordRetrievedListener listener) {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists() && snapshot.getChildrenCount() > 0) {
                    List<String> words = new ArrayList<>();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        Word word = child.getValue(Word.class);
                        if (word != null) {
                            words.add(word.getWord());
                        }
                    }

                    if (!words.isEmpty()) {
                        Random random = new Random();
                        String randomWord = words.get(random.nextInt(words.size()));
                        listener.onWordRetrieved(randomWord);
                    } else {
                        listener.onFailure("No words in database");
                    }
                } else {
                    listener.onFailure("No words in database");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                listener.onFailure(error.getMessage());
            }
        });
    }

    public interface OnWordAddedListener {
        void onSuccess();
        void onFailure(String error);
    }

    public interface OnWordRetrievedListener {
        void onWordRetrieved(String word);
        void onFailure(String error);
    }
}