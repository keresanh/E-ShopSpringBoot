package ear.semestralni_projekt.ear_semestralka.controller;

import ear.semestralni_projekt.ear_semestralka.dto.ProductDto;
import ear.semestralni_projekt.ear_semestralka.dto.mapper.ProductDtoMapper;
import ear.semestralni_projekt.ear_semestralka.model.Product;
import ear.semestralni_projekt.ear_semestralka.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ProductService productService;

    @Mock
    private ProductDtoMapper productDtoMapper;

    @InjectMocks
    private ProductController controller;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(controller).build();
    }

    @Test
    void getAll_and_getById_and_search_flow() throws Exception {
        Product p1 = new Product(); p1.setId(1); p1.setName("Soap A");
        Product p2 = new Product(); p2.setId(2); p2.setName("Cream B");

        when(productService.findAllProducts()).thenReturn(List.of(p1, p2));

        when(productDtoMapper.toDto(p1)).thenReturn(
                new ProductDto(1,"Soap A",BigDecimal.TEN,10,null,null,0,"SOAP"));
        when(productDtoMapper.toDto(p2)).thenReturn(
                new ProductDto(2,"Cream B",BigDecimal.valueOf(25),5,null,null,0,"CREAM"));

        String all = mockMvc.perform(get("/rest/products"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(all.contains("Soap A"));
        assertTrue(all.contains("Cream B"));

        when(productService.findProductById(1)).thenReturn(p1);

        String byId = mockMvc.perform(get("/rest/products/1"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(byId.contains("Soap A"));

        when(productService.searchProductsByName("Cream")).thenReturn(List.of(p2));

        String search = mockMvc.perform(get("/rest/products/search").param("name","Cream"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(search.contains("Cream B"));
    }

    @Test
    void create_and_delete_calls_service() throws Exception {
        Product product = new Product();
        when(productDtoMapper.toEntity(any())).thenReturn(product);

        mockMvc.perform(post("/rest/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Soap A\"}"))
                .andExpect(status().isCreated());

        verify(productService).createProduct(product);

        when(productService.findProductById(5)).thenReturn(product);

        mockMvc.perform(delete("/rest/products/5"))
                .andExpect(status().isNoContent());

        verify(productService).removeProduct(5);
    }
}
