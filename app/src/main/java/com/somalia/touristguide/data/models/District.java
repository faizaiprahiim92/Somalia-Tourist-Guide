package com.somalia.touristguide.data.models;

import java.io.Serializable;

public class District implements Serializable {
    private String id;
    private String nameEn;
    private String nameSo;
    private String nameAr;
    private double latitude;
    private double longitude;
    private String cityId;
    private String regionId;

    public String getId() { return id; }

    public String getNameEn() { return nameEn; }

    public String getNameSo() { return nameSo; }

    public String getNameAr() { return nameAr; }

    public double getLatitude() { return latitude; }

    public double getLongitude() { return longitude; }

    public String getCityId() { return cityId; }

    public void setCityId(String cityId) { this.cityId = cityId; }

    public String getRegionId() { return regionId; }

    public void setRegionId(String regionId) { this.regionId = regionId; }

    public boolean hasCoordinates() {
        return latitude != 0d && longitude != 0d;
    }

    public String getNameForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) return nameSo != null ? nameSo : nameEn;
        if ("ar".equalsIgnoreCase(langCode)) return nameAr != null ? nameAr : nameEn;
        return nameEn;
    }
}
