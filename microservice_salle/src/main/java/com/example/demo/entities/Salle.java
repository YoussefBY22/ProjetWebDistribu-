package com.example.demo.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Salle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private String location;
    @Enumerated(EnumType.STRING)
    private Category category;
    private Double surface;
    private int capacity;
    private String price;
    //id infrastructure
    private Long infrastructureId;
    @ElementCollection
    private Set<Long> equipementIds = new HashSet<>();
}
