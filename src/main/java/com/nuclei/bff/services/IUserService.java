package com.nuclei.bff.services;

import com.nuclei.bff.dto.UserDto;
import com.nuclei.bff.dto.LoginResultDto;
import com.nuclei.bff.dto.AddressDto;
import java.util.List;

public interface IUserService {
  UserDto create(UserDto in);
  UserDto getById(String id);
  UserDto getByEmail(String email);
  UserDto update(String userId, UserDto in);
  boolean delete(String userId);
  List<UserDto> list(Integer page, Integer pageSize, String role);
  LoginResultDto login(String email, String password);
  AddressDto addAddressToUser(String userId, AddressDto address);
  List<AddressDto> listAddressesByUser(String userId);
}
