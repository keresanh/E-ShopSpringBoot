package ear.semestralni_projekt.ear_semestralka.controller;

import ear.semestralni_projekt.ear_semestralka.controller.util.RestUtils;
import ear.semestralni_projekt.ear_semestralka.dto.ProductDto;
import ear.semestralni_projekt.ear_semestralka.dto.UserDto;
import ear.semestralni_projekt.ear_semestralka.dto.mapper.ProductDtoMapper;
import ear.semestralni_projekt.ear_semestralka.dto.mapper.UserDtoMapper;
import ear.semestralni_projekt.ear_semestralka.model.Role;
import ear.semestralni_projekt.ear_semestralka.model.User;
import ear.semestralni_projekt.ear_semestralka.security.UserDetailsImpl;
import ear.semestralni_projekt.ear_semestralka.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rest/users")
public class UserController {

    private static final Logger LOG = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;
    private final UserDtoMapper dtoMapper;
    private final ProductDtoMapper productDtoMapper;

    @Autowired
    public UserController(UserService userService, UserDtoMapper dtoMapper, ProductDtoMapper productDtoMapper) {
        this.userService = userService;
        this.dtoMapper = dtoMapper;
        this.productDtoMapper = productDtoMapper;
    }

    /**
     * New user registration
     * An anonymous user can only register as CUSTOMER
     * ADMIN can register anyone
     * POST /rest/users/register
     */
    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> register(@RequestBody User user) {
        user.setRole(Role.CUSTOMER);
        userService.persist(user);

        HttpHeaders headers = RestUtils.createLocationHeaderFromCurrentUri("/current");
        return new ResponseEntity<>(headers, HttpStatus.CREATED);
    }

    /**
     * Get data of the currently logged-in user
     * GET /rest/users/current
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @GetMapping(value = "/current", produces = MediaType.APPLICATION_JSON_VALUE)
    public UserDto getCurrent(Authentication auth) {
        return dtoMapper.toDto(getUserFromAuth(auth));
    }

    /**
     * Update profile of the currently logged-in user
     * PATCH /rest/users/current
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @PatchMapping(value = "/current", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateProfile(@RequestBody UserDto userDto, Authentication auth) {
        User currentUser = getUserFromAuth(auth);
        userService.updateUserProfile(currentUser.getId(),
                userDto.name(),
                userDto.surname(),
                userDto.phoneNumber(),
                userDto.email());
        LOG.debug("User {} updated profile.", currentUser.getLogin());
    }

    /**
     * Get wishlist of the current user
     * GET /rest/users/current/wishlist
     */
    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping(value = "/current/wishlist", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ProductDto> getWishlist(Authentication auth) {
        User currentUser = getUserFromAuth(auth);
        return userService.getWishlistProducts(currentUser).stream()
                .map(productDtoMapper::toDto)
                .toList();
    }

    /**
     * Add product to the current user's wishlist
     * POST /rest/users/current/wishlist/{productId}
     */
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping(value = "/current/wishlist/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addToWishlist(@PathVariable Integer productId, Authentication auth) {
        userService.addProductToWishlist(getUserFromAuth(auth), productId);
    }

    /**
     * Remove product from the current user's wishlist
     * DELETE /rest/users/current/wishlist/{productId}
     */
    @PreAuthorize("hasRole('CUSTOMER')")
    @DeleteMapping(value = "/current/wishlist/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFromWishlist(@PathVariable Integer productId, Authentication auth) {
        userService.removeProductFromWishlist(getUserFromAuth(auth), productId);
    }

    private User getUserFromAuth(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof UserDetailsImpl) {
            return ((UserDetailsImpl) auth.getPrincipal()).getUser();
        }
        throw new AccessDeniedException("User is not authenticated or invalid details");
    }
}
