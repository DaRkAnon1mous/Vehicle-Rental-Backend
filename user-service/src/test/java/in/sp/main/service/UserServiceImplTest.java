package in.sp.main.service;

import in.sp.main.dto.UserDTO;
import in.sp.main.model.Role;
import in.sp.main.model.User;
import in.sp.main.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class UserServiceImplTest {

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegisterUser_NewUser() {
        UserDTO dto = new UserDTO();
        dto.setName("Test User");
        dto.setEmail("test@example.com");
        dto.setPassword("password");
        dto.setRenter(false);

        when(userRepository.findByEmail(dto.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(dto.getPassword())).thenReturn("encodedPassword");

        String result = userService.registerUser(dto);

        assertEquals("User registered successfully", result);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testRegisterUser_ExistingEmail() {
        UserDTO dto = new UserDTO();
        dto.setName("Test User");
        dto.setEmail("test@example.com");
        dto.setPassword("password");
        dto.setRenter(false);

        when(userRepository.findByEmail(dto.getEmail())).thenReturn(Optional.of(new User()));

        String result = userService.registerUser(dto);

        assertEquals("Email already registered", result);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testGetUserProfile_Found() {
        User user = new User();
        user.setName("Test");
        user.setEmail("test@example.com");
        user.setRenter(false);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        UserDTO dto = userService.getUserProfile("test@example.com");

        assertNotNull(dto);
        assertEquals("Test", dto.getName());
        assertFalse(dto.isRenter());
    }

    @Test
    void testGetUserProfile_NotFound() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());
        assertNull(userService.getUserProfile("missing@example.com"));
    }

    @Test
    void testGetAllUsers() {
        User user = new User();
        user.setName("Test");
        user.setEmail("test@example.com");
        user.setRenter(false);

        when(userRepository.findAll()).thenReturn(List.of(user));

        List<UserDTO> users = userService.getAllUsers();

        assertEquals(1, users.size());
        assertEquals("Test", users.get(0).getName());
    }

    @Test
    void testGetUserById_Found() {
        User user = new User();
        user.setName("Test");
        user.setEmail("test@example.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserDTO dto = userService.getUserById(1L);
        assertNotNull(dto);
        assertEquals("test@example.com", dto.getEmail());
    }

    @Test
    void testGetUserById_NotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertNull(userService.getUserById(1L));
    }

    @Test
    void testUpdateUser_Success() {
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setEmail("old@example.com");
        existingUser.setPassword("oldPass");

        UserDTO updatedDTO = new UserDTO();
        updatedDTO.setName("New Name");
        updatedDTO.setEmail("new@example.com");
        updatedDTO.setPassword("newPass");
        updatedDTO.setRenter(false);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.encode("newPass")).thenReturn("encodedPass");

        String result = userService.updateUser(1L, updatedDTO);

        assertEquals("User updated successfully", result);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testUpdateUser_NotFound() {
        UserDTO dto = new UserDTO();
        dto.setName("Name");
        dto.setEmail("email@example.com");
        dto.setPassword("pass");
        dto.setRenter(false);

        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        String result = userService.updateUser(2L, dto);
        assertEquals("User not found", result);
    }

    @Test
    void testDeleteUser_Exists() {
        when(userRepository.existsById(1L)).thenReturn(true);
        String result = userService.deleteUser(1L);
        assertEquals("User deleted successfully", result);
        verify(userRepository).deleteById(1L);
    }

    @Test
    void testDeleteUser_NotExists() {
        when(userRepository.existsById(2L)).thenReturn(false);
        String result = userService.deleteUser(2L);
        assertEquals("User not found", result);
    }

    @Test
    void testExistsByEmail() {
        when(userRepository.existsByEmail("email@example.com")).thenReturn(true);
        assertTrue(userService.existsByEmail("email@example.com"));
    }

    @Test
    void testSaveUser() {
        UserDTO dto = new UserDTO();
        dto.setName("Admin");
        dto.setEmail("admin@example.com");
        dto.setPassword("encodedPass");
        dto.setRenter(false);
        dto.setRole(Role.ADMIN);

        userService.saveUser(dto);

        verify(userRepository, times(1)).save(any(User.class));
    }
}

    
  