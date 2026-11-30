package pe.edu.upn.biblioteca.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.*;
@Entity @Table(name="prestamos") @Getter @Setter @NoArgsConstructor
public class Prestamo {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="lector_id",nullable=false) private Lector lector;
 @Column(nullable=false) private LocalDate fechaPrestamo;
 @Column(nullable=false) private LocalDate fechaLimite;
 private LocalDate fechaDevolucion;
 @Column(nullable=false,length=20) private String estado;
 @Column(nullable=false) private int renovaciones;
 @OneToMany(mappedBy="prestamo",cascade=CascadeType.ALL,orphanRemoval=true) private List<DetallePrestamo> detalles=new ArrayList<>();
}
