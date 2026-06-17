package pe.edu.inicial.ai.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pe.edu.inicial.ai.dto.AuthDtos.LoginResponse;
import pe.edu.inicial.ai.repository.TeacherUserRepository;

@Service
public class AuthService {
    private final TeacherUserRepository teacherUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String demoToken;

    public AuthService(TeacherUserRepository teacherUserRepository,
                       PasswordEncoder passwordEncoder,
                       @Value("${app.security.demo-token}") String demoToken) {
        this.teacherUserRepository = teacherUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoToken = demoToken;
    }

    public LoginResponse login(String email, String password) {
        var user = teacherUserRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario o clave incorrectos"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Usuario o clave incorrectos");
        }

        return new LoginResponse(demoToken, "Bearer", user.getFullName(), user.getEmail());
    }
}
