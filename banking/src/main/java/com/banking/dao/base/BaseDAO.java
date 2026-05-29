package com.banking.dao.base;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * OOP — Generic DAO interface.
 * Defines the standard CRUD contract every DAO must fulfill.
 *
 * @param <T>  the model type
 * @param <ID> the primary key type
 */
public interface BaseDAO<T, ID> {

    T create(T entity, Long performedBy) throws SQLException;

    Optional<T> findById(ID id) throws SQLException;

    List<T> findAll() throws SQLException;

    void update(T entity, Long performedBy) throws SQLException;

    void delete(ID id, Long performedBy) throws SQLException;
}
