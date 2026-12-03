package com.example.parking.service;

import com.example.parking.dto.request.UserRequestDTO;
import com.example.parking.dto.response.UserResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {

    UserResponseDTO createUser(UserRequestDTO requestDTO);

    UserResponseDTO getUserById(Long id);

    UserResponseDTO getUserByEmail(String email);

    List<UserResponseDTO> getAllUsersList();

    Page<UserResponseDTO> getAllUsers(Pageable pageable);
}
