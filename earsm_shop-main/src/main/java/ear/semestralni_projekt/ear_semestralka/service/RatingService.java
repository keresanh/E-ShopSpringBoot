package ear.semestralni_projekt.ear_semestralka.service;

import ear.semestralni_projekt.ear_semestralka.dao.ProductDao;
import ear.semestralni_projekt.ear_semestralka.dao.RatingDao;
import ear.semestralni_projekt.ear_semestralka.dao.UserDao;
import ear.semestralni_projekt.ear_semestralka.exeption.ShopNotFoundException;
import ear.semestralni_projekt.ear_semestralka.exeption.ShopPersistenceException;
import ear.semestralni_projekt.ear_semestralka.exeption.ValidationException;
import ear.semestralni_projekt.ear_semestralka.model.Product;
import ear.semestralni_projekt.ear_semestralka.model.Rating;
import ear.semestralni_projekt.ear_semestralka.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class RatingService {
    private final ProductDao productDao;
    private final UserDao userDao;
    private final RatingDao ratingDao;


    public RatingService(ProductDao productDao, UserDao userDao, RatingDao ratingDao) {
        this.productDao = productDao;
        this.userDao = userDao;
        this.ratingDao = ratingDao;
    }

    /**
     * Adds a new rating or updates an existing one for a specific product by a user.
     * Validation checks the star range (1-5) and existence of both user and product.
     */
    @Transactional
    public Rating addOrUpdateRating(Integer userId, Integer productId, int stars) {
        if (userId == null) throw new ValidationException("userId must not be null");
        if (productId == null) throw new ValidationException("productId must not be null");

        if (stars < 1 || stars > 5) {
            throw new ValidationException("stars must be in range 1..5");
        }

        final User user = userDao.find(userId);
        if (user == null) {
            throw ShopNotFoundException.create("User ", userId);
        }
        final Product product = productDao.find(productId);
        if (product == null) {
            throw ShopNotFoundException.create("Product ", productId);
        }
        final Optional<Rating> existing = ratingDao.findByUserAndProduct(userId, productId);
        if (existing.isPresent()) {
            Rating r = existing.get();
            r.setStars(stars);
            ratingDao.update(r);
            return r;
        }

        // create new
        Rating r = new Rating();
        r.setUser(user);
        r.setProduct(product);
        r.setStars(stars);
        try {
            ratingDao.persist(r);
        } catch (ShopPersistenceException e) {
            throw new ValidationException("Duplicate rating for user " + userId + " and product " + productId);
        }
        return r;
    }

    /**
     * Removes a user's rating from a product.
     */
    @Transactional
    public void deleteRating(Integer userId, Integer productId) {
        if (userId == null) throw new ValidationException("userId must not be null");
        if (productId == null) throw new ValidationException("productId must not be null");

        Rating r = ratingDao.findByUserAndProduct(userId, productId)
                .orElseThrow(() -> new ShopNotFoundException("Rating not found for user " + userId + " and product " + productId));
        ratingDao.delete(r);
    }

    /**
     * Calculates the average star rating for a specific product.
     * Returns 0.0 if the product has no ratings yet.
     */
    @Transactional(readOnly = true)
    public double getAverageStars(Integer productId) {
        if (productId == null) throw new ValidationException("productId must not be null");

        Double avg = ratingDao.findAverageByProduct(productId);
        return avg == null ? 0.0 : avg.doubleValue();
    }
}