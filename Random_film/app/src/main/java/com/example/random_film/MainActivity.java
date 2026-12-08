package com.example.random_film;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private MaterialButton btnRandom, btnReset, btnClearRatings, btnStartOver;
    private TextView tvResult, tvStatus;
    private ImageView ivPoster, ivBackground;
    private View scrim;
    private CardView cardMovie;
    private LinearLayout layoutRating, layoutBottomButtons;
    private MaterialButton[] ratingButtons = new MaterialButton[5];

    private List<Movie> allMovies = new ArrayList<>();
    private List<Movie> availableMovies = new ArrayList<>();
    private List<Movie> watchedMovies = new ArrayList<>();
    private Movie currentMovie = null;

    private Handler handler = new Handler(Looper.getMainLooper());
    private boolean isAnimating = false;
    private Random random = new Random();
    private boolean showingHistory = false;

    private SharedPreferences prefs;
    private static final String PREF_NAME = "MovieAppPrefs";
    private static final String KEY_WATCHED = "watched_movies";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnRandom = findViewById(R.id.btn_random);
        btnReset = findViewById(R.id.btn_reset);
        btnClearRatings = findViewById(R.id.btn_clear_ratings);
        btnStartOver = findViewById(R.id.btn_start_over);
        layoutBottomButtons = findViewById(R.id.layout_bottom_buttons);

        tvResult = findViewById(R.id.tv_result);
        tvStatus = findViewById(R.id.tv_status);
        ivPoster = findViewById(R.id.iv_poster);
        ivBackground = findViewById(R.id.iv_background);
        scrim = findViewById(R.id.scrim);
        cardMovie = findViewById(R.id.card_movie);
        layoutRating = findViewById(R.id.layout_rating);

        ratingButtons[0] = findViewById(R.id.btn_rate_1);
        ratingButtons[1] = findViewById(R.id.btn_rate_2);
        ratingButtons[2] = findViewById(R.id.btn_rate_3);
        ratingButtons[3] = findViewById(R.id.btn_rate_4);
        ratingButtons[4] = findViewById(R.id.btn_rate_5);

        prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        loadMoviesFromJson();
        loadWatchedMovies();
        prepareAvailableMovies();

        resetBackground();

        
        tvStatus.setTextColor(ContextCompat.getColor(this, R.color.text_dark));

        btnRandom.setOnClickListener(v -> {
            if (showingHistory) {
                resetApp();
            } else {
                startSelection();
            }
        });

        btnReset.setOnClickListener(v -> showWatchedList());

        btnClearRatings.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            watchedMovies.clear();
            prepareAvailableMovies();
            Toast.makeText(this, "Все оценки удалены!", Toast.LENGTH_SHORT).show();
            resetApp();
        });

        btnStartOver.setOnClickListener(v -> {
            prepareAvailableMovies();
            Toast.makeText(this, "Показ обновлен!", Toast.LENGTH_SHORT).show();
            resetApp();
        });

        updateBottomButtonsVisibility();
    }

    private void setBlurredBackground(int drawableResId) {
        try {
            Bitmap image = BitmapFactory.decodeResource(getResources(), drawableResId);
            int width = Math.min(image.getWidth(), 400);
            int height = Math.min(image.getHeight(), 400);
            Bitmap scaledImage = Bitmap.createScaledBitmap(image, width, height, false);

            Bitmap blurredBitmap = Bitmap.createBitmap(scaledImage);
            RenderScript rs = RenderScript.create(this);
            ScriptIntrinsicBlur blurScript = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs));
            Allocation input = Allocation.createFromBitmap(rs, scaledImage);
            Allocation output = Allocation.createFromBitmap(rs, blurredBitmap);

            blurScript.setRadius(20f);
            blurScript.setInput(input);
            blurScript.forEach(output);
            output.copyTo(blurredBitmap);

            ivBackground.setImageBitmap(blurredBitmap);
            rs.destroy();
        } catch (Exception e) {
            e.printStackTrace();
            ivBackground.setImageResource(drawableResId);
        }
    }

    private void resetBackground() {
        ivBackground.setImageDrawable(null);
        scrim.setVisibility(View.GONE);
    }

    private void updateBottomButtonsVisibility() {
        if (availableMovies.isEmpty() || showingHistory) {
            layoutBottomButtons.setVisibility(View.VISIBLE);
        } else {
            layoutBottomButtons.setVisibility(View.GONE);
        }
    }

    private void loadWatchedMovies() {
        String json = prefs.getString(KEY_WATCHED, "");
        if (!json.isEmpty()) {
            Type listType = new TypeToken<ArrayList<Movie>>(){}.getType();
            watchedMovies = new Gson().fromJson(json, listType);
        }
    }

    private void saveWatchedMovies() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_WATCHED, new Gson().toJson(watchedMovies));
        editor.apply();
    }

    private void prepareAvailableMovies() {
        availableMovies.clear();
        for (Movie m : allMovies) {
            boolean isWatched = false;
            for (Movie wm : watchedMovies) {
                if (wm.getTitle().equals(m.getTitle()) && wm.getYear() == m.getYear()) {
                    isWatched = true;
                    break;
                }
            }
            if (!isWatched) {
                availableMovies.add(m);
            }
        }
        Collections.shuffle(availableMovies);
    }

    private void resetApp() {
        showingHistory = false;
        currentMovie = null;
        cardMovie.setVisibility(View.GONE);
        layoutRating.setVisibility(View.GONE);
        tvStatus.setVisibility(View.VISIBLE);
        resetBackground();

        
        tvStatus.setTextColor(ContextCompat.getColor(this, R.color.text_dark));

        if (availableMovies.isEmpty() && !allMovies.isEmpty()) {
            tvStatus.setText("Предложил все, что вы не смотрели\nСбросьте оценки или загляните в список.");
        } else {
            tvStatus.setText("Нажмите кнопку, чтобы выбрать фильм");
        }

        btnRandom.setText("СЛУЧАЙНЫЙ ФИЛЬМ");
        btnReset.setText("МОИ ОЦЕНКИ");
        btnReset.setEnabled(true);

        updateBottomButtonsVisibility();
    }

    private void showWatchedList() {
        if (isAnimating) return;

        showingHistory = true;
        cardMovie.setVisibility(View.GONE);
        layoutRating.setVisibility(View.GONE);
        tvStatus.setVisibility(View.VISIBLE);
        btnRandom.setText("НАЗАД К ВЫБОРУ");
        resetBackground();

        
        tvStatus.setTextColor(ContextCompat.getColor(this, R.color.text_dark));

        if (watchedMovies.isEmpty()) {
            tvStatus.setText("Вы пока ничего не оценили.");
        } else {
            StringBuilder historyText = new StringBuilder("ПРОСМОТРЕННО\n\n");
            for (Movie m : watchedMovies) {
                historyText.append(m.getTitle())
                        .append(" (").append(m.getYear()).append(") - Оценка: ")
                        .append(m.getRating()).append("\n");
            }
            tvStatus.setText(historyText.toString());
        }

        updateBottomButtonsVisibility();
    }

    private void loadMoviesFromJson() {
        try {
            InputStream stream = getAssets().open("movies.json");
            Reader reader = new InputStreamReader(stream);
            Gson gson = new Gson();
            Type listType = new TypeToken<ArrayList<Movie>>(){}.getType();
            allMovies = gson.fromJson(reader, listType);
            stream.close();
        } catch (Exception e) {
            e.printStackTrace();
            tvStatus.setText("Ошибка загрузки данных.");
        }
    }

    private void startSelection() {
        if (isAnimating) return;

        if (availableMovies.isEmpty()) {
            Toast.makeText(this, "Больше нет доступных фильмов!", Toast.LENGTH_SHORT).show();
            showWatchedList();
            return;
        }

        tvStatus.setVisibility(View.GONE);

        if (currentMovie != null) {
            Animation fadeOut = AnimationUtils.loadAnimation(this, android.R.anim.fade_out);
            fadeOut.setDuration(300);
            fadeOut.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    cardMovie.setVisibility(View.GONE);
                    layoutRating.setVisibility(View.GONE);
                    loadNextMovie();
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
            cardMovie.startAnimation(fadeOut);
            currentMovie = null;
        } else {
            loadNextMovie();
        }
    }

    private void loadNextMovie() {
        isAnimating = true;
        btnRandom.setEnabled(false);
        btnReset.setEnabled(false);
        tvStatus.setVisibility(View.GONE);
        cardMovie.setVisibility(View.INVISIBLE);
        layoutRating.setVisibility(View.GONE);

        handler.postDelayed(() -> {
            int index = random.nextInt(availableMovies.size());
            currentMovie = availableMovies.remove(index);

            displayMovieData(currentMovie);
            cardMovie.setVisibility(View.VISIBLE);
            scrim.setVisibility(View.VISIBLE);

            Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
            fadeIn.setDuration(500);
            cardMovie.startAnimation(fadeIn);

            layoutRating.setVisibility(View.VISIBLE);
            setupRatingButtons();

            isAnimating = false;
            btnRandom.setEnabled(true);
            btnReset.setEnabled(true);

            if (availableMovies.isEmpty()) {
                updateBottomButtonsVisibility();
            }
        }, 300);
    }

    private void setupRatingButtons() {
        for (int i = 0; i < 5; i++) {
            final int score = i + 1;
            ratingButtons[i].setOnClickListener(v -> {
                if (currentMovie != null) {
                    currentMovie.setRating(score);
                    watchedMovies.add(currentMovie);
                    saveWatchedMovies();

                    Toast.makeText(this, "Оценка " + score + " сохранена!", Toast.LENGTH_SHORT).show();

                    Animation fadeOut = AnimationUtils.loadAnimation(this, android.R.anim.fade_out);
                    fadeOut.setDuration(300);
                    fadeOut.setAnimationListener(new Animation.AnimationListener() {
                        @Override
                        public void onAnimationStart(Animation animation) {}

                        @Override
                        public void onAnimationEnd(Animation animation) {
                            cardMovie.setVisibility(View.GONE);
                            layoutRating.setVisibility(View.GONE);
                            resetBackground();

                            if (!availableMovies.isEmpty()) {
                                tvStatus.setVisibility(View.VISIBLE);
                                // После оценки текст снова на светлом фоне -> ЧЕРНЫЙ
                                tvStatus.setTextColor(ContextCompat.getColor(MainActivity.this, R.color.text_dark));
                                tvStatus.setText("Оценка сохранена. Выберите следующий фильм.");
                            } else {
                                tvStatus.setVisibility(View.GONE);
                            }
                        }

                        @Override
                        public void onAnimationRepeat(Animation animation) {}
                    });
                    cardMovie.startAnimation(fadeOut);

                    currentMovie = null;
                    updateBottomButtonsVisibility();
                }
            });
        }
    }

    private void displayMovieData(Movie movie) {
        tvResult.setText(
                movie.getTitle() + " (" + movie.getYear() + ")\n" +
                        "Жанр: " + movie.getGenre() + "\n" +
                        "Длительность: " + movie.getDuration() + "\n\n" +
                        movie.getDescription()
        );

        if (movie.getImage() != null && !movie.getImage().isEmpty()) {
            int resId = getResources().getIdentifier(movie.getImage(), "drawable", getPackageName());
            if (resId != 0) {
                ivPoster.setImageResource(resId);
                setBlurredBackground(resId);
            } else {
                ivPoster.setImageResource(android.R.drawable.ic_menu_gallery);
                resetBackground();
            }
        } else {
            ivPoster.setImageResource(android.R.drawable.ic_menu_gallery);
            resetBackground();
        }
    }
}