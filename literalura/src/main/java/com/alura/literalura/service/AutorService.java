package com.alura.literalura.service;

import com.alura.literalura.model.Autor;
import com.alura.literalura.repository.AutorRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class AutorService {
    private final AutorRepository autorRepository;

    public AutorService(AutorRepository autorRepository) {
        this.autorRepository = autorRepository;
    }

    public Autor guardarAutor(Autor autor) {
        return autorRepository.save(autor);
    }

    public Optional<Autor> buscarPorNombre(String nombre) {
        return autorRepository.findByNombreIgnoreCase(nombre);
    }

    public List<Autor> listarTodos() {
        return autorRepository.findAll();
    }

    public List<Autor> listarAutoresVivosPorAnio(Integer anio) {
        return autorRepository.findAutoresVivosPorAnio(anio);
    }
}
