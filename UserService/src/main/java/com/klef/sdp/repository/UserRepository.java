package com.klef.sdp.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.sdp.entity.Role;
import com.klef.sdp.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailAndPassword(
            String email, String password);

    Optional<User> findByEmail(String email);

    List<User> findByRole(Role role);

    Optional<User> findByIdAndRole(Long id, Role role);

    boolean existsByLicenseNumber(String licenseNumber);
}