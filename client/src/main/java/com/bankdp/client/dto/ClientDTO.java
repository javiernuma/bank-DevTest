package com.bankdp.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para Cliente
 * Objeto de transferencia de datos que separa la capa de presentación del dominio
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientDTO {

    private Long id;

    @NotBlank(message = "El clienteId es obligatorio")
    @JsonProperty("clienteId")
    private String clienteId;

    @NotBlank(message = "La contraseña es obligatoria")
    @JsonProperty("contrasena")
    private String contrasena;

    @NotNull(message = "El estado es obligatorio")
    @JsonProperty("estado")
    private Boolean estado;

    @Valid
    @NotNull(message = "La información de persona es obligatoria")
    @JsonProperty("persona")
    private PersonDTO persona;

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @JsonProperty("updatedAt")
    private LocalDateTime updatedAt;
}