package pe.edu.upn.biblioteca.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upn.biblioteca.entity.Tutor;
public interface TutorRepository extends JpaRepository<Tutor,Long> { Optional<Tutor> findByDni(String dni); }
