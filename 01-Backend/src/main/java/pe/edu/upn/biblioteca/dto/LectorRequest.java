package pe.edu.upn.biblioteca.dto;
import jakarta.validation.constraints.*;
public record LectorRequest(
 @NotBlank @Pattern(regexp="[0-9]{8}") String dni,
 String codigoEstudiante,
 @NotBlank @Size(max=60) String nombres,
 @NotBlank @Size(max=60) String apellidos,
 @NotBlank @Pattern(regexp="PRIMARIA|SECUNDARIA") String nivel,
 @NotBlank String grado,@NotBlank String seccion,
 @NotBlank @Pattern(regexp="MANANA|TARDE") String turno,
 @Pattern(regexp="[0-9]{8}") String tutorDni,
 String tutorNombres,String tutorApellidos,
 @Pattern(regexp="9[0-9]{8}") String tutorTelefono
) {}
