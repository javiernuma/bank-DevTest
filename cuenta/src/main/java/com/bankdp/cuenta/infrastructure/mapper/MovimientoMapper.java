package com.bankdp.cuenta.infrastructure.mapper;

import com.bankdp.cuenta.domain.Movimiento;
import com.bankdp.cuenta.dto.MovimientoDTO;
import com.bankdp.cuenta.dto.MovimientoResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MovimientoMapper {

    @Mapping(source = "cuenta.numeroCuenta", target = "numeroCuenta")
    MovimientoResponseDTO toResponseDTO(Movimiento movimiento);

    Movimiento toEntity(MovimientoDTO movimientoDTO);
}
