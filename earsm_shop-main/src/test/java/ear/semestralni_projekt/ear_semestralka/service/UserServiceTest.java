package ear.semestralni_projekt.ear_semestralka.service;

import ear.semestralni_projekt.ear_semestralka.dao.OrderDao;
import ear.semestralni_projekt.ear_semestralka.dao.ProductDao;
import ear.semestralni_projekt.ear_semestralka.dao.UserDao;
import ear.semestralni_projekt.ear_semestralka.exeption.ValidationException;
import ear.semestralni_projekt.ear_semestralka.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserDao userDao;

    @Mock
    private ProductDao productDao;

    @Mock
    private BagService bagService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;
    private Product product;

    @BeforeEach
    public void setUp() {
        user = new User();
        user.setId(1);
        user.setLogin("testUser");
        user.setPassword("rawPassword");
        user.setWishlist(new ArrayList<>());

        product = new Product();
        product.setId(100);
        product.setName("Serum");
    }

    @Test
    public void persistEncodesPasswordAndSavesUser() {
        when(userDao.findByLogin(user.getLogin())).thenReturn(null);
        when(passwordEncoder.encode("rawPassword")).thenReturn("encodedHash");
        userService.persist(user);

        assertEquals("encodedHash", user.getPassword());
        assertNotNull(user.getBag());
        verify(userDao).persist(user);
    }

    @Test
    public void persistThrowsExceptionIfUserExists() {
        when(userDao.findByLogin(user.getLogin())).thenReturn(user);

        assertThrows(ValidationException.class, () -> userService.persist(user));
        verify(userDao, never()).persist(any());
    }

    @Test
    public void addProductToWishlistSuccessfully() {
        when(userDao.find(user.getId())).thenReturn(user);
        when(productDao.find(product.getId())).thenReturn(product);
        userService.addProductToWishlist(user, product.getId());

        assertTrue(user.getWishlist().contains(product));
        verify(userDao).update(user);
    }

    @Test
    public void moveWishlistProductToBagCallsBagServiceAndRemovesFromWishlist() {
        when(userDao.find(user.getId())).thenReturn(user);
        user.getWishlist().add(product);
        userService.moveWishlistProductToBag(user, product.getId(), 1);

        verify(bagService).addProductToBag(user, product.getId(), 1);
        assertFalse(user.getWishlist().contains(product));
        verify(userDao).update(user);
    }

    @Test
    public void updateUserProfileUpdatesOnlyFields() {
        when(userDao.find(1)).thenReturn(user);
        userService.updateUserProfile(1, "NewName", "NewSurname", "999", "email@test.com");

        assertEquals("NewName", user.getName());
        assertEquals("NewSurname", user.getSurname());
        verify(userDao).update(user);
    }

    @Test
    public void changePasswordEncodesAndUpdates() {
        when(passwordEncoder.encode("newPass")).thenReturn("newHash");
        userService.changePassword(user, "newPass");

        assertEquals("newHash", user.getPassword());
        verify(userDao).update(user);
    }
}