package pe.edu.upn.biblioteca.controller;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import pe.edu.upn.biblioteca.dto.*;
import pe.edu.upn.biblioteca.service.PrestamoService;
@RestController @RequestMapping("/api/v1/prestamos")
public class PrestamoController {
 private final PrestamoService servicio;public PrestamoController(PrestamoService s){servicio=s;}
 @GetMapping public List<PrestamoRespuesta> listar(@RequestParam(required=false) String estado){return servicio.listar(estado);}
 @GetMapping("/{id}") public PrestamoRespuesta obtener(@PathVariable Long id){return servicio.obtener(id);}
 @PostMapping public ResponseEntity<PrestamoRespuesta> crear(@Valid @RequestBody PrestamoRequest d){return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(d));}
 @PostMapping("/{id}/devolucion") public PrestamoRespuesta devolver(@PathVariable Long id,@Valid @RequestBody DevolucionRequest d){return servicio.devolver(id,d);}
 @PostMapping("/{id}/renovacion") public PrestamoRespuesta renovar(@PathVariable Long id){return servicio.renovar(id);}
}
