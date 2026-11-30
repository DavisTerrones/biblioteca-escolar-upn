package pe.edu.upn.biblioteca.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="detalle_prestamos") @Getter @Setter @NoArgsConstructor
public class DetallePrestamo {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="prestamo_id",nullable=false) private Prestamo prestamo;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="ejemplar_id",nullable=false) private Ejemplar ejemplar;
 @Column(length=20) private String condicionDevolucion;
 @Column(length=300) private String observaciones;
}
