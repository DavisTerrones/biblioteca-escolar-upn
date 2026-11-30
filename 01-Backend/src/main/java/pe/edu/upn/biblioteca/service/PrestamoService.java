package pe.edu.upn.biblioteca.service;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upn.biblioteca.dto.*;
import pe.edu.upn.biblioteca.entity.*;
import pe.edu.upn.biblioteca.exception.*;
import pe.edu.upn.biblioteca.repository.*;
@Service
public class PrestamoService {
 private final PrestamoRepository prestamos;private final LectorRepository lectores;private final EjemplarRepository ejemplares;private final SancionRepository sanciones;
 public PrestamoService(PrestamoRepository p,LectorRepository l,EjemplarRepository e,SancionRepository s){prestamos=p;lectores=l;ejemplares=e;sanciones=s;}
 @Transactional(readOnly=true) public List<PrestamoRespuesta> listar(String estado){return (estado==null?prestamos.findAll():prestamos.findByEstado(estado.toUpperCase())).stream().map(this::respuesta).toList();}
 private Prestamo exigir(Long id){return prestamos.findById(id).orElseThrow(()->new RecursoNoEncontradoException("Prestamo no encontrado: "+id));}
 @Transactional public PrestamoRespuesta crear(PrestamoRequest d){
  Lector l=lectores.findById(d.lectorId()).orElseThrow(()->new RecursoNoEncontradoException("Lector no encontrado"));
  if("PRIMARIA".equals(l.getNivel()) && l.getTutor()==null) throw new IllegalArgumentException("Lector de primaria sin tutor");
  if(sanciones.existsByLectorIdAndEstado(l.getId(),"VIGENTE")) throw new ConflictoException("Lector con sancion vigente");
  if(prestamos.existsByLectorIdAndEstadoAndFechaLimiteBefore(l.getId(),"ACTIVO",LocalDate.now())) throw new ConflictoException("Lector con prestamo vencido");
  if(prestamos.countByLectorIdAndEstado(l.getId(),"ACTIVO")>=2) throw new ConflictoException("Maximo de 2 prestamos activos (limite provisional)");
  if(d.codigosEjemplares().size()>2 || new HashSet<>(d.codigosEjemplares()).size()!=d.codigosEjemplares().size()) throw new IllegalArgumentException("Maximo 2 codigos distintos");
  Prestamo p=new Prestamo();p.setLector(l);p.setFechaPrestamo(LocalDate.now());p.setFechaLimite(LocalDate.now().plusDays(7));p.setEstado("ACTIVO");
  for(String codigo:d.codigosEjemplares()){
   Ejemplar e=ejemplares.findByCodigo(codigo).orElseThrow(()->new RecursoNoEncontradoException("Ejemplar no encontrado: "+codigo));
   if(!"DISPONIBLE".equals(e.getEstado())) throw new ConflictoException("Ejemplar no disponible: "+codigo);
   e.setEstado("PRESTADO");ejemplares.save(e);
   DetallePrestamo detalle=new DetallePrestamo();detalle.setPrestamo(p);detalle.setEjemplar(e);p.getDetalles().add(detalle);
  }
  return respuesta(prestamos.save(p));
 }
 @Transactional public PrestamoRespuesta devolver(Long id,DevolucionRequest d){
  Prestamo p=exigir(id);if(!"ACTIVO".equals(p.getEstado())) throw new ConflictoException("Prestamo no activo");
  if(!List.of("BUENO","DANADO","EXTRAVIADO").contains(d.condicion())) throw new IllegalArgumentException("Condicion invalida");
  if(!"BUENO".equals(d.condicion())&&(d.observaciones()==null||d.observaciones().isBlank())) throw new IllegalArgumentException("Observaciones obligatorias para dano o extravio");
  for(DetallePrestamo detalle:p.getDetalles()){
   detalle.setCondicionDevolucion(d.condicion());detalle.setObservaciones(d.observaciones());
   Ejemplar e=detalle.getEjemplar();e.setEstado("BUENO".equals(d.condicion())?"DISPONIBLE":d.condicion());ejemplares.save(e);
  }
  p.setFechaDevolucion(LocalDate.now());p.setEstado("DEVUELTO");
  if(LocalDate.now().isAfter(p.getFechaLimite())||!"BUENO".equals(d.condicion())){
   Sancion s=new Sancion();s.setLector(p.getLector());s.setPrestamo(p);s.setMotivo(!"BUENO".equals(d.condicion())?d.condicion():"RETRASO");s.setMedida("REVISION_BIBLIOTECARIO");s.setEstado("VIGENTE");s.setFechaRegistro(LocalDate.now());sanciones.save(s);
  }
  return respuesta(prestamos.save(p));
 }
 @Transactional public PrestamoRespuesta renovar(Long id){
  Prestamo p=exigir(id);
  if(!"ACTIVO".equals(p.getEstado())||p.getFechaLimite().isBefore(LocalDate.now())||p.getRenovaciones()>=1||sanciones.existsByLectorIdAndEstado(p.getLector().getId(),"VIGENTE"))
   throw new ConflictoException("Renovacion no permitida");
  p.setFechaLimite(p.getFechaLimite().plusDays(7));p.setRenovaciones(p.getRenovaciones()+1);return respuesta(prestamos.save(p));
 }
 @Transactional(readOnly=true) public PrestamoRespuesta obtener(Long id){return respuesta(exigir(id));}
 private PrestamoRespuesta respuesta(Prestamo p){return new PrestamoRespuesta(p.getId(),p.getLector().getId(),p.getFechaPrestamo(),p.getFechaLimite(),p.getFechaDevolucion(),p.getEstado(),p.getRenovaciones(),p.getDetalles().stream().map(x->x.getEjemplar().getCodigo()).toList());}
}
