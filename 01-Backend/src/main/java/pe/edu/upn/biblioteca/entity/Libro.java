
package pe.edu.upn.biblioteca.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "libros")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 100)
    private String autor;

    @Column(length = 100)
    private String editorial;

    private Integer anioEdicion;

    @Column(unique = true, length = 13)
    private String isbn;

    @Column(nullable = false, length = 100)
    private String categoria;

    @Column(length = 20)
    private String nivelRecomendado;

    @Column(nullable = false, length = 100)
    private String ubicacion;

    @Column(length = 500)
    private String descripcion;

    @Column(length = 255)
    private String portadaUrl;
}
