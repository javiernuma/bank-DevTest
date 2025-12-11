package com.bankdp.cuenta.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporteDTO {

    @JsonProperty("cliente")
    private String cliente;

    @JsonProperty("clienteId")
    private String clienteId;

    @JsonProperty("fechaInicio")
    private String fechaInicio;

    @JsonProperty("fechaFin")
    private String fechaFin;

    @JsonProperty("cuentas")
    private List<CuentaReporteDTO> cuentas;
}