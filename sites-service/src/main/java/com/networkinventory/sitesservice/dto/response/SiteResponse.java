
package com.networkinventory.sitesservice.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SiteResponse {

    private Long id;
    private String siteCode;
    private String name;
    private String address;
    private String city;
    private String countryCode;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public SiteResponse(Long id, String siteCode, String name,
                        String address, String city, String countryCode,
                        BigDecimal latitude, BigDecimal longitude,
                        String status, LocalDateTime createdAt,
                        LocalDateTime updatedAt) {
        this.id = id;
        this.siteCode = siteCode;
        this.name = name;
        this.address = address;
        this.city = city;
        this.countryCode = countryCode;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getSiteCode() {
        return siteCode;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}

