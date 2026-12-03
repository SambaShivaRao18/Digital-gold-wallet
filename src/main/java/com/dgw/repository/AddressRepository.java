
package com.dgw.repository;

import com.dgw.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AddressRepository
        extends JpaRepository<Address, Integer> {

    @Query("""
            SELECT a
            FROM Address a
            WHERE LOWER(TRIM(a.street)) = LOWER(:street)
              AND LOWER(TRIM(a.city)) = LOWER(:city)
              AND LOWER(TRIM(a.state)) = LOWER(:state)
              AND LOWER(TRIM(COALESCE(a.postalCode, ''))) = LOWER(:postalCode)
              AND LOWER(TRIM(a.country)) = LOWER(:country)
            """)
    Optional<Address> findMatchingAddress(
            @Param("street") String street,
            @Param("city") String city,
            @Param("state") String state,
            @Param("postalCode") String postalCode,
            @Param("country") String country
    );
}
