package ear.semestralni_projekt.ear_semestralka.service;

import ear.semestralni_projekt.ear_semestralka.dao.BagDao;
import ear.semestralni_projekt.ear_semestralka.dao.ProductDao;
import ear.semestralni_projekt.ear_semestralka.exeption.ValidationException;
import ear.semestralni_projekt.ear_semestralka.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BagServiceTest {

    @Mock
    private BagDao bagDao;

    @Mock
    private ProductDao productDao;

    @InjectMocks
    private BagService bagService;
    private User user;
    private Product product;

    @BeforeEach
    public void setUp() {
        user = new User();
        user.setId(1);
        user.setLogin("testUser");

        product = new Product();
        product.setId(100);
        product.setName("Lipstick");
        product.setPrice(BigDecimal.valueOf(250));
        product.setStock(10);
    }

    @Test
    public void addProductToBagCreatesNewBagIfNoneExists() {
        when(bagDao.findByOwner(user)).thenReturn(Optional.empty());
        when(productDao.find(product.getId())).thenReturn(product);

        Bag result = bagService.addProductToBag(user, product.getId(), 2);

        assertNotNull(result);
        assertEquals(1, result.getBagItems().size());
        assertEquals(2, result.getBagItems().get(0).getAmount());
        verify(bagDao).persist(any(Bag.class));
    }

    @Test
    public void addProductToBagIncreasesQuantityIfProductAlreadyInBag() {
        Bag existingBag = new Bag();
        existingBag.setOwner(user);
        BagItem existingItem = new BagItem();
        existingItem.setProduct(product);
        existingItem.setAmount(2);
        existingItem.setBag(existingBag);
        existingBag.getBagItems().add(existingItem);

        when(bagDao.findByOwner(user)).thenReturn(Optional.of(existingBag));
        when(productDao.find(product.getId())).thenReturn(product);

        Bag result = bagService.addProductToBag(user, product.getId(), 3);

        assertEquals(1, result.getBagItems().size());
        assertEquals(5, result.getBagItems().get(0).getAmount());
        verify(bagDao).update(existingBag);
    }

    @Test
    public void updateProductQuantityInBagChangesAmount() {
        Bag existingBag = new Bag();
        BagItem item = new BagItem();
        item.setProduct(product);
        item.setAmount(5);
        item.setBag(existingBag);
        existingBag.getBagItems().add(item);

        when(bagDao.findByOwner(user)).thenReturn(Optional.of(existingBag));
        when(productDao.find(product.getId())).thenReturn(product);
        bagService.updateProductQuantityInBag(user, product.getId(), 2);

        assertEquals(1, existingBag.getBagItems().size(), "Should still be only 1 item type in bag");
        assertEquals(2, existingBag.getBagItems().get(0).getAmount(), "Amount should be updated to 2");
        verify(bagDao).update(existingBag);
    }

    @Test
    public void deleteProductFromBagRemovesItemCompletely() {
        Bag existingBag = new Bag();
        BagItem item = new BagItem();
        item.setProduct(product);
        existingBag.getBagItems().add(item);

        when(bagDao.findByOwner(user)).thenReturn(Optional.of(existingBag));
        when(productDao.find(product.getId())).thenReturn(product);
        bagService.deleteProductFromBag(user, product.getId());

        assertTrue(existingBag.getBagItems().isEmpty());
        verify(bagDao).update(existingBag);
    }

    @Test
    public void clearBagRemovesAllItems() {
        Bag existingBag = new Bag();
        existingBag.getBagItems().add(new BagItem());
        existingBag.getBagItems().add(new BagItem());

        when(bagDao.findByOwner(user)).thenReturn(Optional.of(existingBag));

        bagService.clearBag(user);

        assertTrue(existingBag.getBagItems().isEmpty());
        verify(bagDao).update(existingBag);
    }

    @Test
    public void addProductToBagWithNegativeAmountThrowsException() {
        assertThrows(ValidationException.class, () -> {
            bagService.addProductToBag(user, product.getId(), -1);
        });

        verifyNoInteractions(bagDao);
    }
}