package com.ashwinkumard.SpringSecurityDemo.repo;

import com.ashwinkumard.SpringSecurityDemo.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;


public interface UserRepo extends JpaRepository<Users, Integer> {

    Users findByUsername(String username);
}

// plain -> cipher => it needs a key, and encryption key may be hackde so all password will gets revealed.
// so we use hasin sha256 , we make hasing multiple times.
// plain -> hash1 -> hash2 -> has2
