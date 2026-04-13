package esprit.tn.microservice_infrastructure.entites;

import jakarta.persistence.*; // Ou javax.persistence.* si tu es sur une vieille version de Spring
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "image_infrastructure")
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "url")
    private String url; // L'URL ou le chemin du fichier (ex: /uploads/photo1.jpg)

    @Column(name = "nom_fichier")
    private String nomFichier; // Le nom d'origine (ex: photo_vacances.jpg)

    // --- RELATION IMPORTANTE ---
    // C'est ce qui permet de faire img.setInfrastructure(infra)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_infrastructure")
    @JsonIgnore // Important : évite que Jackson ne boucle à l'infini lors de la conversion en JSON
    private Infrastructure infrastructure;
}