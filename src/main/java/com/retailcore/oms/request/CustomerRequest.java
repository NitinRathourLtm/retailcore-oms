package com.retailcore.oms.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(@NotBlank String firstName, @NotBlank String lastName, @NotBlank @Email String email, String phoneNumber, String address, boolean status) {}
