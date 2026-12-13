package com.yazilimtasarim.backend.app.http.requests.appeal;

import jakarta.validation.constraints.*;

public record DecisionRequest(@NotBlank @Size(max=1000) String karar) {}
