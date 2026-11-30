package pe.edu.upn.biblioteca.controller;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import pe.edu.upn.biblioteca.dto.*;
import pe.edu.upn.biblioteca.service.LectorService;
@RestController @RequestMapping("/api/v1/lectores")
public class LectorController {
 private final LectorService servicio;public LectorController(LectorService s){servicio=s;}
 @GetMapping public List<LectorRespuesta> listar(){return servicio.listar();}
 @GetMapping("/{id}") public LectorRespuesta obtener(@PathVariable Long id){return servicio.obtener(id);}
 @PostMapping public ResponseEntity<LectorRespuesta> crear(@Valid @RequestBody LectorRequest d){return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(d));}
 @PutMapping("/{id}") public LectorRespuesta actualizar(@PathVariable Long id,@Valid @RequestBody LectorRequest d){return servicio.actualizar(id,d);}
}
