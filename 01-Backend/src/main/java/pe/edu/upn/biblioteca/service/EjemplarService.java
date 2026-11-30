package pe.edu.upn.biblioteca.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upn.biblioteca.dto.EjemplarRespuesta;
import pe.edu.upn.biblioteca.entity.Ejemplar;
import pe.edu.upn.biblioteca.exception.RecursoNoEncontradoException;
import pe.edu.upn.biblioteca.repository.EjemplarRepository;

@Service
public class EjemplarService {
    private final EjemplarRepository repositorio;
    public EjemplarService(EjemplarRepository repositorio) { this.repositorio = repositorio; }
    @Transactional(readOnly=true)
    public EjemplarRespuesta obtener(String codigo) {
        Ejemplar ejemplar = repositorio.findByCodigo(codigo).orElseThrow(() ->
            new RecursoNoEncontradoException("Ejemplar no encontrado: " + codigo));
        return new EjemplarRespuesta(ejemplar.getId(), ejemplar.getCodigo(),
            ejemplar.getEstado(), ejemplar.getLibro().getId());
    }
}
