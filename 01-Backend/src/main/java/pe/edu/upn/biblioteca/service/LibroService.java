package pe.edu.upn.biblioteca.service;

import java.time.Year;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upn.biblioteca.dto.LibroRequest;
import pe.edu.upn.biblioteca.entity.Ejemplar;
import pe.edu.upn.biblioteca.entity.Libro;
import pe.edu.upn.biblioteca.exception.ConflictoException;
import pe.edu.upn.biblioteca.exception.RecursoNoEncontradoException;
import pe.edu.upn.biblioteca.repository.EjemplarRepository;
import pe.edu.upn.biblioteca.repository.LibroRepository;

@Service
public class LibroService {
    private final LibroRepository libros;
    private final EjemplarRepository ejemplares;

    public LibroService(LibroRepository libros, EjemplarRepository ejemplares) {
        this.libros = libros;
        this.ejemplares = ejemplares;
    }

    @Transactional(readOnly=true)
    public Page<Libro> listar(String q, String categoria, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("page debe ser >= 0 y size entre 1 y 100");
        }
        Pageable paginacion = PageRequest.of(page, size, Sort.by("titulo").ascending());
        return libros.buscar(limpiar(q), limpiar(categoria), paginacion);
    }

    @Transactional(readOnly=true)
    public Libro buscar(Long id) {
        return libros.findById(id).orElseThrow(() ->
            new RecursoNoEncontradoException("Libro no encontrado: " + id));
    }

    @Transactional
    public Libro crear(LibroRequest datos) {
        validarAnio(datos.anioEdicion());
        if (datos.isbn() != null && libros.existsByIsbn(datos.isbn())) {
            throw new ConflictoException("ISBN ya registrado");
        }
        Libro libro = new Libro();
        aplicar(libro, datos);
        Libro guardado = libros.saveAndFlush(libro);
        int cantidad = datos.cantidadEjemplares() == null ? 1 : datos.cantidadEjemplares();
        if (cantidad > 100) throw new IllegalArgumentException("Maximo 100 ejemplares por registro");
        for (int numero = 1; numero <= cantidad; numero++) {
            Ejemplar ejemplar = new Ejemplar();
            ejemplar.setLibro(guardado);
            ejemplar.setEstado("DISPONIBLE");
            ejemplar.setCodigo(String.format("LIB-%06d-%03d", guardado.getId(), numero));
            ejemplares.save(ejemplar);
        }
        return guardado;
    }

    @Transactional
    public Libro actualizar(Long id, LibroRequest datos) {
        Libro libro = buscar(id);
        validarAnio(datos.anioEdicion());
        if (datos.isbn() != null && libros.existsByIsbnAndIdNot(datos.isbn(), id)) {
            throw new ConflictoException("ISBN ya registrado en otro libro");
        }
        aplicar(libro, datos);
        // No se generan ejemplares nuevos al editar: se gestionan por separado.
        return libros.save(libro);
    }

    private void aplicar(Libro l, LibroRequest d) {
        l.setTitulo(d.titulo().trim());
        l.setAutor(d.autor().trim());
        l.setEditorial(d.editorial());
        l.setAnioEdicion(d.anioEdicion());
        l.setIsbn(d.isbn());
        l.setCategoria(d.categoria().trim());
        l.setNivelRecomendado(d.nivelRecomendado());
        l.setUbicacion(d.ubicacion().trim());
        l.setDescripcion(d.descripcion());
        l.setPortadaUrl(d.portadaUrl());
    }

    private void validarAnio(Integer anio) {
        if (anio != null && anio > Year.now().getValue())
            throw new IllegalArgumentException("Anio de edicion no puede ser futuro");
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
