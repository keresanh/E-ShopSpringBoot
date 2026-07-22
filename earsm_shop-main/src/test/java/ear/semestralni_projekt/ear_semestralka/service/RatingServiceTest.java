package ear.semestralni_projekt.ear_semestralka.service;

import ear.semestralni_projekt.ear_semestralka.dao.ProductDao;
import ear.semestralni_projekt.ear_semestralka.dao.RatingDao;
import ear.semestralni_projekt.ear_semestralka.dao.UserDao;
import ear.semestralni_projekt.ear_semestralka.exeption.ValidationException;
import ear.semestralni_projekt.ear_semestralka.model.Product;
import ear.semestralni_projekt.ear_semestralka.model.Rating;
import ear.semestralni_projekt.ear_semestralka.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class RatingServiceTest {

    private RatingDao ratingDao;
    private ProductDao productDao;
    private UserDao userDao;
    private RatingService sut;

    @BeforeEach
    void setUp() {
        ratingDao = mock(RatingDao.class);
        productDao = mock(ProductDao.class);
        userDao = mock(UserDao.class);
        sut = new RatingService(productDao, userDao, ratingDao);
    }

    @Test
    void addOrUpdateRating_updatesExistingRatingInsteadOfCreatingNew() {
        User user = new User();
        user.setId(1);

        Product product = new Product();
        product.setId(2);

        Rating existing = new Rating();
        existing.setUser(user);
        existing.setProduct(product);
        existing.setStars(2);

        when(userDao.find(1)).thenReturn(user);
        when(productDao.find(2)).thenReturn(product);
        when(ratingDao.findByUserAndProduct(1, 2)).thenReturn(Optional.of(existing));

        Rating result = sut.addOrUpdateRating(1, 2, 5);

        assertEquals(5, existing.getStars());
        assertEquals(existing, result);

        verify(ratingDao).update(existing);
        verify(ratingDao, never()).persist(any(Rating.class));
    }

    @Test
    void getAverageStars_returnsZeroWhenNoRatingsExist() {
        when(ratingDao.findAverageByProduct(10)).thenReturn(null);

        double avg = sut.getAverageStars(10);

        assertEquals(0.0, avg);
    }

    @Test
    void addOrUpdateRating_throwsExceptionWhenStarsOutOfRange() {
        assertThrows(ValidationException.class,
                () -> sut.addOrUpdateRating(1, 2, 0));

        assertThrows(ValidationException.class,
                () -> sut.addOrUpdateRating(1, 2, 6));
    }
}
