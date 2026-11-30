package pe.edu.upn.biblioteca.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upn.biblioteca.entity.Ejemplar;

public interface EjemplarRepository extends JpaRepository<Ejemplar, Long> {
    Optional<Ejemplar> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
}
