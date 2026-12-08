package com.example.airline_tickets;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private AutoCompleteTextView spinnerDeparture, spinnerArrival;
    private TextInputEditText etDepartureDate, etArrivalDate;
    private TextInputEditText etAdults, etChildren, etInfants;
    private Button btnBuy;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
    private Calendar departureCalendar = null;
    private Calendar arrivalCalendar = null;

    // Увеличенные лимиты
    private static final int MAX_ADULTS = 40;
    private static final int MAX_CHILDREN = 40;
    private static final int MAX_INFANTS = 10;
    private static final int MAX_TOTAL_PASSENGERS = 50;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerDeparture = findViewById(R.id.spinnerDeparture);
        spinnerArrival = findViewById(R.id.spinnerArrival);
        etDepartureDate = findViewById(R.id.etDepartureDate);
        etArrivalDate = findViewById(R.id.etArrivalDate);
        etAdults = findViewById(R.id.etAdults);
        etChildren = findViewById(R.id.etChildren);
        etInfants = findViewById(R.id.etInfants);
        btnBuy = findViewById(R.id.btnBuy);

        String[] cities = getResources().getStringArray(R.array.cities_array);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, cities);
        spinnerDeparture.setAdapter(adapter);
        spinnerArrival.setAdapter(adapter);

        etDepartureDate.setOnClickListener(v -> showDatePicker(true));
        etArrivalDate.setOnClickListener(v -> showDatePicker(false));

        btnBuy.setOnClickListener(v -> performSearch());
    }

    private void showDatePicker(final boolean isDeparture) {
        final Calendar calendar = Calendar.getInstance();
        if (isDeparture && departureCalendar != null) {
            calendar.setTimeInMillis(departureCalendar.getTimeInMillis());
        } else if (!isDeparture && arrivalCalendar != null) {
            calendar.setTimeInMillis(arrivalCalendar.getTimeInMillis());
        }

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                MainActivity.this,
                (view, year1, month1, dayOfMonth) -> {
                    Calendar selectedCal = Calendar.getInstance();
                    selectedCal.set(year1, month1, dayOfMonth);
                    String selectedDate = dayOfMonth + "." + (month1 + 1) + "." + year1;

                    if (isDeparture) {
                        departureCalendar = selectedCal;
                        etDepartureDate.setText(selectedDate);
                        ((TextInputLayout) etDepartureDate.getParent().getParent()).setError(null);
                    } else {
                        arrivalCalendar = selectedCal;
                        etArrivalDate.setText(selectedDate);
                        ((TextInputLayout) etArrivalDate.getParent().getParent()).setError(null);
                    }
                },
                year, month, day);

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void performSearch() {
        // Сброс ошибок
        ((TextInputLayout) spinnerDeparture.getParent().getParent()).setError(null);
        ((TextInputLayout) spinnerArrival.getParent().getParent()).setError(null);
        ((TextInputLayout) etDepartureDate.getParent().getParent()).setError(null);
        ((TextInputLayout) etArrivalDate.getParent().getParent()).setError(null);
        ((TextInputLayout) etAdults.getParent().getParent()).setError(null);
        ((TextInputLayout) etChildren.getParent().getParent()).setError(null);
        ((TextInputLayout) etInfants.getParent().getParent()).setError(null);

        String fromCity = spinnerDeparture.getText().toString().trim();
        String toCity = spinnerArrival.getText().toString().trim();
        String depDateStr = etDepartureDate.getText().toString().trim();
        String arrDateStr = etArrivalDate.getText().toString().trim();

        boolean isValid = true;

        // 1. Проверка городов
        if (fromCity.isEmpty() || toCity.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_city, Toast.LENGTH_SHORT).show();
            return;
        }

        if (fromCity.equals(toCity)) {
            ((TextInputLayout) spinnerArrival.getParent().getParent())
                    .setError(getString(R.string.error_same_city));
            isValid = false;
        }

        // 2. Проверка дат
        if (depDateStr.isEmpty() || arrDateStr.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_dates, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Date depDate = dateFormat.parse(depDateStr);
            Date arrDate = dateFormat.parse(arrDateStr);
            if (arrDate.before(depDate)) {
                ((TextInputLayout) etArrivalDate.getParent().getParent())
                        .setError(getString(R.string.error_date_order));
                isValid = false;
            }
        } catch (ParseException e) {
            e.printStackTrace();
            return;
        }

        // 3. Проверка пассажиров
        int adults = getIntFromEditText(etAdults);
        int children = getIntFromEditText(etChildren);
        int infants = getIntFromEditText(etInfants);

        if (adults < 1 || adults > MAX_ADULTS) {
            ((TextInputLayout) etAdults.getParent().getParent())
                    .setError(getString(R.string.error_adults_limit));
            isValid = false;
        }

        if (children < 0 || children > MAX_CHILDREN) {
            ((TextInputLayout) etChildren.getParent().getParent())
                    .setError(getString(R.string.error_children_limit));
            isValid = false;
        }

        if (infants < 0 || infants > MAX_INFANTS) {
            ((TextInputLayout) etInfants.getParent().getParent())
                    .setError(getString(R.string.error_infants_limit));
            isValid = false;
        }

        int totalPassengers = adults + children + infants;
        if (totalPassengers > MAX_TOTAL_PASSENGERS) {
            ((TextInputLayout) etAdults.getParent().getParent())
                    .setError(getString(R.string.error_total_limit));
            isValid = false;
        }

        if (infants > adults) {
            ((TextInputLayout) etInfants.getParent().getParent())
                    .setError(getString(R.string.error_infants_more_than_adults));
            isValid = false;
        }

        if (!isValid) {
            Toast.makeText(this, R.string.error_fix_form, Toast.LENGTH_SHORT).show();
            return;
        }

        String result = getString(R.string.success_search, fromCity, toCity, depDateStr, arrDateStr, adults, children, infants);
        Toast.makeText(this, result, Toast.LENGTH_LONG).show();
    }

    private int getIntFromEditText(TextInputEditText editText) {
        if (editText == null || editText.getText() == null) return 0;
        String text = editText.getText().toString().trim();
        if (text.isEmpty()) return 0;
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}