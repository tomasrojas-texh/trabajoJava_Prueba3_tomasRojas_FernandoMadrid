package com.taller.repository;

import com.taller.exception.RepuestoException;
import com.taller.model.Repuesto;

import java.util.List;
import java.util.Optional;

public interface RepuestoRepository {

    Repuesto crear(Repuesto repuesto) throws RepuestoException;

    void actualizar(Repuesto repuesto) throws RepuestoException;

    void eliminarPorId(Long id) throws RepuestoException;

    List<Repuesto> listar() throws RepuestoException;

    Optional<Repuesto> mostrarPorId(Long id) throws RepuestoException;
}
