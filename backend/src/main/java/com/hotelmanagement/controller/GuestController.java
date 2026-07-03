package com.hotelmanagement.controller;

import com.hotelmanagement.dto.GuestRequest;
import com.hotelmanagement.dto.GuestResponse;
import com.hotelmanagement.dto.NotificationRequest;
import com.hotelmanagement.dto.NotificationResponse;
import com.hotelmanagement.dto.PageResponse;
import com.hotelmanagement.service.GuestNotificationService;
import com.hotelmanagement.service.GuestService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/guests")
public class GuestController {

    private final GuestService guestService;
    private final GuestNotificationService guestNotificationService;

    public GuestController(GuestService guestService, GuestNotificationService guestNotificationService) {
        this.guestService = guestService;
        this.guestNotificationService = guestNotificationService;
    }

    /**
     * List guests with optional filtering (lastName, voucherNumber, hotelId),
     * sorting (?sort=checkInDate,desc) and pagination (?page=0&size=20).
     */
    @GetMapping
    public PageResponse<GuestResponse> search(
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String voucherNumber,
            @RequestParam(required = false) Long hotelId,
            @PageableDefault(size = 20, sort = "checkInDate", direction = Sort.Direction.ASC) Pageable pageable) {
        return guestService.search(lastName, voucherNumber, hotelId, pageable);
    }

    @GetMapping("/{id}")
    public GuestResponse getById(@PathVariable Long id) {
        return guestService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GuestResponse create(@Valid @RequestBody GuestRequest request) {
        return guestService.create(request);
    }

    @PutMapping("/{id}")
    public GuestResponse update(@PathVariable Long id, @Valid @RequestBody GuestRequest request) {
        return guestService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        guestService.delete(id);
    }

    @PostMapping("/{id}/notifications")
    public NotificationResponse sendNotification(@PathVariable Long id,
                                                 @Valid @RequestBody NotificationRequest request) {
        return guestNotificationService.send(id, request);
    }
}
