package com.somalia.touristguide.data.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Hotel implements Serializable {
    private String id;
    private String nameEn;
    private String nameSo;
    private String nameAr;
    private String descriptionEn;
    private String descriptionSo;
    private String descriptionAr;
    private List<String> imageUrls;
    private List<String> imageCredits;
    private List<String> facilities;
    private String region;
    private String city;
    private String district;
    private String regionId;
    private String cityId;
    private String districtId;
    private String category;
    private String priceRange;
    private String address;
    private double latitude;
    private double longitude;
    private String phone;
    private String phoneAlt;
    private String email;
    private String website;
    private String sourceUrl;
    private String sourceLabel;
    private String verificationStatus;
    private long lastUpdated;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getNameSo() { return nameSo; }
    public void setNameSo(String nameSo) { this.nameSo = nameSo; }

    public String getNameAr() { return nameAr; }
    public void setNameAr(String nameAr) { this.nameAr = nameAr; }

    public String getDescriptionEn() { return descriptionEn; }
    public void setDescriptionEn(String descriptionEn) { this.descriptionEn = descriptionEn; }

    public String getDescriptionSo() { return descriptionSo; }
    public void setDescriptionSo(String descriptionSo) { this.descriptionSo = descriptionSo; }

    public String getDescriptionAr() { return descriptionAr; }
    public void setDescriptionAr(String descriptionAr) { this.descriptionAr = descriptionAr; }

    public List<String> getImageUrls() { return imageUrls; }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; }

    public List<String> getImageCredits() { return imageCredits; }
    public void setImageCredits(List<String> imageCredits) { this.imageCredits = imageCredits; }

    public List<String> getFacilities() { return facilities; }
    public void setFacilities(List<String> facilities) { this.facilities = facilities; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getRegionId() { return regionId; }
    public void setRegionId(String regionId) { this.regionId = regionId; }

    public String getCityId() { return cityId; }
    public void setCityId(String cityId) { this.cityId = cityId; }

    public String getDistrictId() { return districtId; }
    public void setDistrictId(String districtId) { this.districtId = districtId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getPriceRange() { return priceRange; }
    public void setPriceRange(String priceRange) { this.priceRange = priceRange; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPhoneAlt() { return phoneAlt; }
    public void setPhoneAlt(String phoneAlt) { this.phoneAlt = phoneAlt; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    public String getSourceLabel() { return sourceLabel; }
    public void setSourceLabel(String sourceLabel) { this.sourceLabel = sourceLabel; }

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public long getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(long lastUpdated) { this.lastUpdated = lastUpdated; }

    public boolean hasCoordinates() {
        return latitude != 0d && longitude != 0d;
    }

    public String getPrimaryImageUrl() {
        if (imageUrls != null && !imageUrls.isEmpty()) return imageUrls.get(0);
        return null;
    }

    public String getPrimaryImageCredit() {
        if (imageCredits != null && !imageCredits.isEmpty()) return imageCredits.get(0);
        return "";
    }

    public List<String> getFacilitiesOrEmpty() {
        return facilities != null ? facilities : new ArrayList<>();
    }

    public List<String> getImageCreditsOrEmpty() {
        return imageCredits != null ? imageCredits : new ArrayList<>();
    }

    public String getNameForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) return nameSo != null ? nameSo : nameEn;
        if ("ar".equalsIgnoreCase(langCode)) return nameAr != null ? nameAr : nameEn;
        return nameEn;
    }

    public String getDescriptionForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) {
            return descriptionSo != null ? descriptionSo : descriptionEn;
        }
        if ("ar".equalsIgnoreCase(langCode)) {
            return descriptionAr != null ? descriptionAr : descriptionEn;
        }
        return descriptionEn;
    }

    public String getLocationLine() {
        StringBuilder builder = new StringBuilder();
        if (district != null && !district.trim().isEmpty()) {
            builder.append(district).append(", ");
        }
        if (city != null && !city.trim().isEmpty()) {
            builder.append(city);
        }
        if (region != null && !region.trim().isEmpty()) {
            if (builder.length() > 0) builder.append(", ");
            builder.append(region);
        }
        return builder.toString();
    }
}
