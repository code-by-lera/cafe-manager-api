package com.cafe.cafemanager.repository;

import com.cafe.cafemanager.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByLoyaltyCode(String loyaltyCode);
    boolean existsByPhone(String phone);
    boolean existsByLoyaltyCode(String loyaltyCode);
}
