package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByClerkId(String clerkId);

    long deleteByClerkId(String clerkId);
}
