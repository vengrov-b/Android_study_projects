package com.example.random_number;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity {

    private TextView tvQuestion;
    private Button btnMore, btnLess, btnRestart;

    private int min, max;
    private int guess;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        tvQuestion = findViewById(R.id.tvQuestion);
        btnMore = findViewById(R.id.btnMore);
        btnLess = findViewById(R.id.btnLess);
        btnRestart = findViewById(R.id.btnRestart);

        min = getIntent().getIntExtra("EXTRA_MIN", 0);
        max = getIntent().getIntExtra("EXTRA_MAX", 100);

        makeGuess();

        btnMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                min = guess + 1;
                makeGuess();
            }
        });

        btnLess.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                max = guess;
                makeGuess();
            }
        });

        btnRestart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(GameActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
                // Анимация возврата (как будто уезжаем вправо)
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        });
    }

    private void makeGuess() {
        if (min == max) {
            // Игра закончена
            animateTextChange("Ваше число: " + min + "!");
            btnMore.setVisibility(View.GONE);
            btnLess.setVisibility(View.GONE);
            // Плавно показываем кнопку рестарта
            btnRestart.setVisibility(View.VISIBLE);
            btnRestart.setAlpha(0f);
            btnRestart.animate().alpha(1f).setDuration(500).start();
            return;
        }

        guess = min + (max - min) / 2;

        animateTextChange("Ваше число меньше либо равно " + guess + "?");
    }

    // Анимация текста
    private void animateTextChange(final String newText) {

        Animation fadeOut = AnimationUtils.loadAnimation(this, R.anim.fade_out);
        fadeOut.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {}

            @Override
            public void onAnimationEnd(Animation animation) {

                tvQuestion.setText(newText);
                // И запускаем анимацию появления
                Animation fadeIn = AnimationUtils.loadAnimation(GameActivity.this, R.anim.fade_in);
                tvQuestion.startAnimation(fadeIn);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {}
        });
        tvQuestion.startAnimation(fadeOut);
    }
}