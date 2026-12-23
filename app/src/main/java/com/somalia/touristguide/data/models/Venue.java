package com.somalia.touristguide.data.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Venue implements Serializable {
    public static final String CATEGORY_RESTAURANT = "restaurant";
    public static final String CATEGORY_CAFE = "cafe";
    public static final String CATEGORY_BAKERY = "bakery";
    public static final String CATEGORY_DESSERT = "dessert";
    public static final String CATEGORY_ICE_CREAM = "ice_cream";
    public static final String CATEGORY_SWEETS = "sweets";
    public static final String CATEGORY_TRADITIONAL = "traditional";
    public static final String CATEGORY_FINE_DINING = "fine_dining";

    private String id;
    private String nameEn;
    private String nameSo;
    private String nameAr;
    private String descriptionEn;
    private String descriptionSo;
    private String descriptionAr;
    private String category;
    private String cuisine;
    private String regionId;
    private String cityId;
    private String districtId;
    private String region;
    private String city;
    private String district;
    private String address;
    private double latitude;
    private double longitude;
    private String phone;
    private String website;
    private String sourceUrl;
    private String sourceLabel;
    private List<String> imageUrls;
    private List<String> imageCredits;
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

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }

    public String getRegionId() { return regionId; }
    public void setRegionId(String regionId) { this.regionId = regionId; }

    public String getCityId() { return cityId; }
    public void setCityId(String cityId) { this.cityId = cityId; }

    public String getDistrictId() { return districtId; }
    public void setDistrictId(String districtId) { this.districtId = districtId; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    public String getSourceLabel() { return sourceLabel; }
    public void setSourceLabel(String sourceLabel) { this.sourceLabel = sourceLabel; }

    public List<String> getImageUrls() { return imageUrls; }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; }

    public List<String> getImageCredits() { return imageCredits; }
    public void setImageCredits(List<String> imageCredits) { this.imageCredits = imageCredits; }

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public long getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(long lastUpdated) { this.lastUpdated = lastUpdated; }

    public boolean hasCoordinates() {
        return latitude != 0d && longitude != 0d;
    }

    public boolean isCafe() {
        return CATEGORY_CAFE.equals(category) || CATEGORY_BAKERY.equals(category)
                || CATEGORY_DESSERT.equals(category) || CATEGORY_SWEETS.equals(category);
    }

    public boolean matchesFoodCategory(String requestedCategory) {
        if (requestedCategory == null || requestedCategory.trim().isEmpty()
                || "all".equalsIgnoreCase(requestedCategory)) {
            return true;
        }
        if (CATEGORY_DESSERT.equalsIgnoreCase(requestedCategory)) {
            return CATEGORY_DESSERT.equals(category) || CATEGORY_SWEETS.equals(category);
        }
        return requestedCategory.equalsIgnoreCase(category);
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

    public String getPrimaryImageUrl() {
        if (imageUrls != null && !imageUrls.isEmpty()) return imageUrls.get(0);
        return null;
    }

    public String getPrimaryImageCredit() {
        if (imageCredits != null && !imageCredits.isEmpty()) return imageCredits.get(0);
        return "";
    }

    public List<String> getImageCreditsOrEmpty() {
        return imageCredits != null ? imageCredits : new ArrayList<>();
    }

    public String getLocationLine() {
        StringBuilder builder = new StringBuilder();
        if (district != null && !district.trim().isEmpty()) {
            builder.append(district).append(", ");
        }
        if (city != null && !city.trim().isEmpty()) builder.append(city);
        if (region != null && !region.trim().isEmpty()) {
            if (builder.length() > 0) builder.append(", ");
            builder.append(region);
        }
        return builder.toString();
    }
}
