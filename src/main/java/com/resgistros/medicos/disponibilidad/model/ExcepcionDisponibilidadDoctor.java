package com.resgistros.medicos.disponibilidad.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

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
@Table(name = "excepcion_disponibilidad_doctor")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExcepcionDisponibilidadDoctor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    private LocalDate fecha;

    // true = no atiende; false = atiende horas adicionales
    private boolean bloqueado = true;

    // Sin horas, el bloqueo es de todo el día
    private LocalTime horaInicio;
    private LocalTime horaFin;

    // Solo para horas adicionales
    private Integer duracionMinutos;

    private String motivo;

    public boolean esDiaCompleto() {
        return horaInicio == null;
    }

}
