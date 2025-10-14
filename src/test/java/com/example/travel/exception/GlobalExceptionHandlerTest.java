package com.example.travel.exception;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.travel.service.TripServiceInterface;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests for GlobalExceptionHandler
 */
@WebMvcTest(controllers = {GlobalExceptionHandlerTest.TestController.class})
public class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TripServiceInterface tripService;

    @Test
    public void testTripNotFoundException() throws Exception {
        mockMvc.perform(get("/test/trip-not-found"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 404))
                .andExpect(model().attribute("error", "Trip Not Found"));
    }

    @Test
    public void testIllegalArgumentException() throws Exception {
        mockMvc.perform(get("/test/illegal-argument"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 400))
                .andExpect(model().attribute("error", "Invalid Input"));
    }

    @Test
    public void testGenericException() throws Exception {
        mockMvc.perform(get("/test/generic-exception"))
                .andExpect(status().isInternalServerError())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 500))
                .andExpect(model().attribute("error", "Internal Server Error"));
    }

    @Test
    public void testExportException() throws Exception {
        mockMvc.perform(get("/test/export-exception"))
                .andExpect(status().isInternalServerError())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 500))
                .andExpect(model().attribute("error", "Export Error"));
    }

    /**
     * Test controller to trigger exceptions
     */
    @RestController
    static class TestController {

        @GetMapping("/test/trip-not-found")
        public String tripNotFound() {
            throw new TripNotFoundException("Test trip not found");
        }

        @GetMapping("/test/illegal-argument")
        public String illegalArgument() {
            throw new IllegalArgumentException("Test illegal argument");
        }

        @GetMapping("/test/generic-exception")
        public String genericException() {
            throw new RuntimeException("Test generic exception");
        }

        @GetMapping("/test/export-exception")
        public String exportException() {
            throw new ExportException("Test export error", "CSV", 100);
        }
    }
}