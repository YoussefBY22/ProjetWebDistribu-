package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SalleDto {
    private Long id;
    private String name;
    private String description;
    private String location;
    private String category;
    private Double surface;
    private int capacity;
    private String price;
}
