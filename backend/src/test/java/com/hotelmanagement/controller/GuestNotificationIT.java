package com.hotelmanagement.controller;

import com.hotelmanagement.AbstractIntegrationTest;
import com.hotelmanagement.entity.Guest;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.repository.GuestRepository;
import com.hotelmanagement.repository.HotelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GuestNotificationIT extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private GuestRepository guestRepository;

    @BeforeEach
    void cleanDb() {
        guestRepository.deleteAll();
        hotelRepository.deleteAll();
    }

    private Guest persistGuest(String email, String phone) {
        Hotel hotel = new Hotel();
        hotel.setName("Grand Hotel");
        hotel = hotelRepository.save(hotel);

        Guest guest = new Guest();
        guest.setHotel(hotel);
        guest.setFirstName("Ali");
        guest.setLastName("Yilmaz");
        guest.setVoucherNumber("VCH-1");
        guest.setEmail(email);
        guest.setPhone(phone);
        return guestRepository.save(guest);
    }

    @Test
    void sendEmail_returns200Success() throws Exception {
        Guest guest = persistGuest("ali@example.com", null);

        mockMvc.perform(post("/api/guests/{id}/notifications", guest.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"channel\":\"EMAIL\",\"message\":\"Welcome!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.channel", is("EMAIL")))
                .andExpect(jsonPath("$.recipient", is("ali@example.com")))
                .andExpect(jsonPath("$.note").exists());
    }

    @Test
    void sendSms_returns200Success() throws Exception {
        Guest guest = persistGuest(null, "+90 532 000 0000");

        mockMvc.perform(post("/api/guests/{id}/notifications", guest.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"channel\":\"SMS\",\"message\":\"Welcome!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.channel", is("SMS")))
                .andExpect(jsonPath("$.recipient", is("+90 532 000 0000")));
    }

    @Test
    void sendEmail_guestHasNoEmail_returns400() throws Exception {
        Guest guest = persistGuest(null, "+90 532 000 0000");

        mockMvc.perform(post("/api/guests/{id}/notifications", guest.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"channel\":\"EMAIL\",\"message\":\"Hi\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    void send_guestNotFound_returns404() throws Exception {
        mockMvc.perform(post("/api/guests/{id}/notifications", 999999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"channel\":\"EMAIL\",\"message\":\"Hi\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void send_invalidChannel_returns400() throws Exception {
        Guest guest = persistGuest("ali@example.com", null);

        mockMvc.perform(post("/api/guests/{id}/notifications", guest.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"channel\":\"WHATSAPP\",\"message\":\"Hi\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void send_blankMessage_returns400() throws Exception {
        Guest guest = persistGuest("ali@example.com", null);

        mockMvc.perform(post("/api/guests/{id}/notifications", guest.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"channel\":\"EMAIL\",\"message\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.message").exists());
    }
}
