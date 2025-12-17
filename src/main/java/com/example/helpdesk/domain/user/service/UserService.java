package com.example.helpdesk.domain.user.service;

import com.example.helpdesk.domain.user.entity.Role;
import com.example.helpdesk.exception.customexceptions.ConflictException;
import com.example.helpdesk.exception.customexceptions.EntityNotFoundException;
import com.example.helpdesk.exception.ErrorCode;
import com.example.helpdesk.domain.user.repository.RoleRepository;
import com.example.helpdesk.domain.user.dto.UserCreateRequest;
import com.example.helpdesk.domain.user.dto.UserResponse;
import com.example.helpdesk.domain.user.entity.User;
import com.example.helpdesk.domain.user.mapper.UserMapper;
import com.example.helpdesk.domain.user.repository.UserRepository;
import com.example.helpdesk.exception.util.EntityNotFoundExceptionHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;


    @Transactional(readOnly = true)
    public UserResponse getUserById(Integer id) {
        User user = EntityNotFoundExceptionHelper.findByIdOrThrow(
                userRepository, id, "User");
        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User with email " + email + " not found"));
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException(ErrorCode.EMAIL_ALREADY_EXISTS, 
                    "User with email " + request.getEmail() + " already exists");
        }

        Role role = roleRepository.findByRoleName(request.getRoleName())
                .orElseThrow(() -> new
                        EntityNotFoundException("Role with name " + request.getRoleName() + " not found"));

        User user = new User();
        user.setRole(role);
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());
        user.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);

        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw e;
        }
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse updateUser(Integer id, UserCreateRequest request) {
        User user = EntityNotFoundExceptionHelper.findByIdOrThrow(
                userRepository, id, "User");

        if (request.getRoleName() != null) {
            Role role = roleRepository.findByRoleName(request.getRoleName())
                    .orElseThrow(() -> new EntityNotFoundException("Role with name " + request.getRoleName() + " not found"));
            user.setRole(role);
        }

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            if (!user.getEmail().equals(request.getEmail()) && 
                userRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new ConflictException(ErrorCode.EMAIL_ALREADY_EXISTS, 
                        "User with email " + request.getEmail() + " already exists");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getFirstName() != null && !request.getFirstName().isBlank()) {
            user.setFirstName(request.getFirstName());
        }

        if (request.getLastName() != null && !request.getLastName().isBlank()) {
            user.setLastName(request.getLastName());
        }

        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }

        if (request.getIsActive() != null) {
            user.setIsActive(request.getIsActive());
        }

        user = userRepository.save(user);
        return userMapper.toResponse(user);
    }

    @Transactional
    public void deleteUser(Integer id) {
        EntityNotFoundExceptionHelper.existsOrThrow(userRepository, id, "User");
        userRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsersByRole(String roleName) {
        return userRepository.findByRoleName(roleName).stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }
}

