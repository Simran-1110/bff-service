package com.nuclei.bff.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.nuclei.user.v1.messages.User;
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

  public static UserView from(User u) {
    UserView v = new UserView();
    v.setUserId(u.getUserId());
    v.setFullName(u.getFullName());
    v.setEmail(u.getEmail());
    v.setPhone(u.getPhone());
    v.setGender(u.getGender().name());
    v.setRole(u.getRole().name());
    return v;
  }
}
