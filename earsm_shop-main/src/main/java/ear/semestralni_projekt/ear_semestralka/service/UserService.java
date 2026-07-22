package ear.semestralni_projekt.ear_semestralka.service;

import ear.semestralni_projekt.ear_semestralka.dao.OrderDao;
import ear.semestralni_projekt.ear_semestralka.dao.ProductDao;
import ear.semestralni_projekt.ear_semestralka.dao.UserDao;
import ear.semestralni_projekt.ear_semestralka.exeption.ShopNotFoundException;
import ear.semestralni_projekt.ear_semestralka.exeption.ValidationException;
import ear.semestralni_projekt.ear_semestralka.model.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserDao userDao;
    private final BagService bagService;
    private final ProductDao productDao;
    private final OrderDao orderDao;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserDao userDao,
                       BagService bagService,
                       ProductDao productDao,
                       OrderDao orderDao,
                       PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.bagService = bagService;
        this.productDao = productDao;
        this.orderDao = orderDao;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Persists a new user into the database.
     * Encodes the password and initializes a shopping bag for non-admin users.
     */
    @Transactional
    public void persist(User user) {
        Objects.requireNonNull(user);
        if (exists(user.getLogin())) {
            throw new ValidationException("User with login " + user.getLogin() + " already exists.");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null) {
            user.setRole(Role.CUSTOMER);
        }

        if (user.getRole() != Role.ADMIN) {
            Bag bag = new Bag();
            user.setBag(bag);
            bag.setOwner(user);
        }

        userDao.persist(user);
    }

    /**
     * Checks if a user with the given login exists in the system.
     */
    @Transactional(readOnly = true)
    public boolean exists(String login) {
        return userDao.findByLogin(login) != null;
    }

    /**
     * Updates the password for the given user with encryption.
     */
    @Transactional
    public void changePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userDao.update(user);
    }

    /**
     * Retrieves the complete order history for a specific user.
     */
    @Transactional(readOnly = true)
    public List<Order> getOrderHistory(User user) {
        if (user == null) throw new ValidationException("User must not be null");
        return orderDao.findOrdersByCustomer(user);
    }

    /**
     * Adds a product to the user's wishlist.
     */
    @Transactional
    public void addProductToWishlist(User user, Integer productId) {
        if (user == null) throw new ValidationException("User must not be null");
        if (productId == null) throw new ValidationException("Product ID must not be null");

        User attachedUser = userDao.find(user.getId());
        Product product = productDao.find(productId);
        if (product == null) {
            throw ShopNotFoundException.create("Product not found with id: ", productId);
        }

        boolean alreadyInWishlist = attachedUser.getWishlist().stream()
                .anyMatch(p -> p.getId().equals(productId));

        if (!alreadyInWishlist) {
            attachedUser.getWishlist().add(product);
            userDao.update(attachedUser);
        }
    }

    /**
     * Removes a product from the user's wishlist.
     */
    @Transactional
    public void removeProductFromWishlist(User user, Integer productId) {
        if (user == null) throw new ValidationException("User must not be null");
        if (productId == null) throw new ValidationException("Product ID must not be null");

        User attachedUser = userDao.find(user.getId());
        if (attachedUser == null) {
            throw ShopNotFoundException.create("User not found with id: ", user.getId());
        }

        boolean removed = attachedUser.getWishlist().removeIf(p -> p.getId().equals(productId));

        if (removed) {
            userDao.update(attachedUser);
        }
    }

    /**
     * Returns the list of products currently in the user's wishlist.
     */
    @Transactional(readOnly = true)
    public List<Product> getWishlistProducts(User user) {
        if (user == null) throw new ValidationException("User must not be null");

        User attachedUser = userDao.find(user.getId());

        return attachedUser.getWishlist().stream()
                .map(p -> p)
                .collect(Collectors.toList());
    }

    /**
     * Moves a product from the wishlist directly into the shopping bag.
     * Updates the bag quantity and removes the item from the wishlist.
     */
    @Transactional
    public void moveWishlistProductToBag(User user, Integer productId, int amount) {
        if (user == null) throw new ValidationException("User must not be null");
        if (productId == null) throw new ValidationException("Product ID must not be null");

        if (!isProductInWishlist(user, productId)) {
            throw new ValidationException("Product not in wishlist: " + productId);
        }

        bagService.addProductToBag(user, productId, amount);
        removeProductFromWishlist(user, productId);
    }

    /**
     * Checks if a specific product is present in the user's wishlist.
     */
    @Transactional(readOnly = true)
    public boolean isProductInWishlist(User user, Integer productId) {
        if (user == null) throw new ValidationException("User must not be null");
        if (productId == null) throw new ValidationException("Product ID must not be null");

        return user.getWishlist().stream()
                .anyMatch(p -> p.getId().equals(productId));
    }

    /**
     * Updates personal profile information for the specified user.
     */
    @Transactional
    public User updateUserProfile(Integer userId, String name, String surname,
                                  String phoneNumber, String email) {
        User user = userDao.find(userId);
        if (user == null) {
            throw ShopNotFoundException.create("User ", userId);
        }

        user.setName(name);
        user.setSurname(surname);
        user.setPhoneNumber(phoneNumber);
        user.setEmail(email);

        return userDao.update(user);
    }

    /**
     * Finds and returns a User entity by its ID.
     */
    @Transactional(readOnly = true)
    public User getUser(Integer userId) {
        User user = userDao.find(userId);
        if (user == null) {
            throw ShopNotFoundException.create("User ", userId);
        }
        return user;
    }

    /**
     * Retrieves only the IDs of the products in the user's wishlist.
     */
    @Transactional(readOnly = true)
    public List<Integer> getWishlistProductIds(User user) {
        if (user == null) throw new ValidationException("User must not be null");
        return user.getWishlist().stream()
                .map(Product::getId)
                .collect(Collectors.toList());
    }

    /**
     * Completely empties the user's wishlist.
     */
    @Transactional
    public void clearWishlist(User user) {
        if (user == null) throw new ValidationException("User must not be null");
        user.getWishlist().clear();
        userDao.update(user);
    }
}