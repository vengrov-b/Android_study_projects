package com.example.colortiles;

import androidx.appcompat.app.AppCompatActivity;
import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "ColorTilesSolver";

    private int darkColor;
    private int brightColor;
    private View[][] tiles = new View[4][4];
    private Random random = new Random();
    private boolean isGameOver = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Resources r = getResources();
        darkColor = r.getColor(R.color.dark);
        brightColor = r.getColor(R.color.bright);

        initTiles();

        Button newGameButton = findViewById(R.id.new_game_button);
        newGameButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startNewGame();
            }
        });

        startNewGame();
    }

    private void initTiles() {
        tiles[0][0] = findViewById(R.id.t00);
        tiles[0][1] = findViewById(R.id.t01);
        tiles[0][2] = findViewById(R.id.t02);
        tiles[0][3] = findViewById(R.id.t03);

        tiles[1][0] = findViewById(R.id.t10);
        tiles[1][1] = findViewById(R.id.t11);
        tiles[1][2] = findViewById(R.id.t12);
        tiles[1][3] = findViewById(R.id.t13);

        tiles[2][0] = findViewById(R.id.t20);
        tiles[2][1] = findViewById(R.id.t21);
        tiles[2][2] = findViewById(R.id.t22);
        tiles[2][3] = findViewById(R.id.t23);

        tiles[3][0] = findViewById(R.id.t30);
        tiles[3][1] = findViewById(R.id.t31);
        tiles[3][2] = findViewById(R.id.t32);
        tiles[3][3] = findViewById(R.id.t33);

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                final View tile = tiles[i][j];
                tile.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!isGameOver) {
                            onClickTile(v);
                        }
                    }
                });
            }
        }
    }

    private void startNewGame() {
        isGameOver = false;

        // Все плитки — тёмные
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                tiles[i][j].setBackgroundColor(darkColor);
            }
        }

        // Делаем случайное количество случайных ходов (от 5 до 15)
        int moves = 5 + random.nextInt(11);
        for (int k = 0; k < moves; k++) {
            int x = random.nextInt(4);
            int y = random.nextInt(4);
            applyMove(x, y);
        }

        if (isAllSameColor()) {
            startNewGame();
            return;
        }

        // Выводим решение сразу при создании игры
        Log.i(TAG, "==================================================");
        Log.i(TAG, "Новая игра");
        printSolutionsToLog();
    }
    public void onClickTile(View v) {
        String tag = v.getTag().toString();
        int x = Integer.parseInt(String.valueOf(tag.charAt(0)));
        int y = Integer.parseInt(String.valueOf(tag.charAt(1)));

        applyMove(x, y);
        printSolutionsToLog();

        checkWin();
    }
    private void applyMove(int x, int y) {
        for (int i = 0; i < 4; i++) {
            if (i != y) changeColor(tiles[x][i]); // строка, кроме центра
            if (i != x) changeColor(tiles[i][y]); // столбец, кроме центра
        }
        changeColor(tiles[x][y]); // центр — один раз
    }

    public void changeColor(View v) {
        ColorDrawable d = (ColorDrawable) v.getBackground();
        if (d.getColor() == brightColor) {
            v.setBackgroundColor(darkColor);
        } else {
            v.setBackgroundColor(brightColor);
        }
    }

    private int colorOf(View v) {
        return ((ColorDrawable) v.getBackground()).getColor();
    }

    private boolean isAllSameColor() {
        int firstColor = colorOf(tiles[0][0]);
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                if (colorOf(tiles[i][j]) != firstColor) return false;
            }
        }
        return true;
    }

    private void checkWin() {
        if (isAllSameColor()) {
            isGameOver = true;
            Log.i(TAG, "=== ПОБЕДА! Игра выиграна. ===");
            Toast toast = Toast.makeText(this, "Поздравляем! Вы выиграли!", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.CENTER, 0, 0);
            toast.show();
        }
    }

    // Решатель в логах

    private void printSolutionsToLog() {
        int[][] cur = new int[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                cur[i][j] = (colorOf(tiles[i][j]) == brightColor) ? 1 : 0;
            }
        }

        // Решение для тёмного
        int[][] solveDark = solveForTarget(cur, 0);
        Log.i(TAG, "Решение для ТЁМНОГО: " + formatSolution(solveDark));

        // Решение для светлого
        int[][] solveBright = solveForTarget(cur, 1);
        Log.i(TAG, "Решение для СВЕТЛОГО: " + formatSolution(solveBright));
    }

    private String formatSolution(int[][] solution) {
        if (solution == null) return "решения нет";

        List<String> clicks = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                if (solution[i][j] == 1) {
                    clicks.add("(" + (i + 1) + "," + (j + 1) + ")");
                }
            }
        }
        if (clicks.isEmpty()) return "уже собрано!";
        return clicks.toString();
    }

    // Решение методом Гаусса
    private int[][] solveForTarget(int[][] cur, int target) {
        final int N = 16;
        int[][] M = new int[N][N + 1];

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                int row = i * 4 + j;
                for (int k = 0; k < 4; k++) M[row][i * 4 + k] ^= 1;
                for (int k = 0; k < 4; k++) M[row][k * 4 + j] ^= 1;
                M[row][i * 4 + j] ^= 1;
                M[row][N] = cur[i][j] ^ target;
            }
        }

        int[] where = new int[N];
        Arrays.fill(where, -1);
        int r = 0;
        for (int col = 0; col < N && r < N; col++) {
            int sel = -1;
            for (int i = r; i < N; i++) {
                if (M[i][col] == 1) { sel = i; break; }
            }
            if (sel == -1) continue;
            int[] tmp = M[r]; M[r] = M[sel]; M[sel] = tmp;
            where[col] = r;
            for (int i = 0; i < N; i++) {
                if (i != r && M[i][col] == 1) {
                    for (int k = col; k <= N; k++) M[i][k] ^= M[r][k];
                }
            }
            r++;
        }

        for (int i = r; i < N; i++) {
            if (M[i][N] == 1) return null;
        }

        int[] x = new int[N];
        for (int col = 0; col < N; col++) {
            if (where[col] != -1) {
                x[col] = M[where[col]][N];
            }
        }

        int[][] c = new int[4][4];
        for (int i = 0; i < 4; i++)
            for (int j = 0; j < 4; j++)
                c[i][j] = x[i * 4 + j];
        return c;
    }
}