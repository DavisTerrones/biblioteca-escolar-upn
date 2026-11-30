package pe.edu.upn.biblioteca.controller;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import pe.edu.upn.biblioteca.dto.*;
import pe.edu.upn.biblioteca.service.SancionService;
@RestController @RequestMapping("/api/v1/sanciones")
public class SancionController {
 private final SancionService servicio;public SancionController(SancionService s){servicio=s;}
 @GetMapping public List<SancionRespuesta> listar(@RequestParam(required=false) String estado){return servicio.listar(estado);}
 @PostMapping public ResponseEntity<SancionRespuesta> crear(@Valid @RequestBody SancionRequest d){return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(d));}
 @PatchMapping("/{id}/levantar") public SancionRespuesta levantar(@PathVariable Long id){return servicio.levantar(id);}
}
