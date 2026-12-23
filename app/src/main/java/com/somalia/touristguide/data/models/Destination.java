package com.somalia.touristguide.data.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Destination implements Serializable {
    private String id;
    private String nameEn;
    private String nameSo;
    private String nameAr;
    private String shortDescriptionEn;
    private String shortDescriptionSo;
    private String shortDescriptionAr;
    private String descriptionEn;
    private String descriptionSo;
    private String descriptionAr;
    private List<String> imageUrls;
    private List<String> imageCredits;
    private List<String> activities;
    private List<String> tips;
    private double latitude;
    private double longitude;
    private double distanceKm;
    private String city;
    private String region;
    private String district;
    private String regionId;
    private String cityId;
    private String districtId;
    private String categoryId;
    private String type;
    private String source;
    private long lastUpdated;
    private String verificationStatus;
    private String safetyNotes;
    private String imageLicense;
    private double rating;
    private int reviewCount;
    private int priceLevel;
    private boolean featured;
    private boolean popular;

    public Destination() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getNameSo() { return nameSo; }
    public void setNameSo(String nameSo) { this.nameSo = nameSo; }

    public String getNameAr() { return nameAr; }
    public void setNameAr(String nameAr) { this.nameAr = nameAr; }

    public String getShortDescriptionEn() { return shortDescriptionEn; }
    public void setShortDescriptionEn(String shortDescriptionEn) { this.shortDescriptionEn = shortDescriptionEn; }

    public String getShortDescriptionSo() { return shortDescriptionSo; }
    public void setShortDescriptionSo(String shortDescriptionSo) { this.shortDescriptionSo = shortDescriptionSo; }

    public String getShortDescriptionAr() { return shortDescriptionAr; }
    public void setShortDescriptionAr(String shortDescriptionAr) { this.shortDescriptionAr = shortDescriptionAr; }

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

    public List<String> getActivities() { return activities; }
    public void setActivities(List<String> activities) { this.activities = activities; }

    public List<String> getTips() { return tips; }
    public void setTips(List<String> tips) { this.tips = tips; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getRegionId() { return regionId; }
    public void setRegionId(String regionId) { this.regionId = regionId; }

    public String getCityId() { return cityId; }
    public void setCityId(String cityId) { this.cityId = cityId; }

    public String getDistrictId() { return districtId; }
    public void setDistrictId(String districtId) { this.districtId = districtId; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public long getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(long lastUpdated) { this.lastUpdated = lastUpdated; }

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }

    public String getSafetyNotes() { return safetyNotes; }
    public void setSafetyNotes(String safetyNotes) { this.safetyNotes = safetyNotes; }

    public String getImageLicense() { return imageLicense; }
    public void setImageLicense(String imageLicense) { this.imageLicense = imageLicense; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public int getPriceLevel() { return priceLevel; }
    public void setPriceLevel(int priceLevel) { this.priceLevel = priceLevel; }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public boolean isPopular() { return popular; }
    public void setPopular(boolean popular) { this.popular = popular; }

    public String getPrimaryImageUrl() {
        if (imageUrls != null && !imageUrls.isEmpty()) return imageUrls.get(0);
        return null;
    }

    public String getPrimaryImageCredit() {
        if (imageCredits != null && !imageCredits.isEmpty()) return imageCredits.get(0);
        return null;
    }

    public String getImageCreditAt(int index) {
        if (imageCredits != null && index >= 0 && index < imageCredits.size()) return imageCredits.get(index);
        return getPrimaryImageCredit();
    }

    public List<String> getActivitiesOrEmpty() {
        return activities != null ? activities : new ArrayList<>();
    }

    public List<String> getTipsOrEmpty() {
        return tips != null ? tips : new ArrayList<>();
    }

    public List<String> getImagesOrEmpty() {
        return imageUrls != null ? imageUrls : new ArrayList<>();
    }

    public String getNameForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) return nameSo != null ? nameSo : nameEn;
        if ("ar".equalsIgnoreCase(langCode)) return nameAr != null ? nameAr : nameEn;
        return nameEn;
    }

    public String getShortDescriptionForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) return shortDescriptionSo != null ? shortDescriptionSo : shortDescriptionEn;
        if ("ar".equalsIgnoreCase(langCode)) return shortDescriptionAr != null ? shortDescriptionAr : shortDescriptionEn;
        return shortDescriptionEn;
    }

    public String getDescriptionForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) return descriptionSo != null ? descriptionSo : descriptionEn;
        if ("ar".equalsIgnoreCase(langCode)) return descriptionAr != null ? descriptionAr : descriptionEn;
        return descriptionEn;
    }
}
