package com.jira.taskmanager.service.impl;

import com.jira.taskmanager.dto.UserCreateDTO;
import com.jira.taskmanager.dto.UserDTO;
import com.jira.taskmanager.entity.User;
import com.jira.taskmanager.exception.BusinessException;
import com.jira.taskmanager.exception.ResourceNotFoundException;
import com.jira.taskmanager.repository.UserRepository;
import com.jira.taskmanager.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDTO createUser(UserCreateDTO userCreateDTO) {
        logger.info("Creating a new user with email: {}", userCreateDTO.getEmail());
        
        if (userRepository.existsByEmail(userCreateDTO.getEmail())) {
            throw new BusinessException("Email '" + userCreateDTO.getEmail() + "' is already registered");
        }

        User user = new User(
                userCreateDTO.getName(),
                userCreateDTO.getEmail(),
                userCreateDTO.getRole()
        );

        User savedUser = userRepository.save(user);
        logger.info("Successfully created user with ID: {}", savedUser.getId());
        return convertToDTO(savedUser);
    }

    @Override
    public UserDTO updateUser(Long id, UserCreateDTO userCreateDTO) {
        logger.info("Updating user with ID: {}", id);
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        // Check email uniqueness if email is changed
        if (!user.getEmail().equalsIgnoreCase(userCreateDTO.getEmail()) 
                && userRepository.existsByEmail(userCreateDTO.getEmail())) {
            throw new BusinessException("Email '" + userCreateDTO.getEmail() + "' is already in use by another user");
        }

        user.setName(userCreateDTO.getName());
        user.setEmail(userCreateDTO.getEmail());
        user.setRole(userCreateDTO.getRole());

        User updatedUser = userRepository.save(user);
        logger.info("Successfully updated user with ID: {}", updatedUser.getId());
        return convertToDTO(updatedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserById(Long id) {
        logger.debug("Fetching user with ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        return convertToDTO(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        logger.debug("Fetching all users");
        return userRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private UserDTO convertToDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
