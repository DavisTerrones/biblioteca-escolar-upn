package pe.edu.upn.biblioteca.repository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upn.biblioteca.entity.Prestamo;
public interface PrestamoRepository extends JpaRepository<Prestamo,Long> {
 List<Prestamo> findByEstado(String estado);
 boolean existsByLectorIdAndEstado(Long lectorId,String estado);
 boolean existsByLectorIdAndEstadoAndFechaLimiteBefore(Long lectorId,String estado,LocalDate fecha);
 long countByLectorIdAndEstado(Long lectorId,String estado);
}
