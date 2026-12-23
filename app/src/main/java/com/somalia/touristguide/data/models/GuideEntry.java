package com.somalia.touristguide.data.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class GuideEntry implements Serializable {

    public static final String SECTION_CULTURE = "culture";
    public static final String SECTION_SHOPPING = "shopping";
    public static final String SECTION_TRAVEL = "travel";
    public static final String SECTION_EMERGENCY = "emergency";

    public static final String CATEGORY_HERITAGE = "heritage";
    public static final String CATEGORY_MUSEUM = "museum";
    public static final String CATEGORY_TRADITION = "tradition";
    public static final String CATEGORY_FOOD_CULTURE = "food_culture";
    public static final String CATEGORY_MUSIC = "music";
    public static final String CATEGORY_CRAFT = "craft";
    public static final String CATEGORY_FESTIVAL = "festival";
    public static final String CATEGORY_MARKET = "market";
    public static final String CATEGORY_MALL = "mall";
    public static final String CATEGORY_SUPERMARKET = "supermarket";
    public static final String CATEGORY_AGENCY = "agency";
    public static final String CATEGORY_TOUR_OPERATOR = "tour_operator";
    public static final String CATEGORY_ADVISORY = "advisory";
    public static final String CATEGORY_POLICE = "police";
    public static final String CATEGORY_AMBULANCE = "ambulance";
    public static final String CATEGORY_FIRE = "fire";
    public static final String CATEGORY_RELIEF = "relief";
    public static final String CATEGORY_OFFICE = "office";
    public static final String CATEGORY_EMBASSY = "embassy";

    private String id;
    private String section;
    private String category;
    private String nameEn;
    private String nameSo;
    private String nameAr;
    private String summaryEn;
    private String summarySo;
    private String summaryAr;
    private String descriptionEn;
    private String descriptionSo;
    private String descriptionAr;
    private String cityId;
    private String cityEn;
    private String citySo;
    private String cityAr;
    private String region;
    private String address;
    private double latitude;
    private double longitude;
    private String phone;
    private String email;
    private String website;
    private String sourceUrl;
    private String sourceLabel;
    private String imageUrl;
    private String imageCredit;
    private String verificationStatus;
    private String linkedDestinationId;
    private List<String> tags;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getNameSo() { return nameSo; }
    public void setNameSo(String nameSo) { this.nameSo = nameSo; }

    public String getNameAr() { return nameAr; }
    public void setNameAr(String nameAr) { this.nameAr = nameAr; }

    public String getSummaryEn() { return summaryEn; }
    public void setSummaryEn(String summaryEn) { this.summaryEn = summaryEn; }

    public String getSummarySo() { return summarySo; }
    public void setSummarySo(String summarySo) { this.summarySo = summarySo; }

    public String getSummaryAr() { return summaryAr; }
    public void setSummaryAr(String summaryAr) { this.summaryAr = summaryAr; }

    public String getDescriptionEn() { return descriptionEn; }
    public void setDescriptionEn(String descriptionEn) { this.descriptionEn = descriptionEn; }

    public String getDescriptionSo() { return descriptionSo; }
    public void setDescriptionSo(String descriptionSo) { this.descriptionSo = descriptionSo; }

    public String getDescriptionAr() { return descriptionAr; }
    public void setDescriptionAr(String descriptionAr) { this.descriptionAr = descriptionAr; }

    public String getCityId() { return cityId; }
    public void setCityId(String cityId) { this.cityId = cityId; }

    public String getCityEn() { return cityEn; }
    public void setCityEn(String cityEn) { this.cityEn = cityEn; }

    public String getCitySo() { return citySo; }
    public void setCitySo(String citySo) { this.citySo = citySo; }

    public String getCityAr() { return cityAr; }
    public void setCityAr(String cityAr) { this.cityAr = cityAr; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    public String getSourceLabel() { return sourceLabel; }
    public void setSourceLabel(String sourceLabel) { this.sourceLabel = sourceLabel; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getImageCredit() { return imageCredit; }
    public void setImageCredit(String imageCredit) { this.imageCredit = imageCredit; }

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public String getLinkedDestinationId() { return linkedDestinationId; }
    public void setLinkedDestinationId(String linkedDestinationId) {
        this.linkedDestinationId = linkedDestinationId;
    }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public boolean hasCoordinates() {
        return latitude != 0d && longitude != 0d;
    }

    public boolean isEmergency() {
        return SECTION_EMERGENCY.equals(section);
    }

    public List<String> getTagsOrEmpty() {
        return tags != null ? tags : new ArrayList<>();
    }

    public String getNameForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) return nameSo != null ? nameSo : nameEn;
        if ("ar".equalsIgnoreCase(langCode)) return nameAr != null ? nameAr : nameEn;
        return nameEn;
    }

    public String getSummaryForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) return summarySo != null ? summarySo : summaryEn;
        if ("ar".equalsIgnoreCase(langCode)) return summaryAr != null ? summaryAr : summaryEn;
        return summaryEn;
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

    public String getCityForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) return citySo != null ? citySo : cityEn;
        if ("ar".equalsIgnoreCase(langCode)) return cityAr != null ? cityAr : cityEn;
        return cityEn;
    }

    public String getLocationLine(String langCode) {
        String city = getCityForLanguage(langCode);
        StringBuilder builder = new StringBuilder();
        if (city != null && !city.trim().isEmpty()) builder.append(city);
        if (region != null && !region.trim().isEmpty()) {
            if (builder.length() > 0) builder.append(", ");
            builder.append(region);
        }
        return builder.toString();
    }
}
