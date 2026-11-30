package pe.edu.upn.biblioteca.dto;
import java.util.List;
import jakarta.validation.constraints.*;
public record PrestamoRequest(@NotNull Long lectorId,@NotEmpty @Size(max=2) List<@NotBlank String> codigosEjemplares) {}
