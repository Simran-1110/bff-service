package com.nuclei.bff.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddAddressDto {
    
    @NotBlank(message = "User ID is required")
    private String userId;
    
    @NotNull(message = "Address is required")
    @Valid
    private AddressDto address;
}
