package com.nexadesk.user.repository;

import com.nexadesk.user.entity.Role;
import com.nexadesk.user.entity.RoleName;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoleRepository
        extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}