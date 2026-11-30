package pe.edu.upn.biblioteca.service;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upn.biblioteca.dto.*;
import pe.edu.upn.biblioteca.entity.*;
import pe.edu.upn.biblioteca.repository.*;
import pe.edu.upn.biblioteca.exception.*;
@Service
public class LectorService {
 private final LectorRepository lectores; private final TutorRepository tutores;
 public LectorService(LectorRepository lectores,TutorRepository tutores){this.lectores=lectores;this.tutores=tutores;}
 @Transactional(readOnly=true) public List<LectorRespuesta> listar(){return lectores.findAll().stream().map(this::respuesta).toList();}
 @Transactional(readOnly=true) public LectorRespuesta obtener(Long id){return respuesta(exigir(id));}
 public Lector exigir(Long id){return lectores.findById(id).orElseThrow(()->new RecursoNoEncontradoException("Lector no encontrado: "+id));}
 @Transactional public LectorRespuesta crear(LectorRequest d){
  if(lectores.findByDni(d.dni()).isPresent()) throw new ConflictoException("DNI de lector duplicado");
  Lector l=new Lector();aplicar(l,d);return respuesta(lectores.save(l));
 }
 @Transactional public LectorRespuesta actualizar(Long id,LectorRequest d){
  Lector l=exigir(id);
  if(lectores.findByDni(d.dni()).filter(x->!x.getId().equals(id)).isPresent()) throw new ConflictoException("DNI de lector duplicado");
  aplicar(l,d);return respuesta(lectores.save(l));
 }
 private void aplicar(Lector l,LectorRequest d){
  l.setDni(d.dni());l.setCodigoEstudiante(d.codigoEstudiante());l.setNombres(d.nombres());l.setApellidos(d.apellidos());
  l.setNivel(d.nivel());l.setGrado(d.grado());l.setSeccion(d.seccion());l.setTurno(d.turno());
  if("PRIMARIA".equals(d.nivel())){
   if(d.tutorDni()==null || d.tutorNombres()==null || d.tutorApellidos()==null || d.tutorTelefono()==null)
    throw new IllegalArgumentException("Primaria requiere DNI, nombres, apellidos y telefono del tutor");
   Tutor t=tutores.findByDni(d.tutorDni()).orElseGet(Tutor::new);
   t.setDni(d.tutorDni());t.setNombres(d.tutorNombres());t.setApellidos(d.tutorApellidos());t.setTelefono(d.tutorTelefono());
   l.setTutor(tutores.save(t));
  } else l.setTutor(null);
 }
 private LectorRespuesta respuesta(Lector l){return new LectorRespuesta(l.getId(),l.getDni(),l.getCodigoEstudiante(),l.getNombres(),l.getApellidos(),l.getNivel(),l.getGrado(),l.getSeccion(),l.getTurno(),l.getTutor()==null?null:l.getTutor().getId());}
}
