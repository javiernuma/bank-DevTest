package com.bankdp.cuenta.infrastructure.mapper;

import com.bankdp.cuenta.domain.Cuenta;
import com.bankdp.cuenta.dto.CuentaDTO;
import com.bankdp.cuenta.dto.CuentaResponseDTO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CuentaMapper {

    CuentaResponseDTO toResponseDTO(Cuenta cuenta);

    Cuenta toEntity(CuentaDTO cuentaDTO);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDto(CuentaDTO dto, @MappingTarget Cuenta entity);
}
