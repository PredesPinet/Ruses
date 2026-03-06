package com.example.ruses.data;

import java.io.Serializable;
import java.util.Calendar;

public class FavoriteItem implements Serializable {
    private long id;
    private String name;
    private int daysInterval;
    private long lastResetTime;
    private boolean isCrossed;
    private boolean isChecked;
    private boolean isSelected; // ДОБАВИТЬ ЭТО ПОЛЕ

    public FavoriteItem() {
        this.lastResetTime = System.currentTimeMillis();
        this.isCrossed = false;
        this.isChecked = false;
        this.isSelected = false;
    }

    public FavoriteItem(long id, String name, int daysInterval) {
        this.id = id;
        this.name = name;
        this.daysInterval = daysInterval;
        this.lastResetTime = System.currentTimeMillis();
        this.isCrossed = false;
        this.isChecked = false;
        this.isSelected = false;
    }

    // Проверка, нужно ли ставить крестик
    public boolean shouldShowCross() {
        long currentTime = System.currentTimeMillis();
        long diffInMillis = currentTime - lastResetTime;
        long diffInDays = diffInMillis / (24 * 60 * 60 * 1000);

        return diffInDays >= daysInterval && !isChecked;
    }

    // Сброс в полночь
    public void resetAtMidnight() {
        Calendar now = Calendar.getInstance();
        Calendar midnight = Calendar.getInstance();
        midnight.set(Calendar.HOUR_OF_DAY, 0);
        midnight.set(Calendar.MINUTE, 0);
        midnight.set(Calendar.SECOND, 0);
        midnight.set(Calendar.MILLISECOND, 0);

        if (now.after(midnight)) {
            midnight.add(Calendar.DAY_OF_MONTH, 1);
        }

        this.lastResetTime = midnight.getTimeInMillis();
        this.isCrossed = false;
        this.isChecked = false;
    }

    // Геттеры и сеттеры
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getDaysInterval() { return daysInterval; }
    public void setDaysInterval(int daysInterval) { this.daysInterval = daysInterval; }

    public long getLastResetTime() { return lastResetTime; }
    public void setLastResetTime(long lastResetTime) { this.lastResetTime = lastResetTime; }

    public boolean isCrossed() { return isCrossed; }
    public void setCrossed(boolean crossed) { isCrossed = crossed; }

    public boolean isChecked() { return isChecked; }
    public void setChecked(boolean checked) { isChecked = checked; }

    // ДОБАВИТЬ ЭТИ МЕТОДЫ
    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean selected) { isSelected = selected; }
}