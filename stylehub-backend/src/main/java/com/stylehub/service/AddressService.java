package com.stylehub.service;

import java.util.List;

import com.stylehub.dto.AddressRequest;
import com.stylehub.dto.AddressResponse;


public interface AddressService {

    AddressResponse addAddress(String email, AddressRequest request);

    AddressResponse getAddressById(String email, Long addressId);

    List<AddressResponse> getAllAddresses(String email);

    AddressResponse updateAddress(String email, Long addressId, AddressRequest request);

    void deleteAddress(String email, Long addressId);

    AddressResponse setDefaultAddress(String email, Long addressId);

}
