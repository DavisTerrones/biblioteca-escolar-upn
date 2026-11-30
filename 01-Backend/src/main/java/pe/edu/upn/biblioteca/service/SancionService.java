package pe.edu.upn.biblioteca.service;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upn.biblioteca.dto.*;
import pe.edu.upn.biblioteca.entity.*;
import pe.edu.upn.biblioteca.exception.*;
import pe.edu.upn.biblioteca.repository.*;
@Service
public class SancionService {
 private final SancionRepository sanciones;private final LectorRepository lectores;private final PrestamoRepository prestamos;
 public SancionService(SancionRepository s,LectorRepository l,PrestamoRepository p){sanciones=s;lectores=l;prestamos=p;}
 @Transactional(readOnly=true) public List<SancionRespuesta> listar(String estado){return (estado==null?sanciones.findAll():sanciones.findByEstado(estado.toUpperCase())).stream().map(this::respuesta).toList();}
 @Transactional public SancionRespuesta crear(SancionRequest d){
  Lector l=lectores.findById(d.lectorId()).orElseThrow(()->new RecursoNoEncontradoException("Lector no encontrado"));
  Prestamo p=null;if(d.prestamoId()!=null) {p=prestamos.findById(d.prestamoId()).orElseThrow(()->new RecursoNoEncontradoException("Prestamo no encontrado"));if(!p.getLector().getId().equals(l.getId()))throw new IllegalArgumentException("Prestamo no corresponde al lector");}
  Sancion s=new Sancion();s.setLector(l);s.setPrestamo(p);s.setMotivo(d.motivo());s.setMedida(d.medida());s.setEstado("VIGENTE");s.setFechaRegistro(LocalDate.now());s.setFechaFin(d.diasBloqueo()==null?null:LocalDate.now().plusDays(d.diasBloqueo()));s.setObservaciones(d.observaciones());return respuesta(sanciones.save(s));
 }
 @Transactional public SancionRespuesta levantar(Long id){Sancion s=sanciones.findById(id).orElseThrow(()->new RecursoNoEncontradoException("Sancion no encontrada"));s.setEstado("LEVANTADA");return respuesta(sanciones.save(s));}
 private SancionRespuesta respuesta(Sancion s){return new SancionRespuesta(s.getId(),s.getLector().getId(),s.getPrestamo()==null?null:s.getPrestamo().getId(),s.getMotivo(),s.getMedida(),s.getEstado(),s.getFechaRegistro(),s.getFechaFin());}
}
