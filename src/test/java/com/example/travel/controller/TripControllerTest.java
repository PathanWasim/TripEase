package com.example.travel.controller;

import com.example.travel.exception.TripNotFoundException;
import com.example.travel.model.Trip;
import com.example.travel.service.TripServiceInterface;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for TripController
 * Tests the web layer functionality for trip operations
 */
@WebMvcTest(TripController.class)
public class TripControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TripServiceInterface tripService;

    @Test
    public void testShowAddForm() throws Exception {
        mockMvc.perform(get("/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("trips/add"))
                .andExpect(model().attributeExists("trip"))
                .andExpect(model().attribute("isEdit", false));
    }

    @Test
    public void testShowEditForm() throws Exception {
        Trip trip = createSampleTrip();
        when(tripService.getTripById(1L)).thenReturn(trip);

        mockMvc.perform(get("/edit/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("trips/edit"))
                .andExpect(model().attributeExists("trip"))
                .andExpect(model().attribute("isEdit", true));
    }

    @Test
    public void testSaveNewTrip() throws Exception {
        Trip trip = createSampleTrip();
        when(tripService.saveTrip(any(Trip.class))).thenReturn(trip);

        mockMvc.perform(post("/save")
                .param("destination", "Paris, France")
                .param("startDate", "2024-06-01")
                .param("endDate", "2024-06-07")
                .param("cost", "1500.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    public void testDeleteTrip() throws Exception {
        mockMvc.perform(post("/delete/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    public void testDeleteNonExistentTrip() throws Exception {
        doThrow(new TripNotFoundException("Trip not found")).when(tripService).deleteTrip(999L);

        mockMvc.perform(post("/delete/999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    public void testSearchTrips() throws Exception {
        mockMvc.perform(get("/search")
                .param("destination", "Paris")
                .param("startDate", "2024-06-01")
                .param("endDate", "2024-06-07"))
                .andExpect(status().isOk())
                .andExpect(view().name("trips/list"))
                .andExpect(model().attributeExists("searchCriteria"));
    }

    @Test
    public void testClearSearch() throws Exception {
        mockMvc.perform(get("/search/clear"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    private Trip createSampleTrip() {
        Trip trip = new Trip();
        trip.setId(1L);
        trip.setDestination("Paris, France");
        trip.setStartDate(LocalDate.of(2024, 6, 1));
        trip.setEndDate(LocalDate.of(2024, 6, 7));
        trip.setCost(new BigDecimal("1500.00"));
        return trip;
    }

    @Test
    public void testExportOptionsPage() throws Exception {
        mockMvc.perform(get("/export-options"))
                .andExpect(status().isOk())
                .andExpect(view().name("trips/export"))
                .andExpect(model().attributeExists("pageTitle"));
    }

    @Test
    public void testExportCSV() throws Exception {
        mockMvc.perform(get("/export"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "text/csv"))
                .andExpect(header().exists("Content-Disposition"));
    }

    @Test
    public void testExportJSON() throws Exception {
        mockMvc.perform(get("/export/json"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(header().exists("Content-Disposition"));
    }
}