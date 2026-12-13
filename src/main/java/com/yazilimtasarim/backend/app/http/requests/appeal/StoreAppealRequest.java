package com.yazilimtasarim.backend.app.http.requests.appeal;

import jakarta.validation.constraints.*;

public record StoreAppealRequest(@NotBlank @Size(max=1000) String aciklama) {}
