package com.example.ruses.data;

import java.io.Serializable;

public class Product implements Serializable {
    private long id;
    private String name;
    private boolean checked;    // для обычного режима (галочка)
    private boolean favorite;
    private boolean selected;    // для режима удаления

    public Product() {}

    public Product(long id, String name, boolean checked, boolean favorite) {
        this.id = id;
        this.name = name;
        this.checked = checked;
        this.favorite = favorite;
        this.selected = false;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isChecked() { return checked; }
    public void setChecked(boolean checked) { this.checked = checked; }

    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
}