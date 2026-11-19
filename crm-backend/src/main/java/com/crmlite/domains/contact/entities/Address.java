package com.crmlite.domains.contact.entities;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ADDRESS")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, length = 36)
    private String id;

    @Column(name = "country", nullable = false, length = 50)
    private String country;

    @Column(name = "state", length = 50)
    private String state;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "district", length = 50)
    private String district;

    @Column(name = "street", length = 50)
    private String street;

    @Column(name = "buildingnumber", length = 10)
    private String buildingNumber;

    @Column(name = "floornumber", length = 10)
    private String floorNumber;

    @Column(name = "flatnumber", length = 10)
    private String flatNumber;

    @Column(name = "postalcode", length = 20)
    private String postalCode;

    @Column(name = "latitude", columnDefinition = "DECIMAL")
    private BigDecimal latitude;

    @Column(name = "longitude", columnDefinition = "DECIMAL")
    private BigDecimal longitude;

    public Address() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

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
