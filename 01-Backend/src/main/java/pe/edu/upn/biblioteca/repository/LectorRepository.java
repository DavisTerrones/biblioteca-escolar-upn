package pe.edu.upn.biblioteca.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upn.biblioteca.entity.Lector;
public interface LectorRepository extends JpaRepository<Lector,Long> { Optional<Lector> findByDni(String dni); boolean existsByCodigoEstudiante(String codigoEstudiante); }
