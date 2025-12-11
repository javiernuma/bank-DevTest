package com.bankdp.client.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Entidad Persona - Clase base para Cliente
 * Representa una persona física con información personal básica
 */
@Entity
@Table(name = "persona", indexes = {
        @Index(name = "idx_persona_identificacion", columnList = "identificacion")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false, length = 255)
    private String nombre;

    @Column(length = 20)
    private String genero;

    @Positive(message = "La edad debe ser un número positivo")
    @Column
    private Integer edad;

    @NotBlank(message = "La identificación es obligatoria")
    @Column(nullable = false, unique = true, length = 50)
    private String identificacion;

    @Column(length = 500)
    private String direccion;

    @Pattern(regexp = "^[0-9+\\-\\s()]*$", message = "Formato de teléfono inválido")
    @Column(length = 20)
    private String telefono;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Valida que los datos básicos de la persona sean correctos
     */
    public void validate() {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (identificacion == null || identificacion.trim().isEmpty()) {
            throw new IllegalArgumentException("La identificación no puede estar vacía");
        }
        if (edad != null && edad < 0) {
            throw new IllegalArgumentException("La edad no puede ser negativa");
        }
    }

    /**
     * Actualiza la información personal
     */
    public void actualizarInformacion(String nombre, String direccion, String telefono) {
        if (nombre != null && !nombre.trim().isEmpty()) {
            this.nombre = nombre;
        }
        this.direccion = direccion;
        this.telefono = telefono;
    }
}