package com.example.customadapterdemo;

public class User {
    public String name, phoneNumber;
    public Sex sex;
    public String avatarUri;

    public User(String name, String phoneNumber, Sex sex, String avatarUri) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.sex = sex;
        this.avatarUri = avatarUri;
    }

    // Метод для получения первой буквы (для группировки)
    public String getFirstLetter() {
        if (name == null || name.isEmpty()) return "#";
        String first = name.substring(0, 1).toUpperCase();
        return first.matches("[А-ЯA-Z]") ? first : "#";
    }
}