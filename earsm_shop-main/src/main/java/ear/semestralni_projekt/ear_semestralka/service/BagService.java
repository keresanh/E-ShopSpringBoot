package ear.semestralni_projekt.ear_semestralka.service;

import ear.semestralni_projekt.ear_semestralka.dao.BagDao;
import ear.semestralni_projekt.ear_semestralka.dao.ProductDao;
import ear.semestralni_projekt.ear_semestralka.exeption.ShopNotFoundException;
import ear.semestralni_projekt.ear_semestralka.exeption.ValidationException;
import ear.semestralni_projekt.ear_semestralka.model.Bag;
import ear.semestralni_projekt.ear_semestralka.model.Product;
import ear.semestralni_projekt.ear_semestralka.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BagService {
    private final BagDao bagDao;
    private final ProductDao productDao;

    public BagService(BagDao bagDao, ProductDao productDao) {
        this.bagDao = bagDao;
        this.productDao = productDao;
    }

    /**
     * Get the shopping bag belonging to the specified user.
     * If the user doesn't have a bag yet, a new one is created.
     */
    @Transactional
    public Bag getUserBag(User user) {
        if (user == null) throw new ValidationException("User must not be null to retrieve a bag");

        return bagDao.findByOwner(user).orElseGet(() -> createUserBag(user));
    }

    /**
     * Add a product to the bag or increase its quantity if already present.
     * Supports both registered users and temporary (anonymous) bags.
     */
    @Transactional
    public Bag addProductToBag(User user, Integer productId, int amount) {
        if (amount <= 0) {
            throw new ValidationException("amount must be > 0");
        }

        Product product = productDao.find(productId);
        if (product == null) {
            throw ShopNotFoundException.create("Product ", productId);
        }

        if (user == null) {
            throw new ValidationException("User must be authenticated");
        }

        Bag bag = bagDao.findByOwner(user).orElseGet(() -> createUserBag(user));

        bag.addOrIncrease(product, amount);

        bagDao.update(bag);
        return bag;
    }

    /**
     * Update the quantity of goods in the cart
     * If the new amount is 0, the product is removed from the bag.
     */
    @Transactional
    public void updateProductQuantityInBag(User user, Integer productId, int newAmount) {
        if (newAmount < 0) throw new ValidationException("Amount cannot be negative");

        Bag bag = getUserBag(user);
        Product product = productDao.find(productId);
        if (product == null) throw ShopNotFoundException.create("Product", productId);

        if (newAmount == 0) {
            bag.removeProduct(product);
        } else {
            bag.removeProduct(product);
            bag.addOrIncrease(product, newAmount);
        }

        bagDao.update(bag);
    }

    /**
     * Completely remove a product from the user's shopping bag.
     */
    @Transactional
    public void deleteProductFromBag(User user, Integer productId) {
        Bag bag = getUserBag(user);
        Product product = productDao.find(productId);
        if (product == null) throw ShopNotFoundException.create("Product", productId);

        bag.removeProduct(product);
        bagDao.update(bag);
    }

    /**
     * Remove all items from the user's shopping bag.
     */
    @Transactional
    public void clearBag(User user) {
        Bag bag = getUserBag(user);
        bag.clear();
        bagDao.update(bag);
    }

    /**
     * Helper method to create and link a new permanent bag to a user.
     */
    private Bag createUserBag(User user) {
        Bag newBag = new Bag();
        newBag.setOwner(user);
        user.setBag(newBag);
        bagDao.persist(newBag);
        return newBag;
    }
}
