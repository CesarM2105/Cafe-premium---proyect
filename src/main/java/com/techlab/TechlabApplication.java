package com.techlab;

import com.techlab.model.Categoria;
import com.techlab.model.Usuario;
import com.techlab.repository.CategoriaRepository;
import com.techlab.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TechlabApplication {

    public static void main(String[] args) {
        SpringApplication.run(TechlabApplication.class, args);
    }

    // Carga unos datos iniciales si la base esta vacia
    @Bean
    CommandLineRunner cargarDatos(CategoriaRepository categoriaRepository, UsuarioRepository usuarioRepository) {
        return args -> {
            if (categoriaRepository.count() == 0) {
                categoriaRepository.save(new Categoria("Laptops"));
                categoriaRepository.save(new Categoria("Celulares"));
                categoriaRepository.save(new Categoria("Accesorios"));
            }
            if (usuarioRepository.count() == 0) {
                usuarioRepository.save(new Usuario("Usuario Demo", "demo@techlab.com"));
            }
        };
    }
}
