package com.resgistros.medicos.usuario.service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.doctor.model.Doctor;
import com.resgistros.medicos.doctor.repositories.DoctorRepositorie;
import com.resgistros.medicos.seguridad.service.UsuarioActual;
import com.resgistros.medicos.shared.exception.BusinessException;
import com.resgistros.medicos.shared.exception.ConflictException;
import com.resgistros.medicos.shared.exception.ResourceNotFoundException;
import com.resgistros.medicos.usuario.dto.UsuarioDatosRequest;
import com.resgistros.medicos.usuario.dto.UsuarioRequest;
import com.resgistros.medicos.usuario.dto.UsuarioResponse;
import com.resgistros.medicos.usuario.model.Rol;
import com.resgistros.medicos.usuario.model.Usuario;
import com.resgistros.medicos.usuario.repositories.UsuarioRepositorie;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImp implements UsuarioService {

    private static final int CLAVE_MINIMO = 8;
    // BCrypt solo admite 72 bytes; una ñ o una tilde ocupan 2
    private static final int CLAVE_MAXIMO_BYTES = 72;

    private final UsuarioRepositorie usuarioRepositorie;
    private final DoctorRepositorie doctorRepositorie;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioActual usuarioActual;

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepositorie.findAllByOrderByNombreCompletoAsc().stream().map(UsuarioResponse::de).toList();
    }

    @Override
    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {

        // Siempre en minúsculas: "Maria" y "maria" son el mismo usuario
        String nombreUsuario = request.getNombreUsuario().toLowerCase(Locale.ROOT);

        if (usuarioRepositorie.existsByNombreUsuario(nombreUsuario))
            throw new ConflictException("El nombre de usuario ya existe");

        Doctor doctor = buscarDoctor(request);
        if (doctor != null && usuarioRepositorie.existsByDoctor_Id(doctor.getId()))
            throw new ConflictException("Ese doctor ya tiene un usuario");

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setClave(cifrar(request.getClave()));
        usuario.setNombreCompleto(request.getNombreCompleto().trim());
        usuario.setRol(request.getRol());
        usuario.setDoctor(doctor);

        return UsuarioResponse.de(usuarioRepositorie.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse modificar(UUID id, UsuarioDatosRequest request) {

        Usuario usuario = buscar(id);

        // Así siempre queda al menos un administrador
        if (esElMismo(usuario) && request.getRol() != usuario.getRol())
            throw new ConflictException("No puede cambiar su propio rol");

        Doctor doctor = buscarDoctor(request);
        if (doctor != null && usuarioRepositorie.existsByDoctor_IdAndIdNot(doctor.getId(), id))
            throw new ConflictException("Ese doctor ya tiene un usuario");

        usuario.setNombreCompleto(request.getNombreCompleto().trim());
        usuario.setRol(request.getRol());
        usuario.setDoctor(doctor);

        return UsuarioResponse.de(usuarioRepositorie.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse cambiarEstado(UUID id, boolean activo) {

        Usuario usuario = buscar(id);

        if (!activo && esElMismo(usuario))
            throw new ConflictException("No puede desactivar su propio usuario");

        usuario.setActivo(activo);
        return UsuarioResponse.de(usuarioRepositorie.save(usuario));
    }

    @Override
    @Transactional
    public void restablecerClave(UUID id, String clave) {
        guardarClave(buscar(id), clave);
    }

    @Override
    @Transactional
    public void cambiarMiClave(String claveActual, String claveNueva) {

        Usuario usuario = buscar(usuarioActual.obtener().id());

        if (!passwordEncoder.matches(claveActual, usuario.getClave()))
            throw new BusinessException("La clave actual no es correcta");

        guardarClave(usuario, claveNueva);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtenerMisDatos() {
        return UsuarioResponse.de(buscar(usuarioActual.obtener().id()));
    }

    // Al subir la versión, los tokens entregados con la clave anterior dejan de servir
    private void guardarClave(Usuario usuario, String clave) {
        usuario.setClave(cifrar(clave));
        usuario.setVersionToken(usuario.getVersionToken() + 1);
        usuarioRepositorie.save(usuario);
    }

    private String cifrar(String clave) {
        if (clave.length() < CLAVE_MINIMO)
            throw new BusinessException("La clave debe tener al menos " + CLAVE_MINIMO + " caracteres");
        if (clave.getBytes(StandardCharsets.UTF_8).length > CLAVE_MAXIMO_BYTES)
            throw new BusinessException("La clave es demasiado larga");
        return passwordEncoder.encode(clave);
    }

    private Doctor buscarDoctor(UsuarioDatosRequest request) {

        if (request.getRol() != Rol.DOCTOR) {
            if (request.getDoctorId() != null)
                throw new BusinessException("Solo un usuario con rol DOCTOR puede tener un doctor asignado");
            return null;
        }

        if (request.getDoctorId() == null)
            throw new BusinessException("Indique a que doctor pertenece el usuario");

        return doctorRepositorie.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));
    }

    private Usuario buscar(UUID id) {
        return usuarioRepositorie.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    private boolean esElMismo(Usuario usuario) {
        return usuario.getId().equals(usuarioActual.obtener().id());
    }

}
