package com.example.demo1;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "APIs for managing users with Kafka integration")
public class UserController {

    private final UserService userService;

    /**
     * CREATE - Add a new user
     */
    @PostMapping
    @Operation(
            summary = "Create a new user",
            description = "Creates a new user in the database and publishes a CREATE event to Kafka"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201",
                    description = "User created successfully",
                    content = @Content(schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "400",
                    description = "Invalid input - validation failed"),
            @ApiResponse(responseCode = "500",
                    description = "Internal server error")
    })
    public ResponseEntity<User> create(
            @Valid @RequestBody
            @io.swagger.v3.oas.annotations.media.Schema(
                    example = "{\"name\":\"Ramu\",\"email\":\"ramu@example.com\",\"phone\":\"9876543210\"}"
            )
            UserDTO dto) {
        log.info("POST /api/v1/users - Creating user");
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(dto));
    }

    /**
     * READ - Get all users
     */
    @GetMapping
    @Operation(
            summary = "Get all users",
            description = "Retrieves all users from the database"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Users retrieved successfully",
                    content = @Content(schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "500",
                    description = "Internal server error")
    })
    public ResponseEntity<List<User>> getAll() {
        log.info("GET /api/v1/users - Fetching all users");
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /**
     * READ - Get user by ID
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Get user by ID",
            description = "Retrieves a specific user by their ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "User found",
                    content = @Content(schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "404",
                    description = "User not found"),
            @ApiResponse(responseCode = "500",
                    description = "Internal server error")
    })
    public ResponseEntity<User> getById(
            @Parameter(description = "User ID", example = "1", required = true)
            @PathVariable Long id) {
        log.info("GET /api/v1/users/{} - Fetching user", id);
        return ResponseEntity.ok(userService.getUser(id));
    }

    /**
     * UPDATE - Update user
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Update user",
            description = "Updates an existing user and publishes an UPDATE event to Kafka"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "User updated successfully",
                    content = @Content(schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "400",
                    description = "Invalid input"),
            @ApiResponse(responseCode = "404",
                    description = "User not found"),
            @ApiResponse(responseCode = "500",
                    description = "Internal server error")
    })
    public ResponseEntity<User> update(
            @Parameter(description = "User ID", example = "1", required = true)
            @PathVariable Long id,
            @Valid @RequestBody UserDTO dto) {
        log.info("PUT /api/v1/users/{} - Updating user", id);
        return ResponseEntity.ok(userService.updateUser(id, dto));
    }

    /**
     * DELETE - Delete user
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete user",
            description = "Deletes a user from the database and publishes a DELETE event to Kafka"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204",
                    description = "User deleted successfully"),
            @ApiResponse(responseCode = "404",
                    description = "User not found"),
            @ApiResponse(responseCode = "500",
                    description = "Internal server error")
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "User ID", example = "1", required = true)
            @PathVariable Long id) {
        log.info("DELETE /api/v1/users/{} - Deleting user", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}