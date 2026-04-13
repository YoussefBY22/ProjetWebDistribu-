package esprit.tn.microservice_infrastructure.entites;


import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "infrastructure")
public class Infrastructure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_infrastructure") // On garde le lien avec la colonne DB existante
    private Long id;

    @Column(name = "nom")
    private String name;

    @Column(name = "adresse")
    private String address;

    @Column(name = "code_postale")
    private String postalCode;

    @Column(name = "ville")
    private String city;

    @Column(name = "description")
    private String description;

    private Integer nombreSalles;

    @OneToMany(mappedBy = "infrastructure", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Image> images = new ArrayList<>();





}