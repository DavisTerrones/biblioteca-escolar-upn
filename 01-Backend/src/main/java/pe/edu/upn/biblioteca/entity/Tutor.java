package pe.edu.upn.biblioteca.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="tutores") @Getter @Setter @NoArgsConstructor
public class Tutor {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=8) private String dni;
 @Column(nullable=false,length=60) private String nombres;
 @Column(nullable=false,length=60) private String apellidos;
 @Column(nullable=false,length=9) private String telefono;
 @Column(length=100) private String correo;
}
