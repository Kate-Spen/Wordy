package com.Kate.Wordy;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private static final int NUM_ROWS = 6;
    private static final int NUM_COLS = 5;

    private EditText[][] guessGrid;
    private LinearLayout[] rows;
    private TextView tvGameStatus;
    private Button btnSubmit, btnClear, btnRestart, btnAddWord;

    private FirebaseHelper firebaseHelper;
    private String targetWord;
    private int currentRow = 0;
    private boolean gameOver = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        tvGameStatus = findViewById(R.id.tvGameStatus);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnClear = findViewById(R.id.btnClear);
        btnRestart = findViewById(R.id.btnRestart);
        btnAddWord = findViewById(R.id.btnAddWord);

        firebaseHelper = new FirebaseHelper();

        // Initialize grid
        initializeGrid();

        // Set up buttons
        btnSubmit.setOnClickListener(v -> submitGuess());
        btnClear.setOnClickListener(v -> clearCurrentGame());
        btnRestart.setOnClickListener(v -> restartGame());
        btnAddWord.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddWordActivity.class);
            startActivity(intent);
        });

        // Start game
        loadNewWord();
    }

    private void initializeGrid() {
        guessGrid = new EditText[NUM_ROWS][NUM_COLS];
        rows = new LinearLayout[NUM_ROWS];

        int[] rowIds = {R.id.row1, R.id.row2, R.id.row3, R.id.row4, R.id.row5, R.id.row6};

        for (int i = 0; i < NUM_ROWS; i++) {
            rows[i] = findViewById(rowIds[i]);

            for (int j = 0; j < NUM_COLS; j++) {
                EditText editText = new EditText(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                );
                params.setMargins(4, 4, 4, 4);
                editText.setLayoutParams(params);
                editText.setMaxLines(1);
                editText.setInputType(InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
                editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(1)});
                editText.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                editText.setBackgroundColor(Color.LTGRAY);

                // Disable all rows except first
                editText.setEnabled(i == 0);

                guessGrid[i][j] = editText;
                rows[i].addView(editText);
            }
        }
    }

    private void loadNewWord() {
        tvGameStatus.setText("Loading word...");

        firebaseHelper.getRandomWord(new FirebaseHelper.OnWordRetrievedListener() {
            @Override
            public void onWordRetrieved(String word) {
                targetWord = word.toLowerCase();
                tvGameStatus.setText("Wordy Game - Guess the word!");
                Toast.makeText(MainActivity.this, "New game started!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(String error) {
                tvGameStatus.setText("Error loading word");
                Toast.makeText(MainActivity.this,
                        "Error: " + error + ". Please add words first.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void submitGuess() {
        if (gameOver || targetWord == null) {
            return;
        }

        // Get current guess
        StringBuilder guess = new StringBuilder();
        for (int j = 0; j < NUM_COLS; j++) {
            String letter = guessGrid[currentRow][j].getText().toString();
            if (letter.isEmpty()) {
                Toast.makeText(this, "Please fill all letters", Toast.LENGTH_SHORT).show();
                return;
            }
            guess.append(letter.toLowerCase());
        }

        // Check guess
        checkGuess(guess.toString());
    }

    private void checkGuess(String guess) {
        // Color the letters
        char[] guessChars = guess.toCharArray();
        char[] targetChars = targetWord.toCharArray();
        boolean[] used = new boolean[NUM_COLS];

        // First pass: mark correct positions (green)
        for (int i = 0; i < NUM_COLS; i++) {
            if (guessChars[i] == targetChars[i]) {
                guessGrid[currentRow][i].setBackgroundColor(Color.GREEN);
                used[i] = true;
            }
        }

        // Second pass: mark correct letters in wrong position (yellow)
        for (int i = 0; i < NUM_COLS; i++) {
            if (guessChars[i] != targetChars[i]) {
                boolean found = false;
                for (int j = 0; j < NUM_COLS; j++) {
                    if (!used[j] && guessChars[i] == targetChars[j]) {
                        guessGrid[currentRow][i].setBackgroundColor(Color.YELLOW);
                        used[j] = true;
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    guessGrid[currentRow][i].setBackgroundColor(Color.GRAY);
                }
            }
        }

        // Disable current row
        for (int j = 0; j < NUM_COLS; j++) {
            guessGrid[currentRow][j].setEnabled(false);
        }

        // Check win condition
        if (guess.equals(targetWord)) {
            gameOver = true;
            tvGameStatus.setText("You Won! The word was: " + targetWord.toUpperCase());
            Toast.makeText(this, "Congratulations! You guessed it!", Toast.LENGTH_LONG).show();
            return;
        }

        // Move to next row
        currentRow++;

        // Check loss condition
        if (currentRow >= NUM_ROWS) {
            gameOver = true;
            tvGameStatus.setText("Game Over! The word was: " + targetWord.toUpperCase());
            Toast.makeText(this, "Better luck next time!", Toast.LENGTH_LONG).show();
        } else {
            // Enable next row
            for (int j = 0; j < NUM_COLS; j++) {
                guessGrid[currentRow][j].setEnabled(true);
            }
        }
    }

    private void clearCurrentGame() {
        // Clear all guesses
        for (int i = 0; i < NUM_ROWS; i++) {
            for (int j = 0; j < NUM_COLS; j++) {
                guessGrid[i][j].setText("");
                guessGrid[i][j].setBackgroundColor(Color.LTGRAY);
                guessGrid[i][j].setEnabled(i == 0);
            }
        }

        currentRow = 0;
        gameOver = false;
        tvGameStatus.setText("Wordy Game - Guess the word!");
    }

    private void restartGame() {
        clearCurrentGame();
        loadNewWord();
    }
}