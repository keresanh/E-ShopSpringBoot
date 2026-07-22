package ear.semestralni_projekt.ear_semestralka.dao;

import ear.semestralni_projekt.ear_semestralka.model.Product;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public class ProductDao extends BaseDao<Product>{
    public ProductDao() { super(Product.class); }

    public List<Product> findProductsByName(String name) {
        return entityManager.createQuery(
                        "SELECT p FROM Product p WHERE LOWER(p.name) LIKE :name", Product.class)
                .setParameter("name", "%" + name.toLowerCase() + "%")
                .getResultList();
    }

    public List<Product> findByType(String type) {
        return entityManager
                .createNamedQuery("Product.findByType", Product.class)
                .setParameter("type", type)
                .getResultList();
    }

    public List<Product> findByPriceRange(BigDecimal min, BigDecimal max) {
        return entityManager
                .createNamedQuery("Product.findByPriceRange", Product.class)
                .setParameter("min", min)
                .setParameter("max", max)
                .getResultList();
    }

}
