package com.stylehub.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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


    // POST /api/users/me/addresses
    @PostMapping
    public ResponseEntity<AddressResponse> addAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody AddressRequest request) {

        return new ResponseEntity<>(
                addressService.addAddress(userDetails.getUsername(), request),
                HttpStatus.CREATED);
    }


    // GET /api/users/me/addresses
    @GetMapping
    public ResponseEntity<List<AddressResponse>> getAllAddresses(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(addressService.getAllAddresses(userDetails.getUsername()));
    }


    // GET /api/users/me/addresses/{addressId}
    @GetMapping("/{addressId}")
    public ResponseEntity<AddressResponse> getAddressById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId) {

        return ResponseEntity.ok(addressService.getAddressById(userDetails.getUsername(), addressId));
    }


    // PUT /api/users/me/addresses/{addressId}
    @PutMapping("/{addressId}")
    public ResponseEntity<AddressResponse> updateAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId,
            @RequestBody AddressRequest request) {

        return ResponseEntity.ok(addressService.updateAddress(userDetails.getUsername(), addressId, request));
    }


    // DELETE /api/users/me/addresses/{addressId}
    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId) {

        addressService.deleteAddress(userDetails.getUsername(), addressId);
        return ResponseEntity.noContent().build();
    }


    // PATCH /api/users/me/addresses/{addressId}/set-default
    @PatchMapping("/{addressId}/set-default")
    public ResponseEntity<AddressResponse> setDefaultAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId) {

        return ResponseEntity.ok(addressService.setDefaultAddress(userDetails.getUsername(), addressId));
    }

}
