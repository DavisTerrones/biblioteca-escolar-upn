package pe.edu.upn.biblioteca.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upn.biblioteca.dto.LibroRequest;
import pe.edu.upn.biblioteca.entity.Libro;
import pe.edu.upn.biblioteca.service.LibroService;

@RestController
@RequestMapping("/api/v1/libros")
public class LibroController {
    private final LibroService servicio;
    public LibroController(LibroService servicio) { this.servicio = servicio; }

    @GetMapping
    public Page<Libro> listar(@RequestParam(required=false) String q,
                             @RequestParam(required=false) String categoria,
                             @RequestParam(defaultValue="0") int page,
                             @RequestParam(defaultValue="10") int size) {
        return servicio.listar(q, categoria, page, size);
    }

    @GetMapping("/{id}")
    public Libro buscar(@PathVariable Long id) { return servicio.buscar(id); }

    @PostMapping
    public ResponseEntity<Libro> crear(@Valid @RequestBody LibroRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(datos));
    }

    @PutMapping("/{id}")
    public Libro actualizar(@PathVariable Long id, @Valid @RequestBody LibroRequest datos) {
        return servicio.actualizar(id, datos);
    }
}
