package com.bankdp.client.infrastructure.repository;


import com.bankdp.client.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository para Cliente
 * Implementa el patrón Repository para abstracción de acceso a datos
 */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /**
     * Busca un cliente por su clienteId único
     */
    Optional<Cliente> findByClienteId(String clienteId);

    /**
     * Busca un cliente por la identificación de la persona asociada
     */
    @Query("SELECT c FROM Cliente c WHERE c.persona.identificacion = :identificacion")
    Optional<Cliente> findByPersonaIdentificacion(@Param("identificacion") String identificacion);

    /**
     * Verifica si existe un cliente con el clienteId dado
     */
    boolean existsByClienteId(String clienteId);

    /**
     * Verifica si existe un cliente con la identificación de persona dada
     */
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Cliente c WHERE c.persona.identificacion = :identificacion")
    boolean existsByPersonaIdentificacion(@Param("identificacion") String identificacion);

    /**
     * Busca clientes activos o inactivos
     */
    @Query("SELECT c FROM Cliente c WHERE c.estado = :estado")
    java.util.List<Cliente> findByEstado(@Param("estado") Boolean estado);
}