package com.crmlite.domains.contact.dto;

import java.math.BigDecimal;

import com.crmlite.domains.contact.entities.Address;

public class AddressDTO {

    private final String id;
    private final String country;
    private final String state;
    private final String city;
    private final String district;
    private final String street;
    private final String buildingNumber;
    private final String floorNumber;
    private final String flatNumber;
    private final String postalCode;
    private final BigDecimal latitude;
    private final BigDecimal longitude;

    public AddressDTO(Address address) {
        this.id = address.getId();
        this.country = address.getCountry();
        this.state = address.getState();
        this.city = address.getCity();
        this.district = address.getDistrict();
        this.street = address.getStreet();
        this.buildingNumber = address.getBuildingNumber();
        this.floorNumber = address.getFloorNumber();
        this.flatNumber = address.getFlatNumber();
        this.postalCode = address.getPostalCode();
        this.latitude = address.getLatitude();
        this.longitude = address.getLongitude();
    }

    public String getId() { return id; }
    public String getCountry() { return country; }
    public String getState() { return state; }
    public String getCity() { return city; }
    public String getDistrict() { return district; }
    public String getStreet() { return street; }
    public String getBuildingNumber() { return buildingNumber; }
    public String getFloorNumber() { return floorNumber; }
    public String getFlatNumber() { return flatNumber; }
    public String getPostalCode() { return postalCode; }
    public BigDecimal getLatitude() { return latitude; }
    public BigDecimal getLongitude() { return longitude; }
}
