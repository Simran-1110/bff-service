package com.nuclei.bff.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserView {
  private String userId;
  private String fullName;
  private String email;
  private String phone;
  private String gender; // MALE/FEMALE/OTHER
  private String role;   // USER/ADMIN/SUPER_ADMIN
  private String password; // Only for registration
}
