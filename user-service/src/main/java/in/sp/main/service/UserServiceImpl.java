package in.sp.main.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import in.sp.main.dto.UserDTO;
import in.sp.main.exception.DuplicateResourceException;
import in.sp.main.exception.ResourceNotFoundException;
import in.sp.main.model.User;
import in.sp.main.model.Role;
import in.sp.main.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public String registerUser(UserDTO userDTO) {
        logger.info("Registering user with email: {}", userDTO.getEmail());

        if (userRepository.findByEmail(userDTO.getEmail()).isPresent()) {
            logger.warn("Registration failed - email already registered: {}", userDTO.getEmail());
            throw new DuplicateResourceException("Email already registered");
        }

        User user = new User();
        user.setName(userDTO.getName());
        user.setEmail(userDTO.getEmail());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setRenter(userDTO.isRenter());

        // For public registration, ignore role field and assign based on lender flag
        if (userDTO.getRole() == Role.ADMIN) {
            // Only allow if called from admin endpoint — (we trust admin endpoint calls)
            user.setRole(Role.ADMIN);
        } else {
            if (userDTO.isRenter()) {
                user.setRole(Role.RENTER);
            } else {
                user.setRole(Role.USER);
            }
        }

        userRepository.save(user);
        logger.info("User registered successfully: {}", userDTO.getEmail());
        return "User registered successfully";
    }


    @Override
    public UserDTO getUserProfile(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        return userOpt.map(this::mapUserToDTO).orElse(null);
    }

    // ADMIN ONLY: Get all users
    @Override
    public List<UserDTO> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream().map(this::mapUserToDTO).collect(Collectors.toList());
    }

    @Override
    public UserDTO getUserById(Long id) {
    	return userRepository.findById(id)
                .map(this::mapUserToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    // ADMIN ONLY: Update user
    @Override
    public String updateUser(Long id, UserDTO userDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        user.setName(userDTO.getName());
        user.setEmail(userDTO.getEmail());

        if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }

        user.setRenter(userDTO.isRenter());

        if (userDTO.getRole() != null) {
            user.setRole(userDTO.getRole());
        }

        userRepository.save(user);
        return "User updated successfully";
    }

    // ADMIN ONLY: Delete user
    @Override
    public String deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
        return "User deleted successfully";
    }

    private UserDTO mapUserToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setPassword(null); // Never expose password
        dto.setRenter(user.isRenter());
        dto.setRole(user.getRole());
        return dto;
    }


	@Override
	public boolean existsByEmail(String email) {
		return userRepository.existsByEmail(email);
	}


	@Override
	public void saveUser(UserDTO userDTO) {
		User user = new User();
	    user.setName(userDTO.getName());
	    user.setEmail(userDTO.getEmail());
	    user.setPassword(userDTO.getPassword()); // already encoded before calling
	    user.setRole(userDTO.getRole());

	    userRepository.save(user);
		
	}
}
