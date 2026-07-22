package ear.semestralni_projekt.ear_semestralka.controller;

import ear.semestralni_projekt.ear_semestralka.dto.BagDto;
import ear.semestralni_projekt.ear_semestralka.dto.mapper.BagDtoMapper;
import ear.semestralni_projekt.ear_semestralka.model.Bag;
import ear.semestralni_projekt.ear_semestralka.model.User;
import ear.semestralni_projekt.ear_semestralka.security.SecurityUtils;
import ear.semestralni_projekt.ear_semestralka.service.BagService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.ArrayList;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class BagControllerTest {

    private MockMvc mockMvc;

    @Mock
    private BagService bagService;

    @Mock
    private BagDtoMapper bagDtoMapper;

    @InjectMocks
    private BagController bagController;

    private User testUser;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(bagController).build();

        testUser = new User();
        testUser.setId(1);
        testUser.setLogin("testUser");
    }

    @Test
    void getMyBagReturnsMappedDto() throws Exception {
        Bag bag = new Bag();
        BagDto bagDto = new BagDto(1, 1, new ArrayList<>(), BigDecimal.ZERO, 0, false);

        try (MockedStatic<SecurityUtils> mockedSecurity = mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUser).thenReturn(testUser);

            when(bagService.getUserBag(testUser)).thenReturn(bag);
            when(bagDtoMapper.toDto(bag)).thenReturn(bagDto);

            mockMvc.perform(get("/rest/bag"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                    .andExpect(jsonPath("$.userId").value(1))
                    .andExpect(jsonPath("$.totalPrice").value(0));

            verify(bagService).getUserBag(testUser);
        }
    }

    @Test
    void addProductToBagCallsService() throws Exception {
        try (MockedStatic<SecurityUtils> mockedSecurity = mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUser).thenReturn(testUser);

            mockMvc.perform(post("/rest/bag/items")
                            .param("productId", "10")
                            .param("amount", "2"))
                    .andExpect(status().isNoContent());

            verify(bagService).addProductToBag(testUser, 10, 2);
        }
    }

    @Test
    void updateProductQuantityCallsService() throws Exception {
        try (MockedStatic<SecurityUtils> mockedSecurity = mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUser).thenReturn(testUser);

            mockMvc.perform(put("/rest/bag/items/10")
                            .param("amount", "5"))
                    .andExpect(status().isNoContent());

            verify(bagService).updateProductQuantityInBag(testUser, 10, 5);
        }
    }

    @Test
    void removeProductFromBagCallsService() throws Exception {
        try (MockedStatic<SecurityUtils> mockedSecurity = mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUser).thenReturn(testUser);

            mockMvc.perform(delete("/rest/bag/items/10"))
                    .andExpect(status().isNoContent());

            verify(bagService).deleteProductFromBag(testUser, 10);
        }
    }

    @Test
    void clearBagCallsService() throws Exception {
        try (MockedStatic<SecurityUtils> mockedSecurity = mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUser).thenReturn(testUser);

            mockMvc.perform(delete("/rest/bag"))
                    .andExpect(status().isNoContent());

            verify(bagService).clearBag(testUser);
        }
    }
}