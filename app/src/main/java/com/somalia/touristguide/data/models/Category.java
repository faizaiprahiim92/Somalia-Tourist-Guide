package com.somalia.touristguide.data.models;

import android.content.Context;

import com.somalia.touristguide.utils.LocaleHelper;

import java.io.Serializable;

public class Category implements Serializable {
    private String id;
    private String nameEn;
    private String nameSo;
    private String nameAr;
    private String iconName;
    private String imageUrl;
    private int nameResId;
    private int iconResId;

    public Category() {
    }

    public Category(String id, String nameEn, String nameSo, String nameAr, String iconName, String imageUrl) {
        this.id = id;
        this.nameEn = nameEn;
        this.nameSo = nameSo;
        this.nameAr = nameAr;
        this.iconName = iconName;
        this.imageUrl = imageUrl;
    }

    public Category(String id, int nameResId, int iconResId) {
        this.id = id;
        this.nameResId = nameResId;
        this.iconResId = iconResId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getNameSo() { return nameSo; }
    public void setNameSo(String nameSo) { this.nameSo = nameSo; }

    public String getNameAr() { return nameAr; }
    public void setNameAr(String nameAr) { this.nameAr = nameAr; }

    public String getIconName() { return iconName; }
    public void setIconName(String iconName) { this.iconName = iconName; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getNameResId() { return nameResId; }
    public void setNameResId(int nameResId) { this.nameResId = nameResId; }

    public int getIconResId() { return iconResId; }
    public void setIconResId(int iconResId) { this.iconResId = iconResId; }

    public String getDisplayName(Context context) {
        if (nameResId != 0) return context.getString(nameResId);
        return getNameForLanguage(LocaleHelper.getLanguage(context));
    }

    public String getNameForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) return nameSo != null ? nameSo : nameEn;
        if ("ar".equalsIgnoreCase(langCode)) return nameAr != null ? nameAr : nameEn;
        return nameEn;
    }
}
