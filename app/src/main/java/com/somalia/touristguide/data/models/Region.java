package com.somalia.touristguide.data.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Region implements Serializable {
    private String id;
    private String nameEn;
    private String nameSo;
    private String nameAr;
    private String capitalId;
    private List<City> cities = new ArrayList<>();

    public String getId() { return id; }

    public String getNameEn() { return nameEn; }

    public String getNameSo() { return nameSo; }

    public String getNameAr() { return nameAr; }

    public String getCapitalId() { return capitalId; }

    public List<City> getCities() { return cities != null ? cities : new ArrayList<>(); }

    public City getCapital() {
        if (capitalId == null) return null;
        for (City city : getCities()) {
            if (capitalId.equals(city.getId())) return city;
        }
        return null;
    }

    public String getNameForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) return nameSo != null ? nameSo : nameEn;
        if ("ar".equalsIgnoreCase(langCode)) return nameAr != null ? nameAr : nameEn;
        return nameEn;
    }
}
