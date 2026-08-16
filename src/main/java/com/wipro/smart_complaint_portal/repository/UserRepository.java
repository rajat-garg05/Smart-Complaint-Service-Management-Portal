package com.wipro.smart_complaint_portal.repository;

import com.wipro.smart_complaint_portal.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
    
    java.util.List<User> findByRole_Name(String roleName);
}