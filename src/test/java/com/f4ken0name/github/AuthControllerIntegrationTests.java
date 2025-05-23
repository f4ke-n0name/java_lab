package com.f4ken0name.github;

import com.f4ken0name.github.dto.AuthRequest;
import com.f4ken0name.github.dto.PetDto;
import com.f4ken0name.github.dto.RegisterRequest;
import com.f4ken0name.github.models.Owner;
import com.f4ken0name.github.models.Role;
import com.f4ken0name.github.models.User;
import com.f4ken0name.github.repositories.OwnerRepository;
import com.f4ken0name.github.repositories.UserRepository;
import com.f4ken0name.github.services.JwtService;
import com.f4ken0name.github.utils.PetsColor;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AuthControllerIntegrationTests {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private OwnerRepository ownerRepository;
    private String authToken;
    @Autowired
    JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        Owner owner = new Owner();
        owner.setName("Test Owner");
        owner.setBirthday(new Date());
        Owner savedOwner = ownerRepository.save(owner);

        User user = new User();
        user.setUsername("testuser");
        user.setPassword("encodedpass");
        user.setOwner(owner);
        user.setRole(Role.ROLE_USER);
        savedOwner.setUser(user);
        userRepository.save(user);


        authToken = "Bearer " + jwtService.generateToken(user);
    }
    @Test
    void authenticate_ShouldReturnToken() throws Exception {
        User user = new User();
        user.setUsername("authuser");
        user.setRole(Role.ROLE_USER);
        user.setPassword(passwordEncoder.encode("authpass"));
        userRepository.save(user);

        AuthRequest request = new AuthRequest("authuser", "authpass");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }
    @Test
    void addPet_ShouldWorkWithValidToken() throws Exception {
        PetDto petDto = new PetDto(
                null, "Buddy", new Date(), "Labrador",
                PetsColor.BLACK, null, Set.of()
        );

        mockMvc.perform(post("/pets")
                        .header("Authorization", authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(petDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Buddy"))
                .andExpect(jsonPath("$.owner_id").exists());;
    }
    @Test
    void register_ShouldCreateUserAndOwner() throws Exception {
        RegisterRequest request = new RegisterRequest(
                "newuser",
                "password123",
                "New Owner",
                new Date()
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());

        User user = userRepository.findByUsername("newuser").orElseThrow();
        Owner owner = user.getOwner();

        assertNotNull(user);
        assertNotNull(owner);
        assertEquals("New Owner", owner.getName());
        assertEquals(Role.ROLE_USER, user.getRole());
    }

    @Test
    void register_ShouldFailWithDuplicateUsername() throws Exception {
        RegisterRequest request = new RegisterRequest(
                "testuser", // уже существует в setUp()
                "password123",
                "Duplicate Owner",
                new Date()
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void authenticate_ShouldFailWithWrongPassword() throws Exception {
        AuthRequest request = new AuthRequest("authuser", "wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void addPet_ShouldFailWithoutToken() throws Exception {
        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }


}
