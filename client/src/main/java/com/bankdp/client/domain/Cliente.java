package com.bankdp.client.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "cliente", indexes = {
        @Index(name = "idx_cliente_cliente_id", columnList = "clienteId"),
        @Index(name = "idx_cliente_estado", columnList = "estado")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El clienteId es obligatorio")
    @Column(name = "cliente_id", nullable = false, unique = true, length = 50)
    private String clienteId;

    @NotBlank(message = "La contraseña es obligatoria")
    @Column(nullable = false)
    private String contrasena;

    @Column(nullable = false)
    @Builder.Default
    private Boolean estado = true;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    @JoinColumn(name = "persona_id", nullable = false, unique = true)
    private Persona persona;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public void validate() {
        if (clienteId == null || clienteId.trim().isEmpty()) {
            throw new IllegalArgumentException("El clienteId es obligatorio");
        }
        if (contrasena == null || contrasena.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }
        if (persona == null) {
            throw new IllegalArgumentException("La información de persona es obligatoria");
        }
        persona.validate();
    }

    public void activar() {
        this.estado = true;
    }

    public void desactivar() {
        this.estado = false;
    }

    public boolean estaActivo() {
        return Boolean.TRUE.equals(this.estado);
    }

    public void actualizarContrasena(String nuevaContrasenaEncriptada) {
        if (nuevaContrasenaEncriptada == null || nuevaContrasenaEncriptada.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía");
        }
        this.contrasena = nuevaContrasenaEncriptada;
    }

    public String getNombreCompleto() {
        return persona != null ? persona.getNombre() : "";
    }

    public String getIdentificacion() {
        return persona != null ? persona.getIdentificacion() : "";
    }
}
