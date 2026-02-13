package za.ac.university.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for registration operations
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistrationResponse {

    private Long registrationId;
    private String message;
    private boolean success;
    private boolean waitlisted;
    private String moduleCode;
    private String moduleName;
    private String status;
}
