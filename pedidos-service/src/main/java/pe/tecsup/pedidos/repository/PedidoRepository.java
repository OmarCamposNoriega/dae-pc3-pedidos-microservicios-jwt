package pe.tecsup.pedidos.repository;

import org.springframework.stereotype.Repository;
import pe.tecsup.pedidos.model.EstadoPedido;
import pe.tecsup.pedidos.model.Pedido;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Almacenamiento en memoria: los pedidos se pierden al reiniciar el servicio. */
@Repository
public class PedidoRepository {

    private final Map<Long, Pedido> pedidos = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    public Pedido registrar(String cliente, Long productoId, Integer cantidad, BigDecimal total) {
        Pedido pedido = new Pedido(secuencia.incrementAndGet(), cliente, productoId, cantidad, total,
                EstadoPedido.REGISTRADO);
        pedidos.put(pedido.id(), pedido);
        return pedido;
    }

    public List<Pedido> listar() {
        return pedidos.values().stream().sorted(Comparator.comparing(Pedido::id)).toList();
    }

    public List<Pedido> listarPorCliente(String cliente) {
        return listar().stream().filter(pedido -> pedido.cliente().equals(cliente)).toList();
    }

    public Optional<Pedido> buscarPorId(Long id) {
        return Optional.ofNullable(pedidos.get(id));
    }
}
