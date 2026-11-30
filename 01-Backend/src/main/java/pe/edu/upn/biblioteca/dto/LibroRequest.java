package pe.edu.upn.biblioteca.dto;

import jakarta.validation.constraints.*;

public record LibroRequest(
    @NotBlank @Size(max=150) String titulo,
    @NotBlank @Size(max=100) String autor,
    @Size(max=100) String editorial,
    @Min(1000) Integer anioEdicion,
    @Pattern(regexp="^([0-9]{10}|[0-9]{13})$", message="ISBN debe tener 10 o 13 digitos") String isbn,
    @NotBlank @Size(max=100) String categoria,
    @Size(max=20) String nivelRecomendado,
    @NotBlank @Size(max=100) String ubicacion,
    @Size(max=500) String descripcion,
    @Size(max=255) String portadaUrl,
    @Min(1) Integer cantidadEjemplares
) {}
