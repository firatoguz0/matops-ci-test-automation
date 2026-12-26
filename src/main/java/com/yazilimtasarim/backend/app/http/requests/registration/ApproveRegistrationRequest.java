package com.yazilimtasarim.backend.app.http.requests.registration;

import jakarta.validation.constraints.*;

public record ApproveRegistrationRequest(@NotNull @AssertTrue(message = "Onay için true gönderin.") Boolean onaylandi) {}
