package pe.tecsup.pedidos.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.tecsup.pedidos.dto.LoginRequest;
import pe.tecsup.pedidos.dto.LoginResponse;
import pe.tecsup.pedidos.model.Usuario;
import pe.tecsup.pedidos.security.JwtService;
import pe.tecsup.pedidos.service.UsuarioService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    public AuthController(UsuarioService usuarioService, JwtService jwtService) {
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        Usuario usuario = usuarioService.autenticar(request.username(), request.password());
        return new LoginResponse(jwtService.generar(usuario), "Bearer", usuario.username(),
                usuario.rol().name(), jwtService.vigenciaEnSegundos());
    }
}
