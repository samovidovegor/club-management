package com.club.management.dto.member;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MemberUpdateRequestDto(

        @NotBlank(message = "First name must not be blank")
        @Size(max = 100, message = "First name must not exced 100 characters")
        String firstName,

        @NotBlank(message = "Last name must not be blank")
        @Size(max = 100, message = "Last name must not exced 100 characters")
        String lastName,

        @Size(max = 100, message = "Middle name must not exced 100 characters")
        String middleName
) {
}
