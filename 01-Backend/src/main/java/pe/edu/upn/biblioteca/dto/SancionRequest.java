package pe.edu.upn.biblioteca.dto;
import jakarta.validation.constraints.*;
public record SancionRequest(@NotNull Long lectorId,Long prestamoId,@NotBlank String motivo,@NotBlank String medida,@Min(1) @Max(90) Integer diasBloqueo,@Size(max=300) String observaciones) {}
