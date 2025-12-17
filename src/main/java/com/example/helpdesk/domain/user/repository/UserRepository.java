package com.example.helpdesk.domain.user.repository;

import com.example.helpdesk.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);

    @Query("""
            SELECT u FROM User u
            JOIN u.role r
            WHERE r.roleName = :roleName
           """)
    List<User> findByRoleName(@Param("roleName") String roleName);
}
