package com.hotelmanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelmanagement.AbstractIntegrationTest;
import com.hotelmanagement.dto.GuestRequest;
import com.hotelmanagement.entity.Guest;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.repository.GuestRepository;
import com.hotelmanagement.repository.HotelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GuestControllerIT extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private GuestRepository guestRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDb() {
        guestRepository.deleteAll();
        hotelRepository.deleteAll();
    }

    private Hotel persistHotel(String name) {
        Hotel hotel = new Hotel();
        hotel.setName(name);
        return hotelRepository.save(hotel);
    }

    private Guest persistGuest(Hotel hotel, String firstName, String lastName, String voucher,
                               LocalDate checkIn, LocalDate checkOut) {
        Guest guest = new Guest();
        guest.setHotel(hotel);
        guest.setFirstName(firstName);
        guest.setLastName(lastName);
        guest.setVoucherNumber(voucher);
        guest.setCheckInDate(checkIn);
        guest.setCheckOutDate(checkOut);
        return guestRepository.save(guest);
    }

    // ---------- Create ----------

    @Test
    void createGuest_returns201AndPersists() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        GuestRequest request = new GuestRequest(hotel.getId(), "Ali", "Yilmaz", "VCH-100",
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 5), "ali@example.com", "+90 532 000 0000");

        mockMvc.perform(post("/api/guests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.hotelId", is(hotel.getId().intValue())))
                .andExpect(jsonPath("$.hotelName", is("Grand Hotel")))
                .andExpect(jsonPath("$.lastName", is("Yilmaz")))
                .andExpect(jsonPath("$.voucherNumber", is("VCH-100")))
                .andExpect(jsonPath("$.email", is("ali@example.com")))
                .andExpect(jsonPath("$.phone", is("+90 532 000 0000")));
    }

    @Test
    void createGuest_nonExistentHotel_returns404() throws Exception {
        GuestRequest request = new GuestRequest(999999L, "Ali", "Yilmaz", "VCH-100", null, null, null, null);

        mockMvc.perform(post("/api/guests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void createGuest_blankVoucher_returns400() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        GuestRequest request = new GuestRequest(hotel.getId(), "Ali", "Yilmaz", "  ", null, null, null, null);

        mockMvc.perform(post("/api/guests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.voucherNumber").exists());
    }

    @Test
    void createGuest_sameDayCheckInOut_returns201() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        GuestRequest request = new GuestRequest(hotel.getId(), "Ali", "Yilmaz", "VCH-100",
                LocalDate.of(2026, 7, 10), LocalDate.of(2026, 7, 10), null, null);

        mockMvc.perform(post("/api/guests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void createGuest_checkoutBeforeCheckin_returns400() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        GuestRequest request = new GuestRequest(hotel.getId(), "Ali", "Yilmaz", "VCH-100",
                LocalDate.of(2026, 7, 10), LocalDate.of(2026, 7, 5), null, null);

        mockMvc.perform(post("/api/guests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.checkOutDateValid").exists());
    }

    // ---------- Filtering ----------

    @Test
    void filterByLastName_isCaseInsensitiveAndPartial() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        persistGuest(hotel, "Ali", "Yilmaz", "VCH-1", null, null);
        persistGuest(hotel, "Veli", "Demir", "VCH-2", null, null);

        mockMvc.perform(get("/api/guests").param("lastName", "yIL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].lastName", is("Yilmaz")));
    }

    @Test
    void filterByLastName_turkishDottedI_matches() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        persistGuest(hotel, "Mirhat", "Fidan", "VCH-1", null, null);

        // Turkish uppercase dotted "İ" must still find ASCII "Fidan"
        mockMvc.perform(get("/api/guests").param("lastName", "FİDAN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].lastName", is("Fidan")));
    }

    @Test
    void filterByLastName_foldsTurkishChars() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        persistGuest(hotel, "Ay", "Şahin", "VCH-2", null, null);

        // ASCII "sahin" and "SAHIN" both fold to match "Şahin"
        mockMvc.perform(get("/api/guests").param("lastName", "sahin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].lastName", is("Şahin")));

        mockMvc.perform(get("/api/guests").param("lastName", "SAHIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].lastName", is("Şahin")));
    }

    @Test
    void filterByVoucherNumber_isPartial() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        persistGuest(hotel, "Ali", "Yilmaz", "ABC-111", null, null);
        persistGuest(hotel, "Veli", "Demir", "XYZ-222", null, null);

        mockMvc.perform(get("/api/guests").param("voucherNumber", "abc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].voucherNumber", is("ABC-111")));
    }

    // ---------- Sorting ----------

    @Test
    void sortByCheckInDateDesc_ordersCorrectly() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        persistGuest(hotel, "A", "Early", "V1", LocalDate.of(2026, 7, 1), null);
        persistGuest(hotel, "B", "Late", "V2", LocalDate.of(2026, 7, 20), null);

        mockMvc.perform(get("/api/guests").param("sort", "checkInDate,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].lastName", is("Late")))
                .andExpect(jsonPath("$.content[1].lastName", is("Early")));
    }

    @Test
    void sortByCheckInDate_nullDatesPlacement() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        persistGuest(hotel, "A", "WithDate", "V1", LocalDate.of(2026, 1, 1), null);
        persistGuest(hotel, "B", "NoDate", "V2", null, null);

        // Postgres default: ASC -> NULLS LAST (dated row first)
        mockMvc.perform(get("/api/guests").param("sort", "checkInDate,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].lastName", is("WithDate")))
                .andExpect(jsonPath("$.content[1].lastName", is("NoDate")));

        // Postgres default: DESC -> NULLS FIRST (null row first)
        mockMvc.perform(get("/api/guests").param("sort", "checkInDate,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].lastName", is("NoDate")))
                .andExpect(jsonPath("$.content[1].lastName", is("WithDate")));
    }

    @Test
    void invalidSortProperty_returns400() throws Exception {
        mockMvc.perform(get("/api/guests").param("sort", "password,desc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    // ---------- Pagination ----------

    @Test
    void pagination_returnsPagedSubset() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        persistGuest(hotel, "A", "One", "V1", LocalDate.of(2026, 7, 1), null);
        persistGuest(hotel, "B", "Two", "V2", LocalDate.of(2026, 7, 2), null);
        persistGuest(hotel, "C", "Three", "V3", LocalDate.of(2026, 7, 3), null);

        mockMvc.perform(get("/api/guests").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(false)));
    }

    // ---------- Update / Delete ----------

    @Test
    void updateGuest_changesFieldsAndHotel() throws Exception {
        Hotel hotelA = persistHotel("Hotel A");
        Hotel hotelB = persistHotel("Hotel B");
        Guest guest = persistGuest(hotelA, "Ali", "Yilmaz", "VCH-1", null, null);

        GuestRequest request = new GuestRequest(hotelB.getId(), "Ali", "Kaya", "VCH-9",
                LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 3), null, null);

        mockMvc.perform(put("/api/guests/{id}", guest.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName", is("Kaya")))
                .andExpect(jsonPath("$.hotelId", is(hotelB.getId().intValue())))
                .andExpect(jsonPath("$.hotelName", is("Hotel B")));
    }

    @Test
    void deleteGuest_returns204() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        Guest guest = persistGuest(hotel, "Ali", "Yilmaz", "VCH-1", null, null);

        mockMvc.perform(delete("/api/guests/{id}", guest.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/guests/{id}", guest.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteGuest_isSoftDelete_rowRemainsWithTimestamp() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        Guest guest = persistGuest(hotel, "Ali", "Yilmaz", "VCH-1", null, null);

        mockMvc.perform(delete("/api/guests/{id}", guest.getId()))
                .andExpect(status().isNoContent());

        Integer active = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM guests WHERE id = ? AND deleted_at IS NULL", Integer.class, guest.getId());
        Integer softDeleted = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM guests WHERE id = ? AND deleted_at IS NOT NULL", Integer.class, guest.getId());

        assertThat(active).isZero();
        assertThat(softDeleted).isEqualTo(1);
    }

    @Test
    void deleteHotel_afterItsGuestSoftDeleted_succeeds() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        Guest guest = persistGuest(hotel, "Ali", "Yilmaz", "VCH-1", null, null);

        mockMvc.perform(delete("/api/hotels/{id}", hotel.getId()))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/guests/{id}", guest.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/hotels/{id}", hotel.getId()))
                .andExpect(status().isNoContent());
    }

    // ---------- Restrict: hotel with guests cannot be deleted ----------

    @Test
    void deleteHotelWithGuests_returns409() throws Exception {
        Hotel hotel = persistHotel("Grand Hotel");
        persistGuest(hotel, "Ali", "Yilmaz", "VCH-1", null, null);

        mockMvc.perform(delete("/api/hotels/{id}", hotel.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }
}
