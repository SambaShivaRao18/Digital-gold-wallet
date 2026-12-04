
package com.dgw.service;

import com.dgw.dto.request.VendorRequest;
import com.dgw.dto.response.VendorResponse;
import org.springframework.data.domain.Page;

public interface VendorService {

    Page<VendorResponse> getAllVendors(String keyword, int page, int size);

    VendorResponse getVendorById(Integer vendorId);

    VendorResponse createVendor(VendorRequest request);

    VendorResponse updateVendor(Integer vendorId, VendorRequest request);

    void deleteVendor(Integer vendorId);
}
