package com.example.uriapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private EditText etInput;
    private RadioGroup rgOptions;

    // Проверки
    private static final Pattern URL_PATTERN = Pattern.compile("^(https?://)[a-zA-Z0-9\\-\\.]+\\.[a-zA-Z]{2,}(/\\S*)?$");
    private static final Pattern GEO_PATTERN = Pattern.compile("^-?\\d+(\\.\\d+)?[\\s,]+-?\\d+(\\.\\d+)?$");
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^(\\+7|8)(\\d{10}|\\-\\d{3}\\-\\d{3}\\-\\d{2}\\-\\d{2}|\\s?\\d{3}\\s?\\d{3}\\s?\\d{2}\\s?\\d{2})$"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etInput = findViewById(R.id.etInput);
        rgOptions = findViewById(R.id.rgOptions);
    }

    public void onResetClick(View view) {
        etInput.setText("");
        rgOptions.clearCheck();
        Toast.makeText(this, "Поля очищены", Toast.LENGTH_SHORT).show();
    }

    public void onCallClick(View view) {
        String input = etInput.getText().toString().trim();

        if (TextUtils.isEmpty(input)) {
            Toast.makeText(this, "Введите данные", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedId = rgOptions.getCheckedRadioButtonId();

        if (selectedId != -1) {
            RadioButton rb = findViewById(selectedId);
            String type = rb.getText().toString();

            if (type.equals("Веб-адрес")) {
                if (URL_PATTERN.matcher(input).matches()) openUrl(input);
                else Toast.makeText(this, "Неверный ввод или выбор", Toast.LENGTH_SHORT).show();
            } else if (type.equals("Геоточка")) {
                if (GEO_PATTERN.matcher(input).matches()) openGeo(input);
                else Toast.makeText(this, "Неверный ввод или выбор", Toast.LENGTH_SHORT).show();
            } else if (type.equals("Телефон")) {
                if (PHONE_PATTERN.matcher(input).matches()) dialPhone(input);
                else Toast.makeText(this, "Неверный ввод или выбор", Toast.LENGTH_SHORT).show();
            }
        } else {
            if (URL_PATTERN.matcher(input).matches()) openUrl(input);
            else if (GEO_PATTERN.matcher(input).matches()) openGeo(input);
            else if (PHONE_PATTERN.matcher(input).matches()) dialPhone(input);
            else Toast.makeText(this, "Неверный ввод", Toast.LENGTH_SHORT).show();
        }
    }

    private void openUrl(String url) {
        if (!url.startsWith("http")) url = "https://" + url;
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        try { startActivity(intent); } catch (Exception e) { Toast.makeText(this, "Нет браузера", Toast.LENGTH_SHORT).show(); }
    }

    private void openGeo(String geoPoint) {
        String[] coords = geoPoint.split("[\\s,]+");
        String lat = coords[0];
        String lng = coords[1];
        String geoUriString = "geo:" + lat + "," + lng + "?q=" + lat + "," + lng;
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(geoUriString));
        try { startActivity(intent); } catch (Exception e) {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + lat + "," + lng));
            startActivity(browserIntent);
        }
    }

    private void dialPhone(String phone) {
        Toast.makeText(this, "Осуществляю звонок по телефону " + phone, Toast.LENGTH_LONG).show();
    }
}