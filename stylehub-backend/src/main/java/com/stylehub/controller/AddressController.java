package com.stylehub.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stylehub.dto.AddressRequest;
import com.stylehub.dto.AddressResponse;
import com.stylehub.service.AddressService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/users/me/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;


    /**
     * POST /api/users/me/addresses
     * Adds a new address for the authenticated user.
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AddressResponse> addAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody AddressRequest request) {

        AddressResponse response =
                addressService.addAddress(userDetails.getUsername(), request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }


    /**
     * GET /api/users/me/addresses
     * Returns all addresses of the authenticated user.
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AddressResponse>> getAllAddresses(
            @AuthenticationPrincipal UserDetails userDetails) {

        List<AddressResponse> response =
                addressService.getAllAddresses(userDetails.getUsername());

        return ResponseEntity.ok(response);
    }


    /**
     * GET /api/users/me/addresses/{addressId}
     * Returns a specific address by ID (must belong to the authenticated user).
     */
    @GetMapping("/{addressId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AddressResponse> getAddressById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId) {

        AddressResponse response =
                addressService.getAddressById(userDetails.getUsername(), addressId);

        return ResponseEntity.ok(response);
    }


    /**
     * PUT /api/users/me/addresses/{addressId}
     * Updates an existing address.
     */
    @PutMapping("/{addressId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AddressResponse> updateAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId,
            @RequestBody AddressRequest request) {

        AddressResponse response =
                addressService.updateAddress(userDetails.getUsername(), addressId, request);

        return ResponseEntity.ok(response);
    }


    /**
     * DELETE /api/users/me/addresses/{addressId}
     * Deletes an address. If it was the default, the next one is auto-promoted.
     */
    @DeleteMapping("/{addressId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId) {

        addressService.deleteAddress(userDetails.getUsername(), addressId);
        return ResponseEntity.noContent().build();
    }


    /**
     * PATCH /api/users/me/addresses/{addressId}/set-default
     * Sets a specific address as the default.
     */
    @PatchMapping("/{addressId}/set-default")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AddressResponse> setDefaultAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId) {

        AddressResponse response =
                addressService.setDefaultAddress(userDetails.getUsername(), addressId);

        return ResponseEntity.ok(response);
    }

}
