package ear.semestralni_projekt.ear_semestralka.controller;

import ear.semestralni_projekt.ear_semestralka.dto.BagDto;
import ear.semestralni_projekt.ear_semestralka.dto.mapper.BagDtoMapper;
import ear.semestralni_projekt.ear_semestralka.model.Bag;
import ear.semestralni_projekt.ear_semestralka.model.User;
import ear.semestralni_projekt.ear_semestralka.security.SecurityUtils;
import ear.semestralni_projekt.ear_semestralka.service.BagService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rest/bag")
@PreAuthorize("hasAnyRole('CUSTOMER')")
public class BagController {
    private final BagService bagService;
    private final BagDtoMapper bagDtoMapper;

    public BagController(BagService bagService, BagDtoMapper bagDtoMapper) {
        this.bagService = bagService;
        this.bagDtoMapper = bagDtoMapper;
    }

    /**
     * Get the current user's cart
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public BagDto getMyBag() {
        User currentUser = SecurityUtils.getCurrentUser();
        Bag bag = bagService.getUserBag(currentUser);
        return bagDtoMapper.toDto(bag);
    }

    /**
     * Add product to cart
     * POST /rest/bag/items?productId=1&amount=2
     */
    @PostMapping(value = "/items")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void  addProductToBag(@RequestParam Integer productId, @RequestParam int amount) {
        User currentUser = SecurityUtils.getCurrentUser();
        bagService.addProductToBag(currentUser, productId, amount);
    }

    /**
     * Update the quantity of goods in the cart (set a specific value)
     * PUT /rest/bag/items/1?amount=5
     */
    @PutMapping(value = "/items/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateProductQuantity(@PathVariable Integer productId,
                                      @RequestParam int amount) {
        User currentUser = SecurityUtils.getCurrentUser();
        bagService.updateProductQuantityInBag(currentUser, productId, amount);
    }

    /**
     * Remove the product from the cart completely
     * DELETE /rest/bag/items/1
     */
    @DeleteMapping(value = "/items/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeProductFromBag(@PathVariable Integer productId) {
        User currentUser = SecurityUtils.getCurrentUser();
        bagService.deleteProductFromBag(currentUser, productId);
    }

    /**
     * Empty your cart completely
     */
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearBag() {
        User currentUser = SecurityUtils.getCurrentUser();
        bagService.clearBag(currentUser);
    }
}
