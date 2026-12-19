package org.alvesneto.shoppingapi;

import org.alvesneto.shoppingapi.exception.ApiExceptionHandler;
import org.alvesneto.shoppingapi.exception.DependencyServiceException;
import org.alvesneto.shoppingapi.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import dto.ShopDTO;
import jakarta.validation.Valid;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ApiExceptionHandlerTest {
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ExceptionThrowingController())
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void mapsMissingResourcesToNotFound() throws Exception {
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", is("Product not found.")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void mapsUnavailableDependenciesToBadGateway() throws Exception {
        mockMvc.perform(get("/test/dependency-error"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status", is(502)))
                .andExpect(jsonPath("$.message", is("Product service is unavailable.")));
    }

    @Test
    void mapsInvalidRequestsToBadRequest() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", is("Invalid request.")));
    }

    @Test
    void preservesFrameworkClientErrorStatuses() throws Exception {
        mockMvc.perform(get("/test/parameter").param("value", "not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", is("Invalid request.")));
    }

    @RestController
    static class ExceptionThrowingController {
        @GetMapping("/test/not-found")
        void notFound() {
            throw new ResourceNotFoundException("Product not found.");
        }

        @GetMapping("/test/dependency-error")
        void dependencyError() {
            throw new DependencyServiceException("Product service is unavailable.", new RuntimeException());
        }

        @PostMapping("/test/validation")
        void validation(@Valid @RequestBody ShopDTO request) {
        }

        @GetMapping("/test/parameter")
        void parameter(@RequestParam Integer value) {
        }
    }
}
