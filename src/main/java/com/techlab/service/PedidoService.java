package com.techlab.service;

import com.techlab.dto.PedidoRequest;
import com.techlab.exception.RecursoNoEncontradoException;
import com.techlab.exception.StockInsuficienteException;
import com.techlab.model.EstadoPedido;
import com.techlab.model.LineaPedido;
import com.techlab.model.Pedido;
import com.techlab.model.Producto;
import com.techlab.model.Usuario;
import com.techlab.repository.PedidoRepository;
import com.techlab.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final ProductoService productoService;
    private final UsuarioService usuarioService;

    public PedidoService(PedidoRepository pedidoRepository, ProductoRepository productoRepository,
                         ProductoService productoService, UsuarioService usuarioService) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.productoService = productoService;
        this.usuarioService = usuarioService;
    }

    public List<Pedido> listar() {
        return pedidoRepository.findAll();
    }

    public Pedido obtener(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el pedido con id " + id));
    }

    public List<Pedido> listarPorUsuario(Long usuarioId) {
        usuarioService.obtener(usuarioId); // si no existe lanza 404
        return pedidoRepository.findByUsuarioId(usuarioId);
    }

    // Si algo falla (por ejemplo no hay stock) se hace rollback y no se descuenta nada
    @Transactional
    public Pedido crear(PedidoRequest request) {
        Usuario usuario = usuarioService.obtener(request.getUsuarioId());

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(EstadoPedido.PENDIENTE);

        for (PedidoRequest.ItemPedido item : request.getItemsPedido()) {
            Producto producto = productoService.obtener(item.getProductoId());

            if (producto.getStock() < item.getCantidad()) {
                throw new StockInsuficienteException("Stock insuficiente para '" + producto.getNombre()
                        + "'. Disponible: " + producto.getStock() + ", solicitado: " + item.getCantidad());
            }

            // Descontar stock
            producto.setStock(producto.getStock() - item.getCantidad());
            productoRepository.save(producto);

            if (producto.getStock() <= ProductoService.STOCK_MINIMO) {
                System.out.println("ALERTA: el producto '" + producto.getNombre()
                        + "' llego al stock minimo (" + producto.getStock() + ")");
            }

            LineaPedido linea = new LineaPedido();
            linea.setPedido(pedido);
            linea.setProducto(producto);
            linea.setCantidad(item.getCantidad());
            linea.setPrecioUnitario(producto.getPrecio());
            pedido.getLineas().add(linea);
        }

        pedido.calcularTotal();
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido cambiarEstado(Long id, EstadoPedido nuevoEstado) {
        Pedido pedido = obtener(id);

        // Si se cancela un pedido, se devuelve el stock
        if (nuevoEstado == EstadoPedido.CANCELADO && pedido.getEstado() != EstadoPedido.CANCELADO) {
            for (LineaPedido linea : pedido.getLineas()) {
                Producto producto = linea.getProducto();
                producto.setStock(producto.getStock() + linea.getCantidad());
                productoRepository.save(producto);
            }
        }

        pedido.setEstado(nuevoEstado);
        return pedidoRepository.save(pedido);
    }
}
