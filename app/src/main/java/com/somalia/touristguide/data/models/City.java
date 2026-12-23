package com.somalia.touristguide.data.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class City implements Serializable {
    public static final String TYPE_CAPITAL = "CAPITAL";
    public static final String TYPE_CITY = "CITY";
    public static final String TYPE_COASTAL = "COASTAL";
    public static final String TYPE_TOWN = "TOWN";

    private String id;
    private String nameEn;
    private String nameSo;
    private String nameAr;
    private String type;
    private double latitude;
    private double longitude;
    private List<District> districts = new ArrayList<>();
    private String regionId;
    private String regionNameEn;
    private String regionNameSo;
    private String regionNameAr;

    public String getId() { return id; }

    public String getNameEn() { return nameEn; }

    public String getNameSo() { return nameSo; }

    public String getNameAr() { return nameAr; }

    public String getType() { return type == null ? TYPE_CITY : type; }

    public double getLatitude() { return latitude; }

    public double getLongitude() { return longitude; }

    public List<District> getDistricts() { return districts != null ? districts : new ArrayList<>(); }

    public String getRegionId() { return regionId; }

    public void setRegionId(String regionId) { this.regionId = regionId; }

    public String getRegionNameEn() { return regionNameEn; }

    public void setRegionNameEn(String regionNameEn) { this.regionNameEn = regionNameEn; }

    public String getRegionNameSo() { return regionNameSo; }

    public void setRegionNameSo(String regionNameSo) { this.regionNameSo = regionNameSo; }

    public String getRegionNameAr() { return regionNameAr; }

    public void setRegionNameAr(String regionNameAr) { this.regionNameAr = regionNameAr; }

    public String getNameForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) return nameSo != null ? nameSo : nameEn;
        if ("ar".equalsIgnoreCase(langCode)) return nameAr != null ? nameAr : nameEn;
        return nameEn;
    }

    public String getRegionForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) {
            return regionNameSo != null ? regionNameSo : regionNameEn;
        }
        if ("ar".equalsIgnoreCase(langCode)) {
            return regionNameAr != null ? regionNameAr : regionNameEn;
        }
        return regionNameEn;
    }

    public boolean hasCoordinates() {
        return latitude != 0d && longitude != 0d;
    }

    public String getLocationLine() {
        String region = regionNameEn == null ? "" : regionNameEn;
        return region.isEmpty() ? getNameEn() : getNameEn() + ", " + region;
    }
}
