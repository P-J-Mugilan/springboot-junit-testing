package com.testing.controller;

import com.testing.service.UserService;
import com.testing.dto.APIResponse;
import com.testing.dto.UserDTO;
import com.testing.entity.User;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Create User
    @PostMapping
    public ResponseEntity<APIResponse<User>> createUser(@RequestBody UserDTO userDto) {
        try {
            User user = userService.registerUser(userDto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(APIResponse.success(HttpStatus.CREATED, "User created successfully", user));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(APIResponse.error(HttpStatus.CONFLICT, ex.getMessage()));
        }
    }

    // Get User by ID
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<User>> getUserById(@PathVariable Long id) {
        try {
            User user = userService.getById(id);
            return ResponseEntity.ok(APIResponse.success(HttpStatus.OK, "User found", user));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(APIResponse.error(HttpStatus.NOT_FOUND, ex.getMessage()));
        }
    }

    // Update User
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<User>> updateUserById(@PathVariable Long id, @RequestBody UserDTO userDto) {
        try {
            User user = userService.updateUser(id, userDto);
            return ResponseEntity.ok(APIResponse.success(HttpStatus.OK, "User updated successfully", user));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(APIResponse.error(HttpStatus.NOT_FOUND, ex.getMessage()));
        }
    }

    // Get All Users
    @GetMapping
    public ResponseEntity<APIResponse<List<User>>> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            return ResponseEntity.ok(APIResponse.success(HttpStatus.OK, "Users fetched successfully", users));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(APIResponse.error(HttpStatus.NOT_FOUND, ex.getMessage()));
        }
    }

    // Delete User
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Void>> deleteUserById(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(APIResponse.success(HttpStatus.NO_CONTENT, "User deleted successfully", null));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(APIResponse.error(HttpStatus.NOT_FOUND, ex.getMessage()));
        }
    }
}
