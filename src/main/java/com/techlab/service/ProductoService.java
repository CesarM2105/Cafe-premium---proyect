package com.techlab.service;

import com.techlab.exception.RecursoNoEncontradoException;
import com.techlab.model.Producto;
import com.techlab.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    // Si el stock es menor o igual a este numero se considera bajo
    public static final int STOCK_MINIMO = 5;

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;

    public ProductoService(ProductoRepository productoRepository, CategoriaService categoriaService) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
    }

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    public Producto obtener(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con id " + id));
    }

    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    public List<Producto> stockBajo() {
        return productoRepository.findByStockLessThanEqual(STOCK_MINIMO);
    }

    public Producto guardar(Producto producto) {
        if (producto.getCategoriaId() != null) {
            producto.setCategoria(categoriaService.obtener(producto.getCategoriaId()));
        }
        return productoRepository.save(producto);
    }

    public Producto actualizar(Long id, Producto datos) {
        Producto producto = obtener(id);
        producto.setNombre(datos.getNombre());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setStock(datos.getStock());
        producto.setImagenUrl(datos.getImagenUrl());
        if (datos.getCategoriaId() != null) {
            producto.setCategoria(categoriaService.obtener(datos.getCategoriaId()));
        }
        return productoRepository.save(producto);
    }

    public void eliminar(Long id) {
        Producto producto = obtener(id);
        productoRepository.delete(producto);
    }
}
