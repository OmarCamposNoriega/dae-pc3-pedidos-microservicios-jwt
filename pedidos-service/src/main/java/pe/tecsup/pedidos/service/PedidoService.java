package pe.tecsup.pedidos.service;

import org.springframework.stereotype.Service;
import pe.tecsup.pedidos.client.CatalogoClient;
import pe.tecsup.pedidos.dto.DisponibilidadProducto;
import pe.tecsup.pedidos.dto.PedidoRequest;
import pe.tecsup.pedidos.exception.AccesoDenegadoException;
import pe.tecsup.pedidos.exception.PedidoNoEncontradoException;
import pe.tecsup.pedidos.exception.StockInsuficienteException;
import pe.tecsup.pedidos.model.Pedido;
import pe.tecsup.pedidos.repository.PedidoRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository repository;
    private final CatalogoClient catalogoClient;

    public PedidoService(PedidoRepository repository, CatalogoClient catalogoClient) {
        this.repository = repository;
        this.catalogoClient = catalogoClient;
    }

    /** El pedido se guarda en la última línea: si algo falla antes, no queda registrado. */
    public Pedido registrar(PedidoRequest request, String usuario, boolean esAdmin) {
        if (!esAdmin && !request.cliente().equals(usuario)) {
            throw new AccesoDenegadoException("No puedes registrar pedidos a nombre de otro cliente");
        }
        DisponibilidadProducto producto =
                catalogoClient.consultarDisponibilidad(request.productoId(), request.cantidad());
        if (!producto.disponible()) {
            throw new StockInsuficienteException(producto.nombre(), producto.stock(), request.cantidad());
        }
        BigDecimal total = producto.precio().multiply(BigDecimal.valueOf(request.cantidad()));
        return repository.registrar(request.cliente(), request.productoId(), request.cantidad(), total);
    }

    public List<Pedido> listarTodos() {
        return repository.listar();
    }

    public List<Pedido> listarPorCliente(String cliente) {
        return repository.listarPorCliente(cliente);
    }

    public Pedido obtener(Long id, String usuario, boolean esAdmin) {
        Pedido pedido = repository.buscarPorId(id).orElseThrow(() -> new PedidoNoEncontradoException(id));
        if (!esAdmin && !pedido.cliente().equals(usuario)) {
            throw new AccesoDenegadoException("El pedido pertenece a otro cliente");
        }
        return pedido;
    }
}
