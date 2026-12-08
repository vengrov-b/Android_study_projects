package com.example.random_number;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etMin, etMax;
    private Button btnStart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        etMin = findViewById(R.id.etMin);
        etMax = findViewById(R.id.etMax);
        btnStart = findViewById(R.id.btnStart);

        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String minStr = etMin.getText().toString();
                String maxStr = etMax.getText().toString();

                int min = TextUtils.isEmpty(minStr) ? 0 : Integer.parseInt(minStr);
                int max = TextUtils.isEmpty(maxStr) ? 100 : Integer.parseInt(maxStr);

                if (min > max) {
                    int temp = min;
                    min = max;
                    max = temp;
                }

                Intent intent = new Intent(MainActivity.this, GameActivity.class);
                intent.putExtra("EXTRA_MIN", min);
                intent.putExtra("EXTRA_MAX", max);
                startActivity(intent);

                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        });
    }
}