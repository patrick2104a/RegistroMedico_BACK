package com.resgistros.medicos.diagnostico.model;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import com.resgistros.medicos.cie10.model.Cie10;
import com.resgistros.medicos.consulta.model.Consulta;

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
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "consulta_diagnostico")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ConsultaDiagnostico {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consulta_id")
    private Consulta consulta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cie10_id")
    private Cie10 cie10;

    @Column(name = "es_principal")
    private boolean principal;

    @Enumerated(EnumType.STRING)
    private TipoDiagnostico tipoDiagnostico;

    private String observacion;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant creadoEn;

}
