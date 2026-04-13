package com.example.msevent.dto;

import java.util.ArrayList;
import java.util.List;

public class InfrastructureDTO {
    private Long id;
    private String name;
    private String address;
    private String postalCode;
    private String city;
    private String description;
    private List<InfrastructureImageDTO> images = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<InfrastructureImageDTO> getImages() {
        return images;
    }

    public void setImages(List<InfrastructureImageDTO> images) {
        this.images = images;
    }
}
