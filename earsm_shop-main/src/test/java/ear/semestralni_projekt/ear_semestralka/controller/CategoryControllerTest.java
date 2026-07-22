package ear.semestralni_projekt.ear_semestralka.controller;

import ear.semestralni_projekt.ear_semestralka.dto.CategoryDto;
import ear.semestralni_projekt.ear_semestralka.dto.mapper.CategoryDtoMapper;
import ear.semestralni_projekt.ear_semestralka.model.Category;
import ear.semestralni_projekt.ear_semestralka.service.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CategoryService categoryService;

    @Mock
    private CategoryDtoMapper categoryDtoMapper;

    @InjectMocks
    private CategoryController controller;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(controller).build();
    }

    @Test
    void getAll_and_getById() throws Exception {
        Category c1 = new Category(); c1.setId(1); c1.setName("Cosmetics");
        Category c2 = new Category(); c2.setId(2); c2.setName("Soaps");

        when(categoryService.findAllCategories()).thenReturn(List.of(c1, c2));
        when(categoryDtoMapper.toDto(c1)).thenReturn(new CategoryDto(1,"Cosmetics",null));
        when(categoryDtoMapper.toDto(c2)).thenReturn(new CategoryDto(2,"Soaps",1));

        String json = mockMvc.perform(get("/rest/categories"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(json.contains("Cosmetics"));
        assertTrue(json.contains("Soaps"));

        when(categoryService.findCategoryById(1)).thenReturn(c1);

        String byId = mockMvc.perform(get("/rest/categories/1"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(byId.contains("Cosmetics"));
    }

    @Test
    void create_update_delete_call_service() throws Exception {
        Category entity = new Category();
        when(categoryDtoMapper.toEntity(any())).thenReturn(entity);

        mockMvc.perform(post("/rest/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"New\"}"))
                .andExpect(status().isCreated());

        verify(categoryService).createCategory(entity);

        mockMvc.perform(put("/rest/categories/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Updated\"}"))
                .andExpect(status().isNoContent());

        verify(categoryService).editCategory(any(Category.class));

        mockMvc.perform(delete("/rest/categories/3"))
                .andExpect(status().isNoContent());

        verify(categoryService).removeCategory(3);
    }
}
