package za.ac.university.registration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import za.ac.university.registration.model.enums.ModuleLevel;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.repository.ModuleRepository;

import java.util.*;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests for ModuleController using MockMvc
 * Tests module listing, search, and filtering endpoints
 */
@WebMvcTest(ModuleController.class)
@DisplayName("Module Controller Tests")
class ModuleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ModuleRepository moduleRepository;

    @Nested
    @DisplayName("GET /api/v1/modules")
    @WithMockUser
    class GetAllModules {

        @Test
        @DisplayName("Should return all modules")
        void shouldReturnAllModules() throws Exception {
            // Given
            Module module = Module.builder()
                    .id(1L)
                    .moduleCode("COS212")
                    .moduleName("Data Structures and Algorithms")
                    .credits(16)
                    .level(ModuleLevel.SECOND_YEAR)
                    .maxCapacity(150)
                    .currentEnrolment(50)
                    .semester(1)
                    .year(2026)
                    .build();

            when(moduleRepository.findAll()).thenReturn(List.of(module));

            // When/Then
            mockMvc.perform(get("/api/v1/modules"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$[0].moduleCode").value("COS212"));
        }

        @Test
        @DisplayName("Should return empty list when no modules exist")
        void shouldReturnEmptyList() throws Exception {
            // Given
            when(moduleRepository.findAll()).thenReturn(Collections.emptyList());

            // When/Then
            mockMvc.perform(get("/api/v1/modules"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$").isEmpty());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/modules/{id}")
    @WithMockUser
    class GetModuleById {

        @Test
        @DisplayName("Should return module by ID")
        void shouldReturnModuleById() throws Exception {
            // Given
            Module module = Module.builder()
                    .id(1L)
                    .moduleCode("COS212")
                    .moduleName("Data Structures and Algorithms")
                    .credits(16)
                    .level(ModuleLevel.SECOND_YEAR)
                    .build();

            when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));

            // When/Then
            mockMvc.perform(get("/api/v1/modules/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.moduleCode").value("COS212"));
        }

        @Test
        @DisplayName("Should return 404 when module not found")
        void shouldReturn404WhenModuleNotFound() throws Exception {
            // Given
            when(moduleRepository.findById(99L)).thenReturn(Optional.empty());

            // When/Then
            mockMvc.perform(get("/api/v1/modules/99"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/modules/code/{moduleCode}")
    @WithMockUser
    class GetModuleByCode {

        @Test
        @DisplayName("Should return module by code")
        void shouldReturnModuleByCode() throws Exception {
            // Given
            Module module = Module.builder()
                    .id(1L)
                    .moduleCode("COS212")
                    .moduleName("Data Structures and Algorithms")
                    .credits(16)
                    .level(ModuleLevel.SECOND_YEAR)
                    .build();

            when(moduleRepository.findByModuleCode("COS212")).thenReturn(Optional.of(module));

            // When/Then
            mockMvc.perform(get("/api/v1/modules/code/COS212"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.moduleName").value("Data Structures and Algorithms"));
        }
    }

    @Nested
    @DisplayName("GET /api/v1/modules/level/{level}")
    @WithMockUser
    class GetModulesByLevel {

        @Test
        @DisplayName("Should return modules filtered by level")
        void shouldReturnModulesByLevel() throws Exception {
            // Given
            Module module1 = Module.builder()
                    .id(1L)
                    .moduleCode("COS212")
                    .moduleName("Data Structures")
                    .level(ModuleLevel.SECOND_YEAR)
                    .build();

            Module module2 = Module.builder()
                    .id(2L)
                    .moduleCode("COS226")
                    .moduleName("Concurrent Systems")
                    .level(ModuleLevel.SECOND_YEAR)
                    .build();

            when(moduleRepository.findByLevel(ModuleLevel.SECOND_YEAR))
                    .thenReturn(List.of(module1, module2));

            // When/Then
            mockMvc.perform(get("/api/v1/modules/level/SECOND_YEAR"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(2));
        }
    }

    @Nested
    @DisplayName("GET /api/v1/modules/search")
    @WithMockUser
    class SearchModules {

        @Test
        @DisplayName("Should search modules by keyword")
        void shouldSearchModules() throws Exception {
            // Given
            Module module = Module.builder()
                    .id(1L)
                    .moduleCode("COS212")
                    .moduleName("Data Structures and Algorithms")
                    .level(ModuleLevel.SECOND_YEAR)
                    .build();

            when(moduleRepository.searchModules("Data")).thenReturn(List.of(module));

            // When/Then
            mockMvc.perform(get("/api/v1/modules/search")
                            .param("keyword", "Data"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$[0].moduleCode").value("COS212"));
        }
    }
}
