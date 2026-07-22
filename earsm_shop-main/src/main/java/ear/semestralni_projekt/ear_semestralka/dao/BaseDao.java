package ear.semestralni_projekt.ear_semestralka.dao;

import ear.semestralni_projekt.ear_semestralka.exeption.ShopPersistenceException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Objects;

public abstract class BaseDao<T> {

    @PersistenceContext
    protected EntityManager entityManager;

    private final Class<T> entityClass;

    public BaseDao(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    public void persist(T entity) {
        Objects.requireNonNull(entity);
        try {
            entityManager.persist(entity);
        } catch (RuntimeException e) {
            throw new ShopPersistenceException("Failed to persist entity: " + entity.getClass().getSimpleName(), e);
        }
    }

    public T find(Object id) {
        Objects.requireNonNull(id);
        return entityManager.find(entityClass, id);
    }

    public T update(T entity) {
        Objects.requireNonNull(entity);
        try {
            return entityManager.merge(entity);
        } catch (RuntimeException e) {
            throw new ShopPersistenceException("Failed to update entity: " + entity.getClass().getSimpleName(), e);
        }
    }

    public void delete(T entity) {
        try {
            entityManager.remove(entityManager.contains(entity) ? entity : entityManager.merge(entity));
        } catch (RuntimeException e) {
            throw new ShopPersistenceException("Failed to delete entity: " + entity.getClass().getSimpleName(), e);
        }
    }

    public List<T> findAll() {
        try{
            return entityManager
                    .createQuery("SELECT e FROM " + entityClass.getSimpleName() + " e", entityClass)
                    .getResultList();
        } catch (RuntimeException e) {
            throw new ShopPersistenceException("Failed to find all entities of type: " + entityClass.getSimpleName(), e);
        }
    }
}