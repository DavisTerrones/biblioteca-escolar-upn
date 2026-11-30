package pe.edu.upn.biblioteca.dto;
import jakarta.validation.constraints.*;
public record DevolucionRequest(@NotBlank String condicion,@Size(max=300) String observaciones) {}
