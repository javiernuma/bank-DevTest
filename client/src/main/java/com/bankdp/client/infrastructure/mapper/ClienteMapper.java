package com.bankdp.client.infrastructure.mapper;

import com.bankdp.client.domain.Cliente;
import com.bankdp.client.dto.ClientDTO;
import com.bankdp.client.dto.ClientResponseDTO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

/**
 * Mapper entre entidades y DTOs usando MapStruct
 * Implementa el patrón Mapper para separación de capas
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ClienteMapper {

    /**
     * Convierte Cliente a ClienteResponseDTO
     */
    @Mapping(source = "persona.nombre", target = "nombre")
    @Mapping(source = "persona.genero", target = "genero")
    @Mapping(source = "persona.edad", target = "edad")
    @Mapping(source = "persona.identificacion", target = "identificacion")
    @Mapping(source = "persona.direccion", target = "direccion")
    @Mapping(source = "persona.telefono", target = "telefono")
    ClientResponseDTO toResponseDTO(Cliente cliente);

    /**
     * Convierte ClienteDTO a Cliente
     */
    Cliente toEntity(ClientDTO clienteDTO);

    /**
     * Actualiza una entidad Cliente desde un DTO
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDto(ClientDTO dto, @MappingTarget Cliente entity);
}
