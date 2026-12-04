
package com.dgw.repository;

import com.dgw.entity.Vendor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VendorRepository extends JpaRepository<Vendor, Integer> {

    @Query("""
            SELECT v FROM Vendor v
            WHERE LOWER(v.vendorName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(v.contactPersonName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(v.contactEmail) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR v.contactPhone LIKE CONCAT('%', :keyword, '%')
            """)
    Page<Vendor> searchVendors(
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
