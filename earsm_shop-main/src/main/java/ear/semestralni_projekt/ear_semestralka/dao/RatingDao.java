package ear.semestralni_projekt.ear_semestralka.dao;

import ear.semestralni_projekt.ear_semestralka.model.Rating;
import jakarta.persistence.NoResultException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class RatingDao extends BaseDao<Rating> {
    public RatingDao() {
        super(Rating.class);
    }

    // find rating by customer and product
    public Optional<Rating> findByUserAndProduct(Integer userId, Integer productId) {
        try {
            Rating rating = entityManager.createQuery(
                            "SELECT r FROM Rating r WHERE r.user.id = :user_id AND r.product.id = :pr_id",
                            Rating.class)
                    .setParameter("user_id", userId)
                    .setParameter("pr_id", productId)
                    .getSingleResult();
            return Optional.ofNullable(rating);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    // find average stars for product
    public Double findAverageByProduct(Integer productId) {
        try {
            return entityManager.createQuery(
                            "SELECT AVG(r.stars) FROM Rating r WHERE r.product.id = :pr_id",
                            Double.class)
                    .setParameter("pr_id", productId)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}