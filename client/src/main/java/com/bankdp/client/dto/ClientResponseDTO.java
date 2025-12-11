package com.bankdp.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientResponseDTO {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("clienteId")
    private String clienteId;

    @JsonProperty("estado")
    private Boolean estado;

    @JsonProperty("nombre")
    private String nombre;

    @JsonProperty("genero")
    private String genero;

    @JsonProperty("edad")
    private Integer edad;

    @JsonProperty("identificacion")
    private String identificacion;

    @JsonProperty("direccion")
    private String direccion;

    @JsonProperty("telefono")
    private String telefono;

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @JsonProperty("updatedAt")
    private LocalDateTime updatedAt;
}
