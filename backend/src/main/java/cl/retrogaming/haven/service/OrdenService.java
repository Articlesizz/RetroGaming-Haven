package cl.retrogaming.haven.service;

import cl.retrogaming.haven.dto.OrdenDto;
import cl.retrogaming.haven.dto.OrdenRequest;
import cl.retrogaming.haven.model.*;
import cl.retrogaming.haven.repository.OrdenRepository;
import cl.retrogaming.haven.repository.ProductoRepository;
import cl.retrogaming.haven.repository.UsuarioRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

/**
 * Lógica central de la tienda: registrar un pedido.
 * Toda la operación es una transacción: si una línea falla (sin stock, producto inexistente) no se descuenta nada.
 */
@Service
@Transactional
public class OrdenService {
    public record Resultado(OrdenDto orden, boolean creada) { }

    private final OrdenRepository ordenes;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public OrdenService(OrdenRepository ordenes, ProductoRepository productos, UsuarioRepository usuarios) {
        this.ordenes = ordenes;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    /** El administrador ve todos los pedidos; un cliente solo los suyos. */
    @Transactional(readOnly = true)
    public List<OrdenDto> listar(String usuarioId, boolean esAdmin) {
        List<Orden> lista = esAdmin ? ordenes.findAllByOrderByFechaCreacionAsc() : ordenes.findByUsuario_IdOrderByFechaCreacionAsc(usuarioId);
        return lista.stream().map(this::aDto).toList();
    }

    @Transactional(readOnly = true)
    public OrdenDto obtener(String id, String usuarioId, boolean esAdmin) {
        Orden orden = ordenes.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Pedido no encontrado"));
        verificarDueno(orden, usuarioId, esAdmin);
        return aDto(orden);
    }

    public Resultado crear(OrdenRequest datos, String usuarioId, boolean esAdmin) {
        String id = datos.id().trim();
        // Idempotencia: si el navegador reintenta el mismo pedido se devuelve el existente sin volver a cobrar ni descontar.
        var existente = ordenes.findById(id);
        if (existente.isPresent()) {
            verificarDueno(existente.get(), usuarioId, esAdmin);
            return new Resultado(aDto(existente.get()), false);
        }
        // Sin sesión el pedido queda como invitado (usuario null); con sesión se asocia a la cuenta.
        Usuario usuario = usuarioId == null ? null
            : usuarios.findById(usuarioId).orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Sesión inválida"));
        Orden orden = new Orden(id, usuario);

        Set<String> vistos = new HashSet<>();
        for (OrdenDto.Linea linea : datos.lines()) {
            String productoId = linea.productId() == null ? "" : linea.productId();
            if (!vistos.add(productoId)) throw new ResponseStatusException(BAD_REQUEST, "Producto duplicado en el carrito");
            Producto producto = productos.buscarParaActualizar(productoId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Producto no encontrado: " + productoId));
            int cantidad = linea.quantity() == null ? 0 : linea.quantity();
            producto.descontarStock(cantidad);
            orden.agregarDetalle(new DetalleOrden(orden, producto, cantidad));
        }

        orden.setTipoEntrega(TipoEntrega.desde(datos.delivery() == null ? null : datos.delivery().type()));
        OrdenDto.Cliente cliente = datos.customer();
        orden.setCliente(
            cliente != null && cliente.name() != null ? cliente.name() : (usuario == null ? null : usuario.getNombre()),
            cliente != null && cliente.lastName() != null ? cliente.lastName() : (usuario == null ? null : usuario.getApellido()),
            cliente != null && cliente.email() != null ? cliente.email() : (usuario == null ? null : usuario.getEmail()));
        OrdenDto.Direccion d = datos.address();
        if (d != null) orden.setDireccion(new DireccionEntrega(d.street(), d.department(), d.region(), d.comuna(), d.notes()));
        orden.setPago(datos.payment() != null && datos.payment().provider() != null ? datos.payment().provider() : "Simulación local",
            datos.payment() == null ? null : datos.payment().code());
        orden.calcularTotales();
        return new Resultado(aDto(ordenes.save(orden)), true);
    }

    private static void verificarDueno(Orden orden, String usuarioId, boolean esAdmin) {
        if (esAdmin) return;
        Usuario dueno = orden.getUsuario();
        // Un pedido de invitado se puede consultar por su id (la boleta), pero no aparece en listados ni en cuentas ajenas.
        if (dueno == null) {
            if (usuarioId != null) throw new ResponseStatusException(FORBIDDEN, "Este pedido pertenece a otro usuario");
            return;
        }
        if (!dueno.getId().equals(usuarioId))
            throw new ResponseStatusException(FORBIDDEN, "Este pedido pertenece a otro usuario");
    }

    public OrdenDto aDto(Orden o) {
        DireccionEntrega d = o.getDireccion();
        List<OrdenDto.Linea> lineas = o.getDetalles().stream().map(det -> new OrdenDto.Linea(
            det.getProducto().getId(), det.getNombreProducto(), det.getProducto().getImagen(),
            det.getPrecioUnitario(), det.getCantidad(), det.getSubtotal())).toList();
        return new OrdenDto(o.getId(), o.getCodigo(), o.getUsuario() == null ? null : o.getUsuario().getId(),
            new OrdenDto.Cliente(o.getClienteNombre(), o.getClienteApellido(), o.getClienteEmail()),
            d == null ? null : new OrdenDto.Direccion(d.getCalle(), d.getDepartamento(), d.getRegion(), d.getComuna(), d.getNotas()),
            lineas,
            new OrdenDto.Entrega(o.getTipoEntrega().valor(), o.getTipoEntrega().etiqueta(), o.getCostoDespacho()),
            o.getSubtotal(), o.getCostoDespacho(), o.getTotal(), o.getEstado(),
            new OrdenDto.Pago(o.getPagoProveedor(), o.getPagoCodigo()),
            o.getFechaCreacion().toString());
    }
}
