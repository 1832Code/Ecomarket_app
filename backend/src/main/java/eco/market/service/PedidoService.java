package eco.market.service;

import eco.market.dto.PedidoRequest;
import eco.market.entity.DetallePedido;
import eco.market.entity.Pedido;
import eco.market.entity.Producto;
import eco.market.entity.Usuario;
import eco.market.repository.DetallePedidoRepository;
import eco.market.repository.PedidoRepository;
import eco.market.repository.ProductoRepository;
import eco.market.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private DetallePedidoRepository detallePedidoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    public Pedido crearPedido(PedidoRequest request, String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setDireccionEnvio(request.getDireccionEnvio());
        pedido.setMetodoPago(request.getMetodoPago());
        pedido.setTotal(request.getTotal());

        pedido = pedidoRepository.save(pedido);

        List<DetallePedido> detalles = new ArrayList<>();

        for (PedidoRequest.DetallePedidoRequest detalleReq : request.getDetalles()) {
            Producto producto = productoRepository.findById(detalleReq.getProductoId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + detalleReq.getProductoId()));

            if (producto.getStock() < detalleReq.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para producto: " + producto.getNombreProducto());
            }

            // Actualizar stock
            producto.setStock(producto.getStock() - detalleReq.getCantidad());
            productoRepository.save(producto);

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setCantidad(detalleReq.getCantidad());
            detalle.setPrecioUnitario(detalleReq.getPrecioUnitario());
            detalle.setSubtotal(detalleReq.getPrecioUnitario().multiply(new BigDecimal(detalleReq.getCantidad())));

            detalles.add(detalle);
        }

        detallePedidoRepository.saveAll(detalles);
        pedido.setDetalles(detalles);

        return pedido;
    }

    public List<Pedido> obtenerMisPedidos(String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return pedidoRepository.findByUsuario_UsuarioId(usuario.getUsuarioId());
    }

    public void actualizarEstado(Integer pedidoId, String nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));

        pedido.setEstado(nuevoEstado);
        pedidoRepository.save(pedido);
    }
}
