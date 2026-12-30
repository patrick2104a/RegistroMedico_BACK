package com.resgistros.medicos.triaje.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import com.resgistros.medicos.cita.model.Cita;
import com.resgistros.medicos.historia.model.HistoriaClinica;
import com.resgistros.medicos.usuario.model.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "triaje")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Triaje {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Un paciente tiene una historia, pero muchos triajes a lo largo del tiempo
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "historia_clinica_id")
    private HistoriaClinica historiaClinica;

    // Un solo triaje por cita
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cita_id")
    private Cita cita;

    private Short frecuenciaCardiaca;
    private String presionArterial;
    private Short frecuenciaRespiratoria;
    private BigDecimal temperatura;

    @Column(name = "saturacion_o2")
    private Short saturacionO2;

    private BigDecimal pesoKg;

    @Column(name = "talla_m")
    private BigDecimal tallaM;
    
    private Instant fechaRegistro;

    // Son null en los triajes anteriores a los usuarios
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registrado_por")
    private Usuario registradoPor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modificado_por")
    private Usuario modificadoPor;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant creadoEn;

}
