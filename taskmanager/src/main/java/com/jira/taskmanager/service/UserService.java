package com.jira.taskmanager.service;

import com.jira.taskmanager.dto.UserCreateDTO;
import com.jira.taskmanager.dto.UserDTO;

import java.util.List;

public interface UserService {
    UserDTO createUser(UserCreateDTO userCreateDTO);
    UserDTO updateUser(Long id, UserCreateDTO userCreateDTO);
    UserDTO getUserById(Long id);
    List<UserDTO> getAllUsers();
}
