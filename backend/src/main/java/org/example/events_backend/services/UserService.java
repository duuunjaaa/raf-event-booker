package org.example.events_backend.services;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import org.apache.commons.codec.digest.DigestUtils;
import org.example.events_backend.entities.User;
import org.example.events_backend.repositories.UserRepository;

import javax.inject.Inject;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

public class UserService {
    @Inject
    private UserRepository userRepository;

//    public int countUsers() {
//        return this.userRepository.countUsers();
//    }

    public String login(String email, String password) {
        String hashedPassword = DigestUtils.sha256Hex(password); // idk ovo je sa vezbi

        User user = this.userRepository.findUser(email);
        if (user == null || !user.getHashedPassword().equals(hashedPassword)
                || user.getActive() == false) {
            return null;
        }

        Date issuedAt = new Date();
        Date expiresAt = new Date(issuedAt.getTime() + 24*60*60*1000); // One day

        Algorithm algorithm = Algorithm.HMAC256("secret");

        // JWT-om mozete bezbedno poslati informacije na FE
        // Tako sto sve sto zelite da posaljete zapakujete u claims mapu
        return JWT.create()
                .withIssuedAt(issuedAt)
                .withExpiresAt(expiresAt)
                .withSubject(email)
                .withClaim("user_id", user.getId())
                .withClaim("role", user.getRole())
                .withClaim("first_name", user.getFirstName())
                .withClaim("last_name", user.getLastName())
                .withClaim("is_active", user.getActive())
                .sign(algorithm);
    }

    public String extractRole(String token) {
        Algorithm algorithm = Algorithm.HMAC256("secret");
        JWTVerifier verifier = JWT.require(algorithm)
                .build();
        DecodedJWT jwt = verifier.verify(token);
        return jwt.getClaim("role").asString();
    }

    public List<User> getAllUsers() throws SQLException {
        return this.userRepository.getAll();
    }

    public List<User> getUsersPaged(int page, int size){
        return this.userRepository.getAllUsersPaged(page, size);
    }

    public User insertUser(User user) throws SQLException {
        // 1. Validacija
        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }
        if (user.getFirstName() == null || user.getFirstName().isEmpty() ||
                user.getLastName() == null || user.getLastName().isEmpty()) {
            throw new IllegalArgumentException("First name and last name is required.");
        }
        if (user.getHashedPassword() == null || user.getHashedPassword().isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }
        if (userRepository.findUser(user.getEmail()) != null) {
            throw new IllegalArgumentException("User with this email already exists.");
        }

        // 2. Hash lozinke
        String hashed = DigestUtils.sha256Hex(user.getHashedPassword());
        user.setHashedPassword(hashed);

        // 3. Default vrednosti
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("EVENT_CREATOR"); // podrazumevano
        }
        // admin je uvek aktivan, event creator može biti deactivated od strane admina
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            user.setActive(true);
        }

        // 4. Ubacivanje u bazu
        return userRepository.insertUser(user);
    }

    public void editUser(User user) throws SQLException {
        userRepository.update(user);
    }

    public void activateDeactivateUser(int id, boolean active) throws SQLException {
        userRepository.setActive(id, active);
    }

    public boolean isAuthorized(String token){
        Algorithm algorithm = Algorithm.HMAC256("secret");
        JWTVerifier verifier = JWT.require(algorithm)
                .build();
        DecodedJWT jwt = verifier.verify(token);

        String email = jwt.getSubject();
//        jwt.getClaim("role").asString();

        User user = this.userRepository.findUser(email);

        if (user == null){
            return false;
        }

        return true;
    }

}
