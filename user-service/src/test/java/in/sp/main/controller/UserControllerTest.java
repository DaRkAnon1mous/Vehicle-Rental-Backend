package in.sp.main.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Collections;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import in.sp.main.JwtUtil.JwtUtil;
import in.sp.main.dto.UserDTO;
import in.sp.main.model.Role;
import in.sp.main.repository.UserRepository;
import in.sp.main.security.CustomUserDetailsService;
import in.sp.main.security.JwtRequestFilter;
import in.sp.main.service.UserService;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(in.sp.main.config.SecurityConfig.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private UserService userService;
    @MockBean private BCryptPasswordEncoder passwordEncoder;
    @MockBean private JwtUtil jwtUtil;
    @MockBean private UserRepository userRepository;
    @MockBean private JwtRequestFilter jwtRequestFilter;
    @MockBean private CustomUserDetailsService customUserDetailsService;

    private UserDTO userDTO;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        userDTO = new UserDTO();
        userDTO.setName("John Doe");
        userDTO.setEmail("john@example.com");
        userDTO.setPassword("password");
        userDTO.setRenter(false);
        userDTO.setRole(Role.USER);
    }

    @Test
    void guestTest_returnsHelloGuest() throws Exception {
        mockMvc.perform(get("/api/users/guest"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello Guest! Public access allowed here."));
    }

    // getUserProfile: Success for self
    @Test
    @WithMockUser(username = "john@example.com", authorities = {"USER"})
    void getUserProfile_Success() throws Exception {
        given(userService.getUserProfile("john@example.com")).willReturn(userDTO);

        mockMvc.perform(get("/api/users/profile").param("email", "john@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("john@example.com")));
    }

    // getUserProfile: Not found
    @Test
    @WithMockUser(username = "john@example.com", authorities = {"USER"})
    void getUserProfile_NotFound() throws Exception {
        given(userService.getUserProfile("john@example.com")).willReturn(null);

        mockMvc.perform(get("/api/users/profile").param("email", "john@example.com"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("User not found"));
    }

    // getUserProfile: Forbidden for non-admin accessing other's profile
    @Test
    @WithMockUser(username = "user2@example.com", authorities = {"USER"})
    void getUserProfile_ForbiddenForOtherUser() throws Exception {
        mockMvc.perform(get("/api/users/profile").param("email", "john@example.com"))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied: you can only access your own profile."));
    }

    // getUserProfile: Admin can access anyone's profile
    @Test
    @WithMockUser(username = "admin@example.com", authorities = {"ADMIN"})
    void getUserProfile_AdminCanAccessOtherProfile() throws Exception {
        given(userService.getUserProfile("john@example.com")).willReturn(userDTO);

        mockMvc.perform(get("/api/users/profile").param("email", "john@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("john@example.com")));
    }

    // registerUser: Success
    @Test
    void registerUser_success() throws Exception {
        given(userService.registerUser(any(UserDTO.class))).willReturn("User registered successfully");

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk())
                .andExpect(content().string("User registered successfully"));
    }

    // registerUser: Forbidden for ADMIN role
    @Test
    void registerUser_forbiddenAdminRole() throws Exception {
        userDTO.setRole(Role.ADMIN);

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("You cannot register as ADMIN directly."));
    }

    // getAllUsers: Success for admin
    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void getAllUsers_admin() throws Exception {
        given(userService.getAllUsers()).willReturn(Collections.singletonList(userDTO));

        mockMvc.perform(get("/api/users/admin/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email", is("john@example.com")));
    }

    // getUserById: Success for admin
    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void getUserById_admin() throws Exception {
        given(userService.getUserById(1L)).willReturn(userDTO);

        mockMvc.perform(get("/api/users/admin/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("john@example.com")));
    }

    // updateUser: Success for admin
    @Test
    @WithMockUser(username = "admin@example.com", authorities = {"ADMIN"})
    void updateUser_AdminSuccess() throws Exception {
        given(userService.getUserProfile("admin@example.com")).willReturn(userDTO);
        given(userService.getUserById(1L)).willReturn(userDTO);
        given(userService.updateUser(eq(1L), any(UserDTO.class))).willReturn("User updated successfully");

        mockMvc.perform(put("/api/users/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk())
                .andExpect(content().string("User updated successfully"));
    }

    // updateUser: Success for self
    @Test
    @WithMockUser(username = "john@example.com", authorities = {"USER"})
    void updateUser_SelfSuccess() throws Exception {
        given(userService.getUserProfile("john@example.com")).willReturn(userDTO);
        given(userService.getUserById(1L)).willReturn(userDTO);
        given(userService.updateUser(eq(1L), any(UserDTO.class))).willReturn("User updated successfully");

        mockMvc.perform(put("/api/users/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk())
                .andExpect(content().string("User updated successfully"));
    }

    // updateUser: Forbidden for other user
    @Test
    @WithMockUser(username = "user2@example.com", authorities = {"USER"})
    void updateUser_ForbiddenForOtherUser() throws Exception {
        UserDTO anotherUser = new UserDTO();
        anotherUser.setEmail("another@example.com");
        given(userService.getUserProfile("user2@example.com")).willReturn(userDTO);
        given(userService.getUserById(1L)).willReturn(anotherUser);

        mockMvc.perform(put("/api/users/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied: you can only update your own profile."));
    }

    // updateUser: Unauthorized (no user)
    @Test
    @WithMockUser(username = "ghost@example.com", authorities = {"USER"})
    void updateUser_UnauthorizedWhenNoUser() throws Exception {
        given(userService.getUserProfile("ghost@example.com")).willReturn(null);

        mockMvc.perform(put("/api/users/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid user"));
    }

    // deleteUser: Success for admin
    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void deleteUser_AdminSuccess() throws Exception {
        given(userService.deleteUser(1L)).willReturn("User deleted successfully");

        mockMvc.perform(delete("/api/users/admin/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("User deleted successfully"));
    }

    // createAdmin: Success
    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void createAdmin_Success() throws Exception {
        given(userService.existsByEmail(anyString())).willReturn(false);
        given(passwordEncoder.encode(anyString())).willReturn("encodedPassword");

        UserDTO newAdmin = new UserDTO();
        newAdmin.setEmail("admin2@example.com");
        newAdmin.setPassword("password");

        mockMvc.perform(post("/api/users/admin/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newAdmin)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Admin created successfully."));
    }

    // createAdmin: Admin already exists
    @Test
    @WithMockUser(authorities = {"ADMIN"})
    void createAdmin_AlreadyExists() throws Exception {
        given(userService.existsByEmail(anyString())).willReturn(true);

        UserDTO newAdmin = new UserDTO();
        newAdmin.setEmail("admin2@example.com");
        newAdmin.setPassword("password");

        mockMvc.perform(post("/api/users/admin/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newAdmin)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Admin already exists."));
    }

    // Edge case: updateUser for admin updating another user (should succeed)
    @Test
    @WithMockUser(username = "admin@example.com", authorities = {"ADMIN"})
    void updateUser_AdminUpdatesOtherUser() throws Exception {
        UserDTO otherUser = new UserDTO();
        otherUser.setEmail("someoneelse@example.com");
        given(userService.getUserProfile("admin@example.com")).willReturn(userDTO);
        given(userService.getUserById(2L)).willReturn(otherUser);
        given(userService.updateUser(eq(2L), any(UserDTO.class))).willReturn("User updated successfully");

        mockMvc.perform(put("/api/users/update/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk())
                .andExpect(content().string("User updated successfully"));
    }
}