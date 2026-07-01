package com.hotelmanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelmanagement.AbstractIntegrationTest;
import com.hotelmanagement.dto.HotelRequest;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.repository.HotelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class HotelControllerIT extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private HotelRepository hotelRepository;

    @BeforeEach
    void cleanDb() {
        hotelRepository.deleteAll();
    }

    private Hotel persistHotel(String name, String city) {
        Hotel hotel = new Hotel();
        hotel.setName(name);
        hotel.setCity(city);
        return hotelRepository.save(hotel);
    }

    @Test
    void createHotel_returns201AndPersists() throws Exception {
        HotelRequest request = new HotelRequest("Grand Hotel", "Sahil Cd. 1", "Antalya", "Turkey", "+90 242 000 0000");

        mockMvc.perform(post("/api/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name", is("Grand Hotel")))
                .andExpect(jsonPath("$.city", is("Antalya")))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void createHotel_blankName_returns400() throws Exception {
        HotelRequest request = new HotelRequest("  ", null, null, null, null);

        mockMvc.perform(post("/api/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.fieldErrors.name").exists());
    }

    @Test
    void createHotel_phoneWithLetters_returns400() throws Exception {
        HotelRequest request = new HotelRequest("Grand Hotel", null, null, null, "ABC123xyz");

        mockMvc.perform(post("/api/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.phone").exists());
    }

    @Test
    void createHotel_validPhone_returns201() throws Exception {
        HotelRequest request = new HotelRequest("Grand Hotel", null, null, null, "+90 (212) 123-4567");

        mockMvc.perform(post("/api/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.phone", is("+90 (212) 123-4567")));
    }

    @Test
    void createHotel_nameAtMaxLength_returns201() throws Exception {
        HotelRequest request = new HotelRequest("a".repeat(150), null, null, null, null);

        mockMvc.perform(post("/api/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void createHotel_nameTooLong_returns400() throws Exception {
        HotelRequest request = new HotelRequest("a".repeat(151), null, null, null, null);

        mockMvc.perform(post("/api/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists());
    }

    @Test
    void getAll_returnsAllHotels() throws Exception {
        persistHotel("Hotel A", "Izmir");
        persistHotel("Hotel B", "Bodrum");

        mockMvc.perform(get("/api/hotels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getById_existing_returnsHotel() throws Exception {
        Hotel saved = persistHotel("Hotel A", "Izmir");

        mockMvc.perform(get("/api/hotels/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(saved.getId().intValue())))
                .andExpect(jsonPath("$.name", is("Hotel A")));
    }

    @Test
    void getById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/hotels/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void updateHotel_updatesFields() throws Exception {
        Hotel saved = persistHotel("Old Name", "Izmir");
        HotelRequest request = new HotelRequest("New Name", "New Address", "Ankara", "Turkey", "+90 312 123 4567");

        mockMvc.perform(put("/api/hotels/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("New Name")))
                .andExpect(jsonPath("$.city", is("Ankara")));
    }

    @Test
    void deleteHotel_withoutGuests_returns204() throws Exception {
        Hotel saved = persistHotel("Hotel A", "Izmir");

        mockMvc.perform(delete("/api/hotels/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/hotels/{id}", saved.getId()))
                .andExpect(status().isNotFound());
    }
}
