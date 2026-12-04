package com.taller.dao;

import com.taller.exception.RepuestoException;
import com.taller.model.Repuesto;
import java.util.List;
import java.util.Optional;


public interface RepuestoDAO {

    Repuesto insertar(Repuesto repuesto) throws RepuestoException;

    boolean actualizar(Repuesto repuesto) throws RepuestoException;

    boolean eliminar(Long id) throws RepuestoException;

    List<Repuesto> listar() throws RepuestoException;

    Optional<Repuesto> buscarPorId(Long id) throws RepuestoException;
}
