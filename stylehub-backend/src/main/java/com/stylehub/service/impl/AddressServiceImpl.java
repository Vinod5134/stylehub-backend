package com.stylehub.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stylehub.dto.AddressRequest;
import com.stylehub.dto.AddressResponse;
import com.stylehub.entity.Address;
import com.stylehub.entity.User;
import com.stylehub.exception.BadRequestException;
import com.stylehub.exception.ResourceNotFoundException;
import com.stylehub.repository.AddressRepository;
import com.stylehub.repository.UserRepository;
import com.stylehub.service.AddressService;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;


    @Override
    @Transactional
    public AddressResponse addAddress(String email, AddressRequest request) {

        User user = findUserOrThrow(email);

        // Enforce max 5 addresses per user
        long existingCount = addressRepository.findByUserId(user.getId()).size();
        if (existingCount >= 5) {
            throw new BadRequestException("You can have at most 5 saved addresses");
        }

        boolean makeDefault = Boolean.TRUE.equals(request.getDefaultAddress());

        // If this address should be default, unset any existing default
        if (makeDefault) {
            clearCurrentDefault(user.getId());
        }

        // If this is the very first address, auto-set as default
        if (existingCount == 0) {
            makeDefault = true;
        }

        Address address = Address.builder()
                .houseNumber(request.getHouseNumber())
                .street(request.getStreet())
                .landmark(request.getLandmark())
                .city(request.getCity())
                .state(request.getState())
                .country(request.getCountry())
                .postalCode(request.getPostalCode())
                .addressType(request.getAddressType())
                .defaultAddress(makeDefault)
                .user(user)
                .build();

        return mapToResponse(addressRepository.save(address));
    }


    @Override
    @Transactional(readOnly = true)
    public AddressResponse getAddressById(String email, Long addressId) {

        User user = findUserOrThrow(email);
        Address address = findAddressOrThrow(addressId, user.getId());
        return mapToResponse(address);
    }


    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getAllAddresses(String email) {

        User user = findUserOrThrow(email);
        return addressRepository.findByUserId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    @Override
    @Transactional
    public AddressResponse updateAddress(String email, Long addressId, AddressRequest request) {

        User user = findUserOrThrow(email);
        Address address = findAddressOrThrow(addressId, user.getId());

        if (request.getHouseNumber() != null) address.setHouseNumber(request.getHouseNumber());
        if (request.getStreet() != null)      address.setStreet(request.getStreet());
        if (request.getLandmark() != null)    address.setLandmark(request.getLandmark());
        if (request.getCity() != null)        address.setCity(request.getCity());
        if (request.getState() != null)       address.setState(request.getState());
        if (request.getCountry() != null)     address.setCountry(request.getCountry());
        if (request.getPostalCode() != null)  address.setPostalCode(request.getPostalCode());
        if (request.getAddressType() != null) address.setAddressType(request.getAddressType());

        // Handle default flag update
        if (Boolean.TRUE.equals(request.getDefaultAddress()) && !address.getDefaultAddress()) {
            clearCurrentDefault(user.getId());
            address.setDefaultAddress(true);
        }

        return mapToResponse(addressRepository.save(address));
    }


    @Override
    @Transactional
    public void deleteAddress(String email, Long addressId) {

        User user = findUserOrThrow(email);
        Address address = findAddressOrThrow(addressId, user.getId());

        boolean wasDefault = Boolean.TRUE.equals(address.getDefaultAddress());
        addressRepository.delete(address);

        // If the deleted address was default, promote the next available one
        if (wasDefault) {
            List<Address> remaining = addressRepository.findByUserId(user.getId());
            if (!remaining.isEmpty()) {
                Address next = remaining.get(0);
                next.setDefaultAddress(true);
                addressRepository.save(next);
            }
        }
    }


    @Override
    @Transactional
    public AddressResponse setDefaultAddress(String email, Long addressId) {

        User user = findUserOrThrow(email);
        Address address = findAddressOrThrow(addressId, user.getId());

        clearCurrentDefault(user.getId());
        address.setDefaultAddress(true);

        return mapToResponse(addressRepository.save(address));
    }


    // ── Helpers ───────────────────────────────────────────────────────────────

    private User findUserOrThrow(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Address findAddressOrThrow(Long addressId, Long userId) {

        return addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Address not found with id: " + addressId));
    }

    private void clearCurrentDefault(Long userId) {

        addressRepository.findByUserIdAndDefaultAddressTrue(userId)
                .forEach(addr -> {
                    addr.setDefaultAddress(false);
                    addressRepository.save(addr);
                });
    }

    private AddressResponse mapToResponse(Address address) {

        return AddressResponse.builder()
                .addressId(address.getId())
                .houseNumber(address.getHouseNumber())
                .street(address.getStreet())
                .landmark(address.getLandmark())
                .city(address.getCity())
                .state(address.getState())
                .country(address.getCountry())
                .postalCode(address.getPostalCode())
                .addressType(address.getAddressType())
                .defaultAddress(address.getDefaultAddress())
                .createdAt(address.getCreatedAt())
                .updatedAt(address.getUpdatedAt())
                .build();
    }

}
