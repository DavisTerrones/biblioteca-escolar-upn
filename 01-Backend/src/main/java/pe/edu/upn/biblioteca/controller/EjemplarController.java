package pe.edu.upn.biblioteca.controller;

import org.springframework.web.bind.annotation.*;
import pe.edu.upn.biblioteca.dto.EjemplarRespuesta;
import pe.edu.upn.biblioteca.service.EjemplarService;

@RestController
@RequestMapping("/api/v1/ejemplares")
public class EjemplarController {
    private final EjemplarService servicio;
    public EjemplarController(EjemplarService servicio) { this.servicio = servicio; }
    @GetMapping("/{codigo}")
    public EjemplarRespuesta obtener(@PathVariable String codigo) { return servicio.obtener(codigo); }
}
