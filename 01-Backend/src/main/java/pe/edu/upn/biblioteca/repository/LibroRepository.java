package pe.edu.upn.biblioteca.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.upn.biblioteca.entity.Libro;

public interface LibroRepository extends JpaRepository<Libro, Long> {
    boolean existsByIsbn(String isbn);
    boolean existsByIsbnAndIdNot(String isbn, Long id);

    @Query("SELECT l FROM Libro l WHERE " +
        "(:q IS NULL OR LOWER(l.titulo) LIKE LOWER(CONCAT('%', :q, '%')) " +
        "OR LOWER(l.autor) LIKE LOWER(CONCAT('%', :q, '%')) " +
        "OR l.isbn LIKE CONCAT('%', :q, '%')) AND " +
        "(:categoria IS NULL OR LOWER(l.categoria) = LOWER(:categoria))")
    Page<Libro> buscar(@Param("q") String q, @Param("categoria") String categoria, Pageable pageable);
}
