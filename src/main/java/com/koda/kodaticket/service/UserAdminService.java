package com.koda.kodaticket.service;

import com.koda.kodaticket.dto.RoleAssignmentRequest;
import com.koda.kodaticket.dto.UserResponse;
import com.koda.kodaticket.entity.Role;
import com.koda.kodaticket.entity.User;
import com.koda.kodaticket.exception.BusinessRuleException;
import com.koda.kodaticket.exception.ResourceNotFoundException;
import com.koda.kodaticket.repository.RoleRepository;
import com.koda.kodaticket.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class UserAdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserAdminService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Transactional
    public UserResponse assignRoles(Long userId, RoleAssignmentRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User dengan id " + userId + " tidak ditemukan"));
        List<Role> roles = roleRepository.findByNameIn(request.roles());
        if (roles.size() != request.roles().size()) {
            throw new BusinessRuleException("Terdapat role yang tidak dikenal");
        }
        Set<Role> newRoles = new HashSet<>(roles);
        user.replaceRoles(newRoles);
        return UserResponse.from(user);
    }
}
