package com.example.listofpipl;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private ListView listView;
    private Button btnAdd;
    private EditText etName, etSurname;
    private ArrayList<String> peopleList;
    private ArrayAdapter<String> adapter;
    private String[] firstNames;
    private String[] lastNames;
    private Random random = new Random();
    private int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.listView);
        btnAdd = findViewById(R.id.btnAddRandom);
        etName = findViewById(R.id.etName);
        etSurname = findViewById(R.id.etSurname);

        firstNames = getResources().getStringArray(R.array.first_names);
        lastNames = getResources().getStringArray(R.array.last_names);

        peopleList = new ArrayList<>();

        // Получаем цвета из ресурсов один раз
        final int colorSelected = ContextCompat.getColor(this, R.color.colorItemSelected);
        final int colorDefault = ContextCompat.getColor(this, R.color.colorItemBackground);

        // Адаптер с выделением
        adapter = new ArrayAdapter<String>(this, R.layout.item_list, R.id.tvFullName, peopleList) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);

                if (position == selectedPosition) {
                    view.setBackgroundColor(colorSelected);
                } else {
                    view.setBackgroundColor(colorDefault);
                }
                return view;
            }
        };

        listView.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> addPerson());

        listView.setOnItemClickListener((parent, view, position, id) -> {
            selectedPosition = position;
            adapter.notifyDataSetChanged();
        });

        addPerson();
        addPerson();
    }

    private void addPerson() {
        String inputSurname = etSurname.getText().toString().trim();
        String inputName = etName.getText().toString().trim();
        String fullName;

        if (inputName.isEmpty() || inputSurname.isEmpty()) {
            String randomName = firstNames[random.nextInt(firstNames.length)];
            String randomSurname = lastNames[random.nextInt(lastNames.length)];
            fullName = randomSurname + " " + randomName;
        } else {
            String formattedName = capitalize(inputName);
            String formattedSurname = capitalize(inputSurname);
            fullName = formattedSurname + " " + formattedName;

            etName.setText("");
            etSurname.setText("");
        }

        peopleList.add(fullName);
        adapter.notifyDataSetChanged();
        listView.setSelection(peopleList.size() - 1);
    }

    private String capitalize(String input) {
        if (input == null || input.isEmpty()) return input;
        return input.substring(0, 1).toUpperCase() + input.substring(1).toLowerCase();
    }
}