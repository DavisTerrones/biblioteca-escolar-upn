package pe.edu.upn.biblioteca.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
@Entity @Table(name="sanciones") @Getter @Setter @NoArgsConstructor
public class Sancion {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="lector_id",nullable=false) private Lector lector;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="prestamo_id") private Prestamo prestamo;
 @Column(nullable=false,length=30) private String motivo;
 @Column(nullable=false,length=50) private String medida;
 @Column(nullable=false,length=20) private String estado;
 private LocalDate fechaRegistro;
 private LocalDate fechaFin;
 @Column(length=300) private String observaciones;
}
