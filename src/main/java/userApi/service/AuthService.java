package userApi.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import userApi.dto.LoginRequest;
import userApi.dto.RegisterRequest;
import userApi.dto.UserResponse;
import userApi.exception.BadCredentialsException;
import userApi.exception.EmailAlreadyExistsException;
import userApi.model.User;
import userApi.repository.UserRepository;
import userApi.security.JwtUtil;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail()) ) {
            throw new EmailAlreadyExistsException("un utilisateur");
        }

        User user = new User();

        user.setNom(request.getNom());
        user.setEmail(request.getEmail());
        user.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getNom(),
                savedUser.getEmail(),
                savedUser.getDateCreation()
        );
    }

    public String login(LoginRequest request) {
        // 1. Vérifier si l'utilisateur existe
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Email ou mot de passe incorrect"));

        // 2. Vérifier le mot de passe avec BCrypt
        if (!passwordEncoder.matches(request.getMotDePasse(), user.getMotDePasse())) {
            throw new BadCredentialsException("Email ou mot de passe incorrect");
        }

        // 3. Générer et retourner le token JWT
        return jwtUtil.generateToken(user.getEmail());
    }

}
