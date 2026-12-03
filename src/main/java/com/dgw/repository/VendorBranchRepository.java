package com.dgw.repository;

import com.dgw.entity.VendorBranch;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendorBranchRepository
        extends JpaRepository<VendorBranch, Integer> {
}