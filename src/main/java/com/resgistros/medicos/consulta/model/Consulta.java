package com.resgistros.medicos.consulta.model;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.resgistros.medicos.cita.model.Cita;
import com.resgistros.medicos.doctor.model.Doctor;
import com.resgistros.medicos.historia.model.HistoriaClinica;
import com.resgistros.medicos.triaje.model.Triaje;
import com.resgistros.medicos.usuario.model.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "consulta")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Consulta {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "historia_clinica_id")
    private HistoriaClinica historiaClinica;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    // Una sola consulta por cita
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cita_id")
    private Cita cita;

    // Puede ser null: el triaje es opcional
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "triaje_id")
    private Triaje triaje;

    private String motivoConsulta;
    private String anamnesis;
    private String examenFisico;
    private String examenAuxiliar;
    private String tratamiento;
    private String observaciones;

    @Enumerated(EnumType.STRING)
    private EstadoConsulta estado = EstadoConsulta.EN_CURSO;

    private Instant fechaAtencion;
    private Instant finalizadoEn;

    // Normalmente es el mismo doctor, pero también puede ser un administrador.
    // Son null en las consultas anteriores a los usuarios
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "iniciado_por")
    private Usuario iniciadoPor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modificado_por")
    private Usuario modificadoPor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "finalizado_por")
    private Usuario finalizadoPor;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant creadoEn;

    @UpdateTimestamp
    private Instant actualizadoEn;

}
