package com.resgistros.medicos.usuario.model;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.resgistros.medicos.doctor.model.Doctor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String nombreUsuario;

    // Cifrada: nunca se guarda ni se devuelve la clave original
    private String clave;

    private String nombreCompleto;

    @Enumerated(EnumType.STRING)
    private Rol rol;

    // Solo lo tienen los usuarios con rol DOCTOR
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    private boolean activo = true;

    // Va dentro del token. Al cambiar la clave sube, y los tokens anteriores dejan de servir
    private int versionToken;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant creadoEn;

    @UpdateTimestamp
    private Instant actualizadoEn;

}
