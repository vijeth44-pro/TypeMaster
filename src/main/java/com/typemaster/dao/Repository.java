package com.typemaster.dao;

import com.typemaster.exception.DatabaseException;

import java.util.List;
import java.util.Optional;

/**
 * Generic persistence repository contract.
 * Demonstrates Java Generics and Interfaces.
 *
 * @param <T>  entity type
 * @param <ID> primary key type
 */
public interface Repository<T, ID> {

    T save(T entity) throws DatabaseException;

    Optional<T> findById(ID id) throws DatabaseException;

    List<T> findAll() throws DatabaseException;

    boolean deleteById(ID id) throws DatabaseException;
}
