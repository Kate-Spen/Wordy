package com.Kate.Wordy;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class AddWordActivity extends AppCompatActivity {

    private EditText editTextWord;
    private TextView labelWord;
    private Button btnAdd, btnCancel;
    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_word);

        // Initialize views
        editTextWord = findViewById(R.id.editTextWord);
        labelWord = findViewById(R.id.labelWord);
        btnAdd = findViewById(R.id.btnAdd);
        btnCancel = findViewById(R.id.btnCancel);

        firebaseHelper = new FirebaseHelper();

        // Set up button listeners
        btnAdd.setOnClickListener(v -> addWord());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void addWord() {
        String word = editTextWord.getText().toString().trim();

        // Reset label color
        labelWord.setTextColor(Color.BLACK);

        // Validate input
        List<String> errors = validateWord(word);

        if (!errors.isEmpty()) {
            // Show errors
            labelWord.setTextColor(Color.parseColor("#800080")); // Purple
            String errorMessage = String.join(", ", errors);
            Toast.makeText(this, "Errors: " + errorMessage, Toast.LENGTH_LONG).show();
            return;
        }

        // Add to Firebase
        firebaseHelper.addWord(word, new FirebaseHelper.OnWordAddedListener() {
            @Override
            public void onSuccess() {
                Toast.makeText(AddWordActivity.this,
                        "Word added successfully!", Toast.LENGTH_SHORT).show();
                editTextWord.setText("");
                finish(); // Go back to main activity
            }

            @Override
            public void onFailure(String error) {
                labelWord.setTextColor(Color.parseColor("#800080"));
                Toast.makeText(AddWordActivity.this,
                        "Error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private List<String> validateWord(String word) {
        List<String> errors = new ArrayList<>();

        // Check if empty
        if (word.isEmpty()) {
            errors.add("Word cannot be empty");
        }

        // Check length
        if (word.length() != 5) {
            errors.add("Word must be exactly 5 characters");
        }

        // Check if only letters
        if (!word.matches("[a-zA-Z]+")) {
            errors.add("Word must contain only letters");
        }

        return errors;
    }
}
