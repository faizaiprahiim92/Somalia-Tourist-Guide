package com.somalia.touristguide.data.models;

import java.io.Serializable;

public class SafetyAlert implements Serializable {
    private String id;
    private String titleEn;
    private String titleSo;
    private String titleAr;
    private String bodyEn;
    private String bodySo;
    private String bodyAr;
    private String regionId;
    private String cityId;
    private String severity;
    private String sourceUrl;
    private long issuedAt;
    private long expiresAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitleEn() { return titleEn; }
    public void setTitleEn(String titleEn) { this.titleEn = titleEn; }

    public String getTitleSo() { return titleSo; }
    public void setTitleSo(String titleSo) { this.titleSo = titleSo; }

    public String getTitleAr() { return titleAr; }
    public void setTitleAr(String titleAr) { this.titleAr = titleAr; }

    public String getBodyEn() { return bodyEn; }
    public void setBodyEn(String bodyEn) { this.bodyEn = bodyEn; }

    public String getBodySo() { return bodySo; }
    public void setBodySo(String bodySo) { this.bodySo = bodySo; }

    public String getBodyAr() { return bodyAr; }
    public void setBodyAr(String bodyAr) { this.bodyAr = bodyAr; }

    public String getRegionId() { return regionId; }
    public void setRegionId(String regionId) { this.regionId = regionId; }

    public String getCityId() { return cityId; }
    public void setCityId(String cityId) { this.cityId = cityId; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    public long getIssuedAt() { return issuedAt; }
    public void setIssuedAt(long issuedAt) { this.issuedAt = issuedAt; }

    public long getExpiresAt() { return expiresAt; }
    public void setExpiresAt(long expiresAt) { this.expiresAt = expiresAt; }

    public boolean isActive(long now) {
        return (expiresAt <= 0 || expiresAt > now) && issuedAt <= now;
    }

    public String getTitleForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) return titleSo != null ? titleSo : titleEn;
        if ("ar".equalsIgnoreCase(langCode)) return titleAr != null ? titleAr : titleEn;
        return titleEn;
    }

    public String getBodyForLanguage(String langCode) {
        if ("so".equalsIgnoreCase(langCode)) return bodySo != null ? bodySo : bodyEn;
        if ("ar".equalsIgnoreCase(langCode)) return bodyAr != null ? bodyAr : bodyEn;
        return bodyEn;
    }
}
