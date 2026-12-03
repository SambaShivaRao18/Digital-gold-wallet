
package com.dgw.mapper;

import com.dgw.dto.request.VendorRequest;
import com.dgw.dto.response.VendorResponse;
import com.dgw.entity.Vendor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class VendorMapper {

    public Vendor toEntity(VendorRequest request) {

        return Vendor.builder()
                .vendorName(request.getVendorName().trim())
                .description(request.getDescription())
                .contactPersonName(request.getContactPersonName())
                .contactEmail(request.getContactEmail())
                .contactPhone(request.getContactPhone())
                .websiteUrl(normalizeWebsiteUrl(request.getWebsiteUrl()))
                .totalGoldQuantity(request.getTotalGoldQuantity())
                .currentGoldPrice(request.getCurrentGoldPrice())
                .createdAt(LocalDateTime.now())
                .build();
    }

    public void updateEntity(Vendor vendor, VendorRequest request) {

        vendor.setVendorName(request.getVendorName().trim());
        vendor.setDescription(request.getDescription());
        vendor.setContactPersonName(request.getContactPersonName());
        vendor.setContactEmail(request.getContactEmail());
        vendor.setContactPhone(request.getContactPhone());
        vendor.setWebsiteUrl(normalizeWebsiteUrl(request.getWebsiteUrl()));
        vendor.setTotalGoldQuantity(request.getTotalGoldQuantity());
        vendor.setCurrentGoldPrice(request.getCurrentGoldPrice());
    }

    public VendorResponse toResponse(Vendor vendor) {

        VendorResponse response = new VendorResponse();

        response.setVendorId(vendor.getVendorId());
        response.setVendorName(vendor.getVendorName());
        response.setDescription(vendor.getDescription());
        response.setContactPersonName(vendor.getContactPersonName());
        response.setContactEmail(vendor.getContactEmail());
        response.setContactPhone(vendor.getContactPhone());
        response.setWebsiteUrl(vendor.getWebsiteUrl());
        response.setTotalGoldQuantity(vendor.getTotalGoldQuantity());
        response.setCurrentGoldPrice(vendor.getCurrentGoldPrice());
        response.setCreatedAt(vendor.getCreatedAt());

        return response;
    }

    private String normalizeWebsiteUrl(String websiteUrl) {

        if (websiteUrl == null || websiteUrl.isBlank()) {
            return null;
        }

        String url = websiteUrl.trim();

        if (!url.matches("(?i)^https?://.*")) {
            url = "https://" + url;
        }

        return url;
    }
}
