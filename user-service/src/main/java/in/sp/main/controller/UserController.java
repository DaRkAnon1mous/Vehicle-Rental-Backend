package in.sp.main.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import in.sp.main.dto.UserDTO;
import in.sp.main.model.Role;
import in.sp.main.model.User;
import in.sp.main.service.UserService;
import jakarta.annotation.PostConstruct;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    

    // Public guest endpoint
    @GetMapping("/guest")
    public String guestTest() {
        return "Hello Guest! Public access allowed here.";
    }

    // Accessible by USER, RENTER, ADMIN
    @PreAuthorize("hasAnyAuthority('USER','RENTER','ADMIN')")
    @GetMapping("/profile")
    public ResponseEntity<?> getUserProfile(@RequestParam String email) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String authenticatedEmail = authentication.getName(); // email from JWT
        boolean isAdmin = authentication.getAuthorities().stream()
                              .anyMatch(a -> a.getAuthority().equals("ADMIN"));

        if (!isAdmin && !authenticatedEmail.equals(email)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: you can only access your own profile.");
        }

        UserDTO userDTO = userService.getUserProfile(email);
        if (userDTO == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        return ResponseEntity.ok(userDTO);
    }
    // Open for all
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody UserDTO userDTO) {
    	if (userDTO.getRole() == Role.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You cannot register as ADMIN directly.");
        }
        String result = userService.registerUser(userDTO);
        return ResponseEntity.ok(result);
    }

    // ADMIN ONLY: Get all users
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/admin/all")
    public List<UserDTO> getAllUsers() {
        return userService.getAllUsers();
    }

    // ADMIN ONLY: Get user by ID
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/admin/{id}")
    public UserDTO getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    // ADMIN ONLY: Update user
    @PreAuthorize("hasAnyAuthority('USER', 'RENTER', 'ADMIN')")
    @PutMapping("/update/{id}")
    public ResponseEntity<String> updateUser(@PathVariable Long id, @RequestBody UserDTO userDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String emailFromToken = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                             .anyMatch(auth -> auth.getAuthority().equals("ADMIN"));

        // Get user ID from token email
        UserDTO loggedInUser = userService.getUserProfile(emailFromToken);
        if (loggedInUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid user");
        }

        // Non-admin trying to update someone else's profile
        if (!isAdmin && !userService.getUserById(id).getEmail().equals(emailFromToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                 .body("Access denied: you can only update your own profile.");
        }

        String result = userService.updateUser(id, userDTO);
        return ResponseEntity.ok(result);
    }

    // ADMIN ONLY: Delete user
    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        String result = userService.deleteUser(id);
        return ResponseEntity.ok(result);
    }
    
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/admin/create")
    public ResponseEntity<String> createAdmin(@RequestBody UserDTO userDTO) {
        if (userService.existsByEmail(userDTO.getEmail())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Admin already exists.");
        }

        userDTO.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        userDTO.setRole(Role.ADMIN);

        userService.saveUser(userDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body("Admin created successfully.");
    }
    
//    @GetMapping("/internal/{id}")
//    public ResponseEntity<UserDTO> getUserByIdInternal(
//        @PathVariable Long id,
//        @RequestHeader("X-Internal-Secret") String secret
//    ) {
//        if (!internalSecret.equals(secret)) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
//        }
//        UserDTO user = userService.getUserById(id);
//        return ResponseEntity.ok(user);
//    }
//    @PostConstruct
//    public void logSecret() {
//        System.out.println("User Service internalSecret: [" + internalSecret + "]");
//    }
    
//    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//    System.out.println("User Authorities: " + auth.getAuthorities());


}
