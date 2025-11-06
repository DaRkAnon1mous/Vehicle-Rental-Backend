package in.auth.main.service;

import in.auth.main.dto.UserDTO;
import in.auth.main.entity.User;

public interface  UserService {
    User registerUser(UserDTO userDTO);
    User findUserByEmail(String email);
    boolean existsByEmail(String email);
}
