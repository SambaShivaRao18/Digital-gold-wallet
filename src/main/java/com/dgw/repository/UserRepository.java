package com.dgw.repository;

import com.dgw.entity.User;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Integer> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndUserIdNot(
            String email,
            Integer userId
    );

    @Query("""
            SELECT u
            FROM User u
            LEFT JOIN u.address a
            WHERE
                :keyword IS NULL
                OR :keyword = ''
                OR LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(COALESCE(a.city, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(COALESCE(a.state, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<User> searchUsers(
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query("""
            SELECT u
            FROM User u
            LEFT JOIN FETCH u.address
            WHERE u.userId = :userId
            """)
    Optional<User> findByIdWithAddress(
            @Param("userId") Integer userId
    );
}