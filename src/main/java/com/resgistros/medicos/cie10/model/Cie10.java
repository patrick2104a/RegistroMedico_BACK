package com.resgistros.medicos.cie10.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Catálogo de enfermedades. La API solo lo lee. */
@Entity
@Table(name = "cie10")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Cie10 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String clave;
    private String descripcion;
    private String grupo;

}
