package com.example.customadapterdemo;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class UserListAdapter extends BaseAdapter {
    Context ctx;
    ArrayList<User> users;
    ArrayList<Object> displayList = new ArrayList<>();
    private int selectedPosition = -1;
    private boolean groupByLetters = true;
    private static final Map<String, Integer> colorMap = new HashMap<>();

    public UserListAdapter(Context ctx, ArrayList<User> users) {
        this.ctx = ctx;
        this.users = users;
        rebuildList();
    }

    public void setGroupByLetters(boolean groupByLetters) {
        this.groupByLetters = groupByLetters;
        rebuildList();
    }

    public void rebuildList() {
        displayList.clear();
        String lastLetter = "";
        for (User u : users) {
            if (groupByLetters) {
                String currentLetter = u.getFirstLetter();
                if (!currentLetter.equals(lastLetter)) {
                    displayList.add(new SectionItem(currentLetter, true));
                    lastLetter = currentLetter;
                }
            }
            displayList.add(u);
        }
    }

    public int getSelectedPosition() { return selectedPosition; }
    public void setSelectedPosition(int position) { this.selectedPosition = position; }

    @Override
    public int getCount() { return displayList.size(); }
    @Override
    public Object getItem(int position) { return displayList.get(position); }
    @Override
    public long getItemId(int position) { return position; }
    @Override
    public int getViewTypeCount() { return 2; }
    @Override
    public int getItemViewType(int position) { return displayList.get(position) instanceof SectionItem ? 0 : 1; }
    @Override
    public boolean isEnabled(int position) { return !(displayList.get(position) instanceof SectionItem); }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        
        if (getItemViewType(position) == 0) {
            if (convertView == null) {
                convertView = LayoutInflater.from(ctx).inflate(android.R.layout.simple_list_item_1, parent, false);
            }
            TextView tv = convertView.findViewById(android.R.id.text1);
            SectionItem item = (SectionItem) displayList.get(position);
            tv.setText(item.title);
            tv.setTextSize(18);
            tv.setTypeface(null, android.graphics.Typeface.BOLD);

            // Цвет буквы
            tv.setTextColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.colorPrimary));

            // Фон заголовка
            int nightModeFlags = ctx.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            if (nightModeFlags == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
                tv.setBackgroundColor(Color.parseColor("#2C2C2C")); // Темно-серый под буквой
            } else {
                tv.setBackgroundColor(Color.parseColor("#E8F5E9"));
            }

            tv.setPadding(20, 20, 20, 10);
            return convertView;
        }

        
        User u = (User) displayList.get(position);
        final int realPosition = users.indexOf(u);

        if (convertView == null) {
            convertView = LayoutInflater.from(ctx).inflate(R.layout.useritem, parent, false);
        }

        ImageView ivUserpic = convertView.findViewById(R.id.userpic);
        TextView tvName = convertView.findViewById(R.id.name);
        TextView tvPhone = convertView.findViewById(R.id.phone);
        TextView tvSex = convertView.findViewById(R.id.sex);

        tvName.setText(u.name);
        tvPhone.setText(u.phoneNumber);

        switch (u.sex) {
            case MAN: tvSex.setText("Муж"); break;
            case WOMAN: tvSex.setText("Жен"); break;
            case UNKNOWN: tvSex.setText("Другое"); break;
        }

        if (u.avatarUri != null && !u.avatarUri.isEmpty()) {
            ivUserpic.setImageURI(Uri.parse(u.avatarUri));
        } else {
            ivUserpic.setImageDrawable(getColoredCircle(u.getFirstLetter()));
        }

        tvName.setTextColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.text_primary));
        tvPhone.setTextColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.text_secondary));
        tvSex.setTextColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.text_secondary));

        if (realPosition == selectedPosition) {
            convertView.setBackgroundColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.selected_item));
        } else {
            convertView.setBackgroundColor(Color.TRANSPARENT);
        }

        return convertView;
    }

    private GradientDrawable getColoredCircle(String letter) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);

        int color;
        if (colorMap.containsKey(letter)) {
            color = colorMap.get(letter);
        } else {
            int r = (int) (Math.random() * 155 + 100);
            int g = (int) (Math.random() * 155 + 100);
            int b = (int) (Math.random() * 155 + 100);
            color = Color.rgb(r, g, b);
            colorMap.put(letter, color);
        }
        drawable.setColor(color);
        drawable.setStroke(2, Color.WHITE);
        return drawable;
    }
}