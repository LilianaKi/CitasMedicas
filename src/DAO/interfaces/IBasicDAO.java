/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package DAO.interfaces;

/**
 *
 * @author rogger
 */import java.util.List;

/**
 * Interface genérica para operaciones CRUD básicas
 * ISP: Interface pequeña solo con operaciones básicas
 */
public interface IBasicDAO<T, ID> {
    T save(T entity);
    T findById(ID id);
    boolean update(T entity);
    boolean delete(ID id);
    List<T> findAll();
}
