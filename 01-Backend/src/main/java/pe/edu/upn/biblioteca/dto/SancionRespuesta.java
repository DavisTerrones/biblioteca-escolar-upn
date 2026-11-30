package pe.edu.upn.biblioteca.dto;
import java.time.LocalDate;
public record SancionRespuesta(Long id,Long lectorId,Long prestamoId,String motivo,String medida,String estado,LocalDate fechaRegistro,LocalDate fechaFin) {}
