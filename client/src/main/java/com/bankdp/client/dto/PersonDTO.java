package com.bankdp.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para Persona con validaciones mejoradas
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersonDTO {

    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Pattern(regexp = "^[a-zA-ZÀ-ÿ\\s]{2,100}$",
            message = "El nombre debe contener solo letras y espacios (2-100 caracteres)")
    @JsonProperty("nombre")
    private String nombre;

    @Pattern(regexp = "^(Masculino|Femenino|Otro)$",
            message = "El genero debe ser: Masculino, Femenino u Otro")
    @JsonProperty("genero")
    private String genero;

    @Min(value = 18, message = "La edad minima es 18 anos")
    @JsonProperty("edad")
    private Integer edad;

    @NotBlank(message = "La identificacion es obligatoria")
    @Pattern(regexp = "^[0-9]{10,13}$",
            message = "La identificacion debe tener entre 10 y 13 digitos")
    @JsonProperty("identificacion")
    private String identificacion;

    @JsonProperty("direccion")
    private String direccion;

    @Pattern(regexp = "^[0-9+\\-\\s()]{7,20}$",
            message = "Formato de telefono invalido (7-20 caracteres)")
    @JsonProperty("telefono")
    private String telefono;
}
