
package com.tours.Config;

import com.tours.Entities.Users;
import com.tours.Repo.UserRepo;
import com.tours.Service.JwtService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.UUID;

@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepo userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();

        String email = oauth2User.getAttribute("email");
        String extractedName = oauth2User.getAttribute("name");

        if (email == null || email.isBlank()) {
            throw new ServletException("Google account did not provide an email address");
        }

        // Use email as a fallback if Google does not provide a name
        final String name = (extractedName == null || extractedName.isBlank())
                ? email.substring(0, email.indexOf("@"))
                : extractedName;

        // Find existing user or create a new user
        Users user = userRepository.findByEmail(email)
                .orElseGet(() -> {
                    Users newUser = new Users();

                    newUser.setEmail(email);
                    newUser.setName(name);
                    newUser.setRole("ROLE_CUSTOMER");
                    newUser.setEnabled(true);

                    // Generate a random password for Google-only registration
                    String randomPassword = UUID.randomUUID().toString();
                    newUser.setPassword(passwordEncoder.encode(randomPassword));

                    return userRepository.save(newUser);
                });

        // Generate JWT token
        String token = jwtService.generateToken(user.getEmail());

        // Redirect to React frontend
        String redirectUrl = "https://travora-jet.vercel.app/authSuccess";

        String finalRedirectUrl = UriComponentsBuilder
                .fromUriString(redirectUrl)
                .queryParam("token", token)
                .build()
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, finalRedirectUrl);
    }
}
