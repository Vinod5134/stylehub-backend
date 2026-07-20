package com.stylehub.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.stylehub.entity.Address;
import com.stylehub.repository.AddressRepository;
import com.stylehub.service.AddressService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;

    @Override
    public Address saveAddress(Address address) {

        return addressRepository.save(address);
    }

    @Override
    public Optional<Address> getAddressById(Long id) {

        return addressRepository.findById(id);
    }

    @Override
    public List<Address> getAddressesByUserId(Long userId) {

        return addressRepository.findByUserId(userId);
    }

    @Override
    public void deleteAddress(Long id) {

        addressRepository.deleteById(id);
    }

}
