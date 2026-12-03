package com.dgw.service.impl;

import com.dgw.dto.request.VendorRequest;
import com.dgw.dto.response.VendorResponse;
import com.dgw.entity.Address;
import com.dgw.entity.Vendor;
import com.dgw.entity.VendorBranch;
import com.dgw.exception.ResourceNotFoundException;
import com.dgw.mapper.VendorMapper;
import com.dgw.repository.AddressRepository;
import com.dgw.repository.VendorBranchRepository;
import com.dgw.repository.VendorRepository;
import com.dgw.service.VendorService;
import com.dgw.util.PaginationUtil;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Service
@Transactional
public class VendorServiceImpl implements VendorService {

    private final VendorRepository vendorRepository;
    private final VendorBranchRepository vendorBranchRepository;
    private final AddressRepository addressRepository;
    private final VendorMapper vendorMapper;

    public VendorServiceImpl(
            VendorRepository vendorRepository,
            VendorBranchRepository vendorBranchRepository,
            AddressRepository addressRepository,
            VendorMapper vendorMapper
    ) {
        this.vendorRepository = vendorRepository;
        this.vendorBranchRepository = vendorBranchRepository;
        this.addressRepository = addressRepository;
        this.vendorMapper = vendorMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VendorResponse> getAllVendors(
            String keyword,
            int page,
            int size
    ) {

        Pageable pageable = PaginationUtil.createPageable(
                page,
                size,
                "vendorName",
                Set.of("vendorName"),
                Sort.Direction.ASC
        );

        Page<Vendor> vendors;

        if (keyword == null || keyword.isBlank()) {
            vendors = vendorRepository.findAll(pageable);
        } else {
            vendors = vendorRepository.searchVendors(
                    keyword.trim(),
                    pageable
            );
        }

        return vendors.map(vendorMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public VendorResponse getVendorById(Integer vendorId) {

        Vendor vendor = findVendor(vendorId);

        return vendorMapper.toResponse(vendor);
    }

    @Override
    public VendorResponse createVendor(VendorRequest request) {

        // 1. Validate and normalize address input
        String street = normalizeRequired(request.getStreet(), "Street");
        String city = normalizeRequired(request.getCity(), "City");
        String state = normalizeRequired(request.getState(), "State");
        String country = normalizeRequired(request.getCountry(), "Country");

        String postalCode = normalizeOptional(request.getPostalCode());

        // 2. Find an existing matching address
        Address address = addressRepository.findMatchingAddress(
                street,
                city,
                state,
                postalCode == null ? "" : postalCode,
                country
        ).orElseGet(() -> {

            // 3. Insert a new address if no match exists
            Address newAddress = Address.builder()
                    .street(street)
                    .city(city)
                    .state(state)
                    .postalCode(postalCode)
                    .country(country)
                    .build();

            return addressRepository.save(newAddress);
        });

        // 4. Insert vendor
        Vendor vendor = vendorMapper.toEntity(request);

        Vendor savedVendor = vendorRepository.save(vendor);

        // 5. Create the initial vendor branch
        VendorBranch branch = VendorBranch.builder()
                .vendor(savedVendor)
                .address(address)
                .quantity(BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .build();

        vendorBranchRepository.save(branch);

        // 6. Return vendor response (address is not exposed)
        return vendorMapper.toResponse(savedVendor);
    }

    @Override
    public VendorResponse updateVendor(
            Integer vendorId,
            VendorRequest request
    ) {

        Vendor vendor = findVendor(vendorId);

        vendorMapper.updateEntity(vendor, request);

        Vendor updatedVendor = vendorRepository.save(vendor);

        // Address and branch are not changed during vendor editing.
        return vendorMapper.toResponse(updatedVendor);
    }

    @Override
    public void deleteVendor(Integer vendorId) {

        Vendor vendor = findVendor(vendorId);

        vendorRepository.delete(vendor);
    }

    private Vendor findVendor(Integer vendorId) {

        return vendorRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vendor not found with ID: " + vendorId
                ));
    }

    private String normalizeRequired(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }

        return value.trim();
    }

    private String normalizeOptional(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}