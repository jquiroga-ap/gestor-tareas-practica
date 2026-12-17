package com.curso.tareas.service;

import com.curso.tareas.model.Tarea;
import com.curso.tareas.repository.TareaRepository;

import java.util.List;

public class TareaService {

    private final TareaRepository repository;

    public TareaService(TareaRepository repository) {
        this.repository = repository;
    }

    public Tarea crear(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título no puede ser vaciío");
        }
        return repository.save(new Tarea(null, titulo.trim()));
    }

    public List<Tarea> listar() {
        return repository.findAll();
    }

    public Tarea buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TareaNoEncontradaException(id));
    }

    public List<Tarea> buscar(String texto) {
        var buscado = texto.toLowerCase();
        return repository.findAll().stream()
                .filter(tarea -> tarea.titulo().toLowerCase().contains(buscado))
                .toList();
    }

    /*
    Leelo así, línea por línea:

    1. repository.findAll().stream(): "de todas las tareas…"
    2. .filter(tarea -> ...): "…quedate con las que cumplen esta condición…" (la condición es una lambda: dada una tarea, ¿su título contiene el texto?)
    3. .toList(): "…y juntalas en una lista".

    Es lo mismo que el for con el if de antes, sin crear la lista a mano.

    public List<Tarea> buscar(String texto) {
        String buscado = texto.toLowerCase();
        List<Tarea> encontradas = new ArrayList<>();
        for (Tarea tarea : repository.findAll()) {
            if (tarea.titulo().toLowerCase().contains(buscado)) {
                encontradas.add(tarea);
            }
        }
        return encontradas;
    } */

    public List<Tarea> pendientes() {
        return repository.findAll().stream()
                .filter(tarea -> !tarea.hecha())
                .toList();
    }

    public Tarea completar(Long id) {
        var tarea = buscarPorId(id);
        return repository.save(tarea.completada());
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new TareaNoEncontradaException(id);
        }
        repository.deleteById(id);
    }
}
