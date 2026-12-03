package com.example.parking.mapper;

import com.example.parking.dto.request.UserRequestDTO;
import com.example.parking.dto.response.UserResponseDTO;
import com.example.parking.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserRequestDTO dto) {
        if (dto == null) return null;
        User user = new User();
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRole(dto.getRole());
        user.setPassword(dto.getPassword());
        return user;
    }

    public UserResponseDTO toResponseDTO(User entity) {
        if (entity == null) return null;
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(entity.getId());
        dto.setFullName(entity.getFullName());
        dto.setEmail(entity.getEmail());
        dto.setPhone(entity.getPhone());
        dto.setRole(entity.getRole());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setVehicleCount(entity.getVehicles() != null ? entity.getVehicles().size() : 0);
        return dto;
    }
}
