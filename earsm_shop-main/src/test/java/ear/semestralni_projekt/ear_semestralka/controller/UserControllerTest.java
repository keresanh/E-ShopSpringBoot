package ear.semestralni_projekt.ear_semestralka.controller;

import ear.semestralni_projekt.ear_semestralka.dto.UserDto;
import ear.semestralni_projekt.ear_semestralka.dto.mapper.ProductDtoMapper;
import ear.semestralni_projekt.ear_semestralka.dto.mapper.UserDtoMapper;
import ear.semestralni_projekt.ear_semestralka.exeption.RestExceptionHandler;
import ear.semestralni_projekt.ear_semestralka.model.Product;
import ear.semestralni_projekt.ear_semestralka.model.Role;
import ear.semestralni_projekt.ear_semestralka.model.User;
import ear.semestralni_projekt.ear_semestralka.security.UserDetailsImpl;
import ear.semestralni_projekt.ear_semestralka.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @Mock
    private UserDtoMapper dtoMapper;

    @Mock
    private ProductDtoMapper productDtoMapper;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private UserController userController;

    private User testUser;
    private UserDetailsImpl userDetails;
    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setControllerAdvice(new RestExceptionHandler())
                .build();

        testUser = new User();
        testUser.setId(1);
        testUser.setLogin("testUser");
        testUser.setRole(Role.CUSTOMER);

        userDetails = new UserDetailsImpl(testUser);
    }

    @Test
    void registerReturnsCreatedAndLocationHeader() throws Exception {
        User newUser = new User();
        newUser.setLogin("newbie");
        newUser.setPassword("password");

        mockMvc.perform(post("/rest/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(newUser)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));

        verify(userService).persist(any(User.class));
    }

    @Test
    void getCurrentReturnsUserDto() throws Exception {
        UserDto userDto = new UserDto(1, "testUser", "Ivan", "Ivanov", "ivan@mail.com", "123", Role.CUSTOMER);

        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(dtoMapper.toDto(testUser)).thenReturn(userDto);

        mockMvc.perform(get("/rest/users/current")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("testUser"))
                .andExpect(jsonPath("$.name").value("Ivan"));
    }

    @Test
    void updateProfileCallsServiceWithCorrectData() throws Exception {
        UserDto updateDto = new UserDto(null, null, "NewName", "NewSurname", "new@mail.com", "999", null);

        when(authentication.getPrincipal()).thenReturn(userDetails);

        mockMvc.perform(patch("/rest/users/current")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(updateDto)))
                .andExpect(status().isNoContent());

        verify(userService).updateUserProfile(eq(1), eq("NewName"), eq("NewSurname"), eq("999"), eq("new@mail.com"));
    }

    @Test
    void getWishlistReturnsMappedProducts() throws Exception {
        Product product = new Product();
        product.setId(55);
        product.setName("Magic Cream");

        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userService.getWishlistProducts(testUser)).thenReturn(List.of(product));

        mockMvc.perform(get("/rest/users/current/wishlist")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void addToWishlistCallsService() throws Exception {
        when(authentication.getPrincipal()).thenReturn(userDetails);

        mockMvc.perform(post("/rest/users/current/wishlist/55")
                        .principal(authentication))
                .andExpect(status().isNoContent());

        verify(userService).addProductToWishlist(testUser, 55);
    }

    @Test
    void removeFromWishlistCallsService() throws Exception {
        when(authentication.getPrincipal()).thenReturn(userDetails);

        mockMvc.perform(delete("/rest/users/current/wishlist/55")
                        .principal(authentication))
                .andExpect(status().isNoContent());

        verify(userService).removeProductFromWishlist(testUser, 55);
    }

    @Test
    void getCurrentThrowsAccessDeniedWhenNotAuthenticated() throws Exception {
        when(authentication.getPrincipal()).thenReturn("anonymousUser");

        mockMvc.perform(get("/rest/users/current")
                        .principal(authentication))
                .andExpect(status().isForbidden());
    }
}