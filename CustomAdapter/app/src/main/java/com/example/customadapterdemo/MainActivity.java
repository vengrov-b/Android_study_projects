package com.example.customadapterdemo;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;

import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

public class MainActivity extends AppCompatActivity {

    UserListAdapter adapter;
    ListView listView;
    ArrayList<User> users;
    FloatingActionButton fabScrollToTop;

    private String tempAvatarUri = null;
    private int editingPosition = -1;
    private ImageView ivPreviewAvatarDialog = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        com.google.android.material.appbar.MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        listView = findViewById(R.id.list);
        listView.setDivider(null);
        listView.setDividerHeight(0);
        fabScrollToTop = findViewById(R.id.fabScrollToTop);

        users = loadUsersFromJson();
        adapter = new UserListAdapter(this, users);
        listView.setAdapter(adapter);

        sortUsersByName();
        adapter.setGroupByLetters(true);

        setupListInteractions();
        setupScrollButton();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_sort) {
            PopupMenu popup = new PopupMenu(this, findViewById(R.id.action_sort), Gravity.END);
            popup.getMenu().add(Menu.NONE, 1, 1, "По имени");
            popup.getMenu().add(Menu.NONE, 2, 2, "По телефону");
            popup.getMenu().add(Menu.NONE, 3, 3, "По полу");

            popup.setOnMenuItemClickListener(menuItem -> {
                switch (menuItem.getItemId()) {
                    case 1:
                        sortUsersByName();
                        return true;
                    case 2:
                        Collections.sort(users, (u1, u2) -> u1.phoneNumber.compareTo(u2.phoneNumber));
                        adapter.setGroupByLetters(false);
                        adapter.rebuildList();
                        adapter.notifyDataSetChanged();
                        Toast.makeText(this, "Сортировка по телефону", Toast.LENGTH_SHORT).show();
                        return true;
                    case 3:
                        Collections.sort(users, (u1, u2) -> u1.sex.compareTo(u2.sex));
                        adapter.setGroupByLetters(false);
                        adapter.rebuildList();
                        adapter.notifyDataSetChanged();
                        Toast.makeText(this, "Сортировка по полу", Toast.LENGTH_SHORT).show();
                        return true;
                }
                return false;
            });
            popup.show();
            return true;
        } else if (id == R.id.action_add) {
            editingPosition = -1;
            showAddEditUserDialog(null);
            return true;
        } else if (id == R.id.action_delete) {
            if (adapter.getSelectedPosition() == -1) {
                Toast.makeText(this, "Сначала выберите пользователя", Toast.LENGTH_SHORT).show();
            } else {
                showDeleteConfirmDialog(adapter.getSelectedPosition());
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void sortUsersByName() {
        Collections.sort(users, (u1, u2) -> u1.name.compareToIgnoreCase(u2.name));
        adapter.setGroupByLetters(true);
        adapter.rebuildList();
        adapter.notifyDataSetChanged();
        Toast.makeText(this, "Сортировка по имени", Toast.LENGTH_SHORT).show();
    }

    private void setupListInteractions() {
        final GestureDetector gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onSingleTapConfirmed(MotionEvent e) {
                int position = listView.pointToPosition((int) e.getX(), (int) e.getY());
                if (position != AdapterView.INVALID_POSITION) {
                    Object item = adapter.getItem(position);
                    if (item instanceof User) {
                        User u = (User) item;
                        adapter.setSelectedPosition(users.indexOf(u));
                        adapter.notifyDataSetChanged();
                    }
                }
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                int position = listView.pointToPosition((int) e.getX(), (int) e.getY());
                if (position != AdapterView.INVALID_POSITION) {
                    Object item = adapter.getItem(position);
                    if (item instanceof User) {
                        User u = (User) item;
                        onUserDoubleClick(users.indexOf(u));
                    }
                }
                return true;
            }

            @Override
            public void onLongPress(MotionEvent e) {
                int position = listView.pointToPosition((int) e.getX(), (int) e.getY());
                if (position != AdapterView.INVALID_POSITION) {
                    Object item = adapter.getItem(position);
                    if (item instanceof User) {
                        User u = (User) item;
                        Intent intent = new Intent(Intent.ACTION_DIAL);
                        intent.setData(Uri.parse("tel:" + u.phoneNumber.replaceAll("[^0-9+]", "")));
                        startActivity(intent);
                    }
                }
            }
        });

        listView.setOnTouchListener(new View.OnTouchListener() {
            float downX = 0;
            float downY = 0;
            boolean isSwiping = false;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                gestureDetector.onTouchEvent(event);

                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = event.getX();
                        downY = event.getY();
                        isSwiping = false;
                        break;
                    case MotionEvent.ACTION_MOVE:
                        float deltaX = event.getX() - downX;
                        float deltaY = event.getY() - downY;

                        if (Math.abs(deltaX) > Math.abs(deltaY) && Math.abs(deltaX) > 150) {
                            isSwiping = true;
                            int position = listView.pointToPosition((int) event.getX(), (int) event.getY());
                            if (position != AdapterView.INVALID_POSITION) {
                                Object item = adapter.getItem(position);
                                if (item instanceof User) {
                                    int realPos = users.indexOf(item);
                                    showDeleteConfirmDialog(realPos);
                                    return true;
                                }
                            }
                        }
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        isSwiping = false;
                        break;
                }
                return false;
            }
        });
    }

    private void setupScrollButton() {
        listView.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {}
            @Override
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                if (firstVisibleItem > 5) fabScrollToTop.show();
                else fabScrollToTop.hide();
            }
        });
        fabScrollToTop.setOnClickListener(v -> listView.smoothScrollToPosition(0));
    }

    public void onUserDoubleClick(int position) {
        editingPosition = position;
        showAddEditUserDialog(users.get(position));
    }

    private void showAddEditUserDialog(User userToEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(userToEdit == null ? "Добавить пользователя" : "Редактировать пользователя");

        View view = getLayoutInflater().inflate(R.layout.dialog_add_user, null);
        builder.setView(view);

        TextInputLayout tilName = view.findViewById(R.id.tilName);
        TextInputLayout tilPhone = view.findViewById(R.id.tilPhone);
        EditText etName = view.findViewById(R.id.etName);
        EditText etPhone = view.findViewById(R.id.etPhone);
        RadioGroup rgSex = view.findViewById(R.id.rgSex);
        Button btnPickAvatar = view.findViewById(R.id.btnPickAvatar);

        // --- АВТО-ЗАГЛАВНАЯ БУКВА ПРИ ВВОДЕ ---
        etName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                String input = s.toString();
                if (input.length() > 0) {
                    String firstLetter = input.substring(0, 1);
                    String remaining = input.substring(1);
                    String capitalized = firstLetter.toUpperCase() + remaining;

                    if (!input.equals(capitalized)) {
                        etName.removeTextChangedListener(this);
                        etName.setText(capitalized);
                        etName.setSelection(capitalized.length());
                        etName.addTextChangedListener(this);
                    }
                }
            }
        });

        ivPreviewAvatarDialog = view.findViewById(R.id.ivPreviewAvatar);
        etPhone.addTextChangedListener(new PhoneMaskWatcher(etPhone));
        ivPreviewAvatarDialog.setImageDrawable(null);

        if (userToEdit != null) {
            etName.setText(userToEdit.name);
            etPhone.setText(userToEdit.phoneNumber);
            tempAvatarUri = userToEdit.avatarUri;
            if (userToEdit.sex == Sex.MAN) rgSex.check(R.id.rbMan);
            else if (userToEdit.sex == Sex.WOMAN) rgSex.check(R.id.rbWoman);
            else rgSex.check(R.id.rbUnknown);

            if (tempAvatarUri != null && !tempAvatarUri.isEmpty()) {
                ivPreviewAvatarDialog.setImageURI(Uri.parse(tempAvatarUri));
            }
        } else {
            tempAvatarUri = null;
            rgSex.check(R.id.rbMan);
            etPhone.setText("+7 ");
            etPhone.setSelection(etPhone.getText().length());
        }

        btnPickAvatar.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            startActivityForResult(intent, 100);
        });

        builder.setPositiveButton("Сохранить", null);
        builder.setNegativeButton("Отмена", null);

        AlertDialog dialog = builder.create();
        dialog.show();

        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (nightModeFlags == Configuration.UI_MODE_NIGHT_YES) {
            int accentColor = androidx.core.content.ContextCompat.getColor(this, R.color.colorSecondary);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(accentColor);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(accentColor);
        } else {
            int primaryColor = androidx.core.content.ContextCompat.getColor(this, R.color.colorPrimary);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(primaryColor);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(primaryColor);
        }

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();

            // Страховка: делаем первую букву заглавной перед сохранением
            if (name.length() > 0) {
                name = name.substring(0, 1).toUpperCase() + name.substring(1);
            }

            String phone = etPhone.getText().toString().trim();

            if (!name.matches("^[a-zA-Zа-яА-Я0-9]+$")) {
                tilName.setError("Только буквы и цифры, без пробелов!");
                return;
            } else {
                tilName.setError(null);
            }

            if (phone.length() < 18) {
                tilPhone.setError("Введите номер полностью");
                return;
            } else {
                tilPhone.setError(null);
            }

            Sex sex = Sex.UNKNOWN;
            int selectedId = rgSex.getCheckedRadioButtonId();
            if (selectedId == R.id.rbMan) sex = Sex.MAN;
            else if (selectedId == R.id.rbWoman) sex = Sex.WOMAN;

            if (editingPosition == -1) {
                users.add(new User(name, phone, sex, tempAvatarUri));
                Toast.makeText(this, "Пользователь добавлен", Toast.LENGTH_SHORT).show();
            } else {
                User u = users.get(editingPosition);
                u.name = name;
                u.phoneNumber = phone;
                u.sex = sex;
                u.avatarUri = tempAvatarUri;
                Toast.makeText(this, "Данные обновлены", Toast.LENGTH_SHORT).show();
            }

            adapter.rebuildList();
            adapter.notifyDataSetChanged();
            saveUsersToJson();
            dialog.dismiss();
        });

        dialog.setOnDismissListener(d -> ivPreviewAvatarDialog = null);
    }

    private class PhoneMaskWatcher implements TextWatcher {
        private final EditText editText;
        private boolean isUpdating;

        public PhoneMaskWatcher(EditText editText) { this.editText = editText; }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void afterTextChanged(Editable s) {
            if (isUpdating) return;
            isUpdating = true;

            String digits = s.toString().replaceAll("[^0-9]", "");
            if (digits.startsWith("7") || digits.startsWith("8")) digits = digits.substring(1);

            StringBuilder formatted = new StringBuilder("+7 ");
            int length = digits.length();
            if (length > 0) formatted.append("(");
            if (length > 0) formatted.append(digits.substring(0, Math.min(length, 3)));
            if (length >= 3) formatted.append(") ");
            if (length > 3) formatted.append(digits.substring(3, Math.min(length, 6)));
            if (length >= 6) formatted.append("-");
            if (length > 6) formatted.append(digits.substring(6, Math.min(length, 8)));
            if (length >= 8) formatted.append("-");
            if (length > 8) formatted.append(digits.substring(8, Math.min(length, 10)));

            editText.setText(formatted.toString());
            editText.setSelection(formatted.length());
            isUpdating = false;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                tempAvatarUri = uri.toString();
                if (ivPreviewAvatarDialog != null) ivPreviewAvatarDialog.setImageURI(uri);
                Toast.makeText(this, "Аватар выбран!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showDeleteConfirmDialog(int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Удаление")
                .setMessage("Вы уверены, что хотите удалить " + users.get(position).name + "?")
                .setPositiveButton("Да", (dialog, which) -> {
                    users.remove(position);
                    adapter.setSelectedPosition(-1);
                    adapter.rebuildList();
                    adapter.notifyDataSetChanged();
                    saveUsersToJson();
                    Toast.makeText(this, "Удалено", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Нет", null);

        AlertDialog dialog = builder.create();
        dialog.show();

        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (nightModeFlags == Configuration.UI_MODE_NIGHT_YES) {
            int accentColor = androidx.core.content.ContextCompat.getColor(this, R.color.colorSecondary);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(accentColor);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(accentColor);
        } else {
            int primaryColor = androidx.core.content.ContextCompat.getColor(this, R.color.colorPrimary);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(primaryColor);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(primaryColor);
        }
    }

    private ArrayList<User> loadUsersFromJson() {
        ArrayList<User> users = new ArrayList<>();
        try {
            InputStream is;
            File file = new File(getFilesDir(), "users_data.json");
            if (file.exists()) is = new FileInputStream(file);
            else is = getAssets().open("users.json");

            Scanner scanner = new Scanner(is).useDelimiter("\\A");
            String jsonString = scanner.hasNext() ? scanner.next() : "";
            scanner.close();
            is.close();

            JSONArray jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                String avatar = obj.has("avatar") ? obj.getString("avatar") : null;
                users.add(new User(obj.getString("name"), obj.getString("phone"), Sex.valueOf(obj.getString("sex")), avatar));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return users;
    }

    private void saveUsersToJson() {
        try {
            JSONArray jsonArray = new JSONArray();
            for (User u : users) {
                JSONObject obj = new JSONObject();
                obj.put("name", u.name);
                obj.put("phone", u.phoneNumber);
                obj.put("sex", u.sex.name());
                if (u.avatarUri != null) obj.put("avatar", u.avatarUri);
                jsonArray.put(obj);
            }
            FileOutputStream fos = openFileOutput("users_data.json", MODE_PRIVATE);
            fos.write(jsonArray.toString().getBytes());
            fos.close();
        } catch (Exception e) { e.printStackTrace(); }
    }
}