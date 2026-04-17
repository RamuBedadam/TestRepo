package com.example.demo1;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(description = "User Data Transfer Object for API requests")
public class UserDTO {

    @NotBlank(message = "Name is required")
    @Schema(
            description = "User's full name",
            example = "Ramu Bedadam",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Schema(
            description = "User's email address",
            example = "ramu@example.com",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String email;

    @NotBlank(message = "Phone is required")
    @Schema(
            description = "User's phone number",
            example = "9876543210",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String phone;
}