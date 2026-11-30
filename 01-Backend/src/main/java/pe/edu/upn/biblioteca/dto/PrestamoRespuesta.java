package pe.edu.upn.biblioteca.dto;
import java.time.LocalDate;
import java.util.List;
public record PrestamoRespuesta(Long id,Long lectorId,LocalDate fechaPrestamo,LocalDate fechaLimite,LocalDate fechaDevolucion,String estado,int renovaciones,List<String> codigosEjemplares) {}
