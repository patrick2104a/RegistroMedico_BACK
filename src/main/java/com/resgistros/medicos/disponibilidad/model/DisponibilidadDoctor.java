package com.resgistros.medicos.disponibilidad.model;

import java.time.LocalTime;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.resgistros.medicos.doctor.model.Doctor;

import jakarta.persistence.Entity;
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
@Table(name = "disponibilidad_doctor")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DisponibilidadDoctor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    // 1 = Lunes ... 7 = Domingo (igual que java.time.DayOfWeek)
    @JdbcTypeCode(SqlTypes.SMALLINT)
    private Integer diaSemana;

    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Integer duracionMinutos;
    private boolean activo = true;

}
