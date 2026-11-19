package com.crmlite.domains.contact.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AddressRequest {

    @NotBlank(message = "Country can't be blank")
    @Size(max = 50, message = "Country can't exceed 50 characters")
    private String country;

    @Size(max = 50, message = "State can't exceed 50 characters")
    private String state;

    @Size(max = 100, message = "City can't exceed 100 characters")
    private String city;

    @Size(max = 50, message = "District can't exceed 50 characters")
    private String district;

    @Size(max = 50, message = "Street can't exceed 50 characters")
    private String street;

    @Size(max = 10, message = "Building number can't exceed 10 characters")
    private String buildingNumber;

    @Size(max = 10, message = "Floor number can't exceed 10 characters")
    private String floorNumber;

    @Size(max = 10, message = "Flat number can't exceed 10 characters")
    private String flatNumber;

    @Size(max = 20, message = "Postal code can't exceed 20 characters")
    private String postalCode;

    private BigDecimal latitude;
    private BigDecimal longitude;

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getBuildingNumber() { return buildingNumber; }
    public void setBuildingNumber(String buildingNumber) { this.buildingNumber = buildingNumber; }

    public String getFloorNumber() { return floorNumber; }
    public void setFloorNumber(String floorNumber) { this.floorNumber = floorNumber; }

    public String getFlatNumber() { return flatNumber; }
    public void setFlatNumber(String flatNumber) { this.flatNumber = flatNumber; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }

    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
}
