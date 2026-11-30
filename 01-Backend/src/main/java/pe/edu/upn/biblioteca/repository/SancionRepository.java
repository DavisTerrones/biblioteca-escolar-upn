package pe.edu.upn.biblioteca.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upn.biblioteca.entity.Sancion;
public interface SancionRepository extends JpaRepository<Sancion,Long> {
 List<Sancion> findByEstado(String estado);
 boolean existsByLectorIdAndEstado(Long lectorId,String estado);
}
