package com.nuclei.bff.ports;

import com.nuclei.bff.dto.UserView;
import com.nuclei.bff.dto.LoginResult;
import java.util.List;

public interface IUserService {
  UserView create(UserView in);
  UserView getById(String id);
  UserView getByEmail(String email);
  UserView update(String userId, UserView in);
  boolean delete(String userId);
  List<UserView> list(Integer page, Integer pageSize, String role);
  LoginResult login(String email, String password);
}
