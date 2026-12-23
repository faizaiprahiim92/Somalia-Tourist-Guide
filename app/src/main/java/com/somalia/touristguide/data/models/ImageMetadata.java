package com.somalia.touristguide.data.models;

import java.io.Serializable;

public class ImageMetadata implements Serializable {
    private String id;
    private String placeId;
    private String placeType;
    private String imageUrl;
    private String sourceUrl;
    private String photographer;
    private String license;
    private String attribution;
    private long lastVerified;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }

    public String getPlaceType() { return placeType; }
    public void setPlaceType(String placeType) { this.placeType = placeType; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    public String getPhotographer() { return photographer; }
    public void setPhotographer(String photographer) { this.photographer = photographer; }

    public String getLicense() { return license; }
    public void setLicense(String license) { this.license = license; }

    public String getAttribution() { return attribution; }
    public void setAttribution(String attribution) { this.attribution = attribution; }

    public long getLastVerified() { return lastVerified; }
    public void setLastVerified(long lastVerified) { this.lastVerified = lastVerified; }

    public boolean isUsable() {
        return imageUrl != null && !imageUrl.trim().isEmpty()
                && license != null && !license.trim().isEmpty();
    }
}
