package com.example.product_api;

import com.example.product_api.controller.ProductController;
import com.example.product_api.entity.Produc;
import com.example.product_api.exception.GlobalExceptionHandler;
import com.example.product_api.exception.ProductNotFoundException;
import com.example.product_api.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductControllerTest {
    @Test
    void deletesByExplicitId() throws Exception {
        for (String path : new String[]{"/api/products/7", "/api/products/7/",
                "/api/product/7", "/api/product?id=7"}) {
            mvc.perform(delete(path)).andExpect(status().isNoContent());
        }
        verify(service, times(4)).delete(7L);
    }

    @Test
    void rejectsDeleteWithoutId() throws Exception {
        mvc.perform(delete("/api/product")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isNotEmpty());
        verifyNoInteractions(service);
    }

    @Test
    void reportsMissingProductOnDelete() throws Exception {
        doThrow(new ProductNotFoundException(7L)).when(service).delete(7L);
        mvc.perform(delete("/api/products/7")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No existe el producto con ID 7"));
    }

    private static final String PRODUCT = """
            {"name":"Teclado","precio":350.00,"stock":10}
            """;

    @Test
    void createsWithTrailingSlash() throws Exception {
        mvc.perform(post("/api/products/").contentType(MediaType.APPLICATION_JSON).content(PRODUCT))
                .andExpect(status().isCreated());
        verify(service).save(any(Produc.class));
    }

    @Test
    void updatesWithBodyId() throws Exception {
        mvc.perform(put("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":7,"name":"Teclado","precio":350.00,"stock":10}
                                """))
                .andExpect(status().isOk());
        verify(service).update(eq(7L), any(Produc.class));
    }

    @Test
    void updatesWithPathId() throws Exception {
        for (String path : new String[]{"/api/products/7", "/api/products/7/"}) {
            mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content(PRODUCT))
                    .andExpect(status().isOk());
        }
        verify(service, times(2)).update(eq(7L), any(Produc.class));
    }

    @Test
    void requiresIdForUpdate() throws Exception {
        mvc.perform(put("/api/products/").contentType(MediaType.APPLICATION_JSON).content(PRODUCT))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").isNotEmpty());
        verifyNoInteractions(service);
    }
    private final ProductService service = mock(ProductService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new ProductController(service))
            .setControllerAdvice(new GlobalExceptionHandler()).build();

    @Test
    void rejectsUnreadableBodiesBeforeSaving() throws Exception {
        for (String body : new String[]{"", "{", "{\"stock\":\"abc\"}"}) {
            mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").isNotEmpty());
        }
        verifyNoInteractions(service);
    }

    @Test
    void acceptsProduct() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Teclado","precio":350.00,"stock":10}
                                """))
                .andExpect(status().isCreated());
        verify(service).save(any(Produc.class));
    }
}
