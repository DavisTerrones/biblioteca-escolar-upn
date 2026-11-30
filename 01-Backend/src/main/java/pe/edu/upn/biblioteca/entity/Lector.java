package pe.edu.upn.biblioteca.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="lectores") @Getter @Setter @NoArgsConstructor
public class Lector {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=8) private String dni;
 @Column(unique=true,length=30) private String codigoEstudiante;
 @Column(nullable=false,length=60) private String nombres;
 @Column(nullable=false,length=60) private String apellidos;
 @Column(nullable=false,length=12) private String nivel;
 @Column(nullable=false,length=20) private String grado;
 @Column(nullable=false,length=10) private String seccion;
 @Column(nullable=false,length=10) private String turno;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="tutor_id") private Tutor tutor;
}
