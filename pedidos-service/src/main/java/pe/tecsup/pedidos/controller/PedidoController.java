package pe.tecsup.pedidos.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.tecsup.pedidos.dto.PedidoRequest;
import pe.tecsup.pedidos.model.Pedido;
import pe.tecsup.pedidos.service.PedidoService;

import java.util.List;

/** El usuario y su rol salen siempre del token (Authentication), nunca del cuerpo de la petición. */
@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido registrar(@Valid @RequestBody PedidoRequest request, Authentication auth) {
        return service.registrar(request, auth.getName(), esAdmin(auth));
    }

    /** Solo ADMIN: la regla está en SecurityConfig. */
    @GetMapping
    public List<Pedido> listarTodos() {
        return service.listarTodos();
    }

    @GetMapping("/mis-pedidos")
    public List<Pedido> misPedidos(Authentication auth) {
        return service.listarPorCliente(auth.getName());
    }

    @GetMapping("/{id}")
    public Pedido obtener(@PathVariable("id") Long id, Authentication auth) {
        return service.obtener(id, auth.getName(), esAdmin(auth));
    }

    private boolean esAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(rol -> rol.getAuthority().equals("ROLE_ADMIN"));
    }
}
