package com.order.projects.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@Schema(description = "Login response DTO")
public class LoginResponse {
    @Schema(description = "The ID of the user")
    Long id;
    @Schema(description = "The username of the user")
    String username;
    @Schema(description = "The authentication token")
    String token;
}
