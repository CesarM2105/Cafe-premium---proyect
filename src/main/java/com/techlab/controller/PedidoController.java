package com.techlab.controller;

import com.techlab.dto.PedidoRequest;
import com.techlab.model.EstadoPedido;
import com.techlab.model.Pedido;
import com.techlab.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public ResponseEntity<List<Pedido>> listar() {
        return ResponseEntity.ok(pedidoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.obtener(id));
    }

    @PostMapping
    public ResponseEntity<Pedido> crear(@Valid @RequestBody PedidoRequest request) {
        return new ResponseEntity<>(pedidoService.crear(request), HttpStatus.CREATED);
    }

    // Body: { "estado": "CONFIRMADO" }
    @PutMapping("/{id}/estado")
    public ResponseEntity<Pedido> cambiarEstado(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String estado = body.get("estado");
        if (estado == null) {
            throw new IllegalArgumentException("Falta el campo 'estado'");
        }
        EstadoPedido nuevoEstado = EstadoPedido.valueOf(estado.toUpperCase());
        return ResponseEntity.ok(pedidoService.cambiarEstado(id, nuevoEstado));
    }
}
