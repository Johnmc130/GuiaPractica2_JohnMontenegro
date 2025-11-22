package Mi_Banco.autenticacion.controller;

import Mi_Banco.autenticacion.dto.UserResponseDTO;
import Mi_Banco.autenticacion.model.ChallengeRequest;
import Mi_Banco.autenticacion.model.LoginRequest;
import Mi_Banco.autenticacion.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<UserResponseDTO> login(@Valid @RequestBody LoginRequest loginRequest) {
        UserResponseDTO user = userService.login(loginRequest);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/users/{userId}/challenge")
    public ResponseEntity<UserResponseDTO> getChallenge(@PathVariable Long userId) {
        UserResponseDTO user = userService.getChallenge(userId);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/users/{userId}/verify-challenge")
    public ResponseEntity<Map<String, Boolean>> verifyChallenge(
            @PathVariable Long userId, 
            @Valid @RequestBody ChallengeRequest challengeRequest) {
        boolean isValid = userService.verifyChallenge(userId, challengeRequest);
        Map<String, Boolean> response = new HashMap<>();
        response.put("valid", isValid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users/{userId}/account")
    public ResponseEntity<UserResponseDTO> getAccount(@PathVariable Long userId) {
        UserResponseDTO user = userService.getAccount(userId);
        return ResponseEntity.ok(user);
    }
}