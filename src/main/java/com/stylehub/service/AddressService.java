package com.stylehub.service;

import java.util.List;
import java.util.Optional;

import com.stylehub.entity.Address;

public interface AddressService {

    Address saveAddress(Address address);

    Optional<Address> getAddressById(Long id);

    List<Address> getAddressesByUserId(Long userId);

    void deleteAddress(Long id);

}
