package in.sp.main.service;

import java.util.List;

import in.sp.main.dto.UserDTO;

public interface UserService {
    String registerUser(UserDTO userDTO);

    UserDTO getUserProfile(String email);

    // Admin operations
    List<UserDTO> getAllUsers();

    UserDTO getUserById(Long id);

    String updateUser(Long id, UserDTO userDTO);

    String deleteUser(Long id);
    
    boolean existsByEmail(String email);
    
    void saveUser(UserDTO userDTO);
}
