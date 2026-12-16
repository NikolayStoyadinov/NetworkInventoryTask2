package com.networkinventory.equipmentservice.dto.request;

import jakarta.validation.constraints.*;

public class RouterRequest {

    @NotNull
    @Positive
    private Long siteId;

    @NotBlank
    @Size(max = 100)
    private String hostname;

    @NotBlank
    @Size(max = 60)
    private String vendor;

    @NotBlank
    @Size(max = 60)
    private String model;

    @NotBlank
    @Size(max = 60)
    private String serialNumber;

    @Size(max = 45)
    private String managementIp;

    @Size(max = 40)
    private String softwareVersion;

    @NotBlank
    @Size(max = 20)
    private String status;

    public Long getSiteId() {
        return siteId;
    }

    public void setSiteId(Long siteId) {
        this.siteId = siteId;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public String getVendor() {
        return vendor;
    }

    public void setVendor(String vendor) {
        this.vendor = vendor;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getManagementIp() {
        return managementIp;
    }

    public void setManagementIp(String managementIp) {
        this.managementIp = managementIp;
    }

    public String getSoftwareVersion() {
        return softwareVersion;
    }

    public void setSoftwareVersion(String softwareVersion) {
        this.softwareVersion = softwareVersion;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}