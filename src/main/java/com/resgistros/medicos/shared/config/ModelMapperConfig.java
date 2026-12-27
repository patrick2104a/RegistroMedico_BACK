package com.resgistros.medicos.shared.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.resgistros.medicos.doctor.dto.DoctorResponse;
import com.resgistros.medicos.doctor.model.Doctor;
import com.resgistros.medicos.paciente.dto.PacienteResponse;
import com.resgistros.medicos.paciente.model.Paciente;

@Configuration 
public class ModelMapperConfig {

    @Bean 
    public ModelMapper modelMapper(){
        
        ModelMapper modelMapper = new ModelMapper();

        TypeMap<Paciente,PacienteResponse> typeMap=
            modelMapper.createTypeMap(Paciente.class, PacienteResponse.class);

        typeMap.addMapping(Paciente::getPersona, PacienteResponse::setPersonaResponse);
        
        TypeMap<Doctor, DoctorResponse> doctorMap =
                modelMapper.createTypeMap(
                    Doctor.class,
                    DoctorResponse.class
                );

        doctorMap.addMapping(
            Doctor::getPersona,
            DoctorResponse::setPersonaResponse
        );
        
        
        return modelMapper;
    }
    
}
