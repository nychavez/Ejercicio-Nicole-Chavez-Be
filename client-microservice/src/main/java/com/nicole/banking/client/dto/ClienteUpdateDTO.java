package com.nicole.banking.client.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ClienteUpdateDTO {
    @Size(max = 100)
    private String nombre;

    @Pattern(regexp = "^[MF]$")
    private String genero;

    @NotNull(message = "La edad es obligatoria")
    @Min(value = 18, message = "La edad mínima permitida es 18 años")
    @Max(value = 100, message = "La edad máxima permitida es 100 años")
    private Integer edad;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 200, message = "La dirección no debe superar los 200 caracteres")
    private String direccion;

    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(regexp = "^[0-9]{7,15}$", message = "El teléfono debe contener entre 7 y 15 dígitos")
    private String telefono;

    @NotNull(message = "La contraseña es obligatoria")
    private String contrasena;
    private Boolean estado;
}