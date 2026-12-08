package com.example.calc;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.math.BigDecimal;

public class MainActivity extends AppCompatActivity {

    private EditText firstField;
    private EditText secondField;
    private TextView resultValue;
    private TextView statusLabel;

    private final int colorSuccess = Color.parseColor("#F2B75A");
    private final int colorError   = Color.parseColor("#FF8A7A");
    private final int colorMuted   = Color.parseColor("#B79B85");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        firstField  = findViewById(R.id.firstNumber);
        secondField = findViewById(R.id.secondNumber);
        resultValue = findViewById(R.id.resultValue);
        statusLabel = findViewById(R.id.statusLabel);
        Button calcButton = findViewById(R.id.addButton);

        // Нажатие кнопки
        calcButton.setOnClickListener(v -> calculate());

        // Enter на клавиатуре = нажать «Сложить»
        secondField.setOnEditorActionListener((v, actionId, event) -> {
            calculate();
            return true;
        });

        // Живая валидация — сбрасываем ошибку при вводе
        attachLiveValidation(firstField);
        attachLiveValidation(secondField);
    }


    private void calculate() {
        String s1 = firstField.getText().toString().trim();
        String s2 = secondField.getText().toString().trim();

        // 1. Проверка непустых полей
        if (s1.isEmpty() && s2.isEmpty()) {
            showError("Оба поля пустые");
            return;
        }
        if (s1.isEmpty()) {
            showError("Первое поле пустое");
            return;
        }
        if (s2.isEmpty()) {
            showError("Второе поле пустое");
            return;
        }
        if (!isNumeric(s1) || !isNumeric(s2)) {
            showError("Введите корректные числа");
            return;
        }

        try {
            BigDecimal a = new BigDecimal(s1.replace(',', '.'));
            BigDecimal b = new BigDecimal(s2.replace(',', '.'));
            BigDecimal sum = a.add(b).stripTrailingZeros();

            String resultText = (sum.scale() <= 0)
                    ? sum.toBigInteger().toString()
                    : sum.toPlainString();

            showSuccess(resultText);
        } catch (NumberFormatException ex) {
            showError("Ошибка ввода числа");
        }
    }

    private void showSuccess(String value) {
        resultValue.setTextColor(colorSuccess);
        resultValue.setText(value);
        statusLabel.setTextColor(colorMuted);
        statusLabel.setText("Готово");
    }

    private void showError(String message) {
        resultValue.setTextColor(colorError);
        resultValue.setText("—");
        statusLabel.setTextColor(colorError);
        statusLabel.setText(message);
    }

    private boolean isNumeric(String str) {
        if (str == null || str.isEmpty()) return false;
        try {
            new BigDecimal(str.replace(',', '.'));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void attachLiveValidation(EditText field) {
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                if (statusLabel.getCurrentTextColor() == colorError) {
                    statusLabel.setTextColor(colorMuted);
                    statusLabel.setText(" ");
                }
            }
        });
    }

    private String simulate(String s1, String s2) {
        if (s1.isEmpty() && s2.isEmpty()) return "Оба поля пустые";
        if (s1.isEmpty()) return "Первое поле пустое";
        if (s2.isEmpty()) return "Второе поле пустое";
        return "OK";
    }
}