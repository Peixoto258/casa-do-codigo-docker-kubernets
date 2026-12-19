package org.alvesneto.productapi.controller;

import org.alvesneto.productapi.exception.ProductNotFoundException;
import org.alvesneto.productapi.exception.advice.ProductControllerAdvice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProductControllerAdviceTest {
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ExceptionThrowingController())
                .setControllerAdvice(new ProductControllerAdvice())
                .build();
    }

    @Test
    void mapsMissingProductsToNotFound() throws Exception {
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", is("Produto não encontrado.")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @RestController
    static class ExceptionThrowingController {
        @GetMapping("/test/not-found")
        void notFound() {
            throw new ProductNotFoundException();
        }
    }
}
