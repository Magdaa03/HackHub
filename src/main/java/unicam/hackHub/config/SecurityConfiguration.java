package unicam.hackHub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import unicam.hackHub.repositories.UtenteRepository;
import unicam.hackHub.infrastructure.security.JwtAuthenticationFilter;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import unicam.hackHub.entities.staff.Organizzatore;
import unicam.hackHub.repositories.ProfiloStaffRepository;

@Configuration
public class SecurityConfiguration {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            ProfiloStaffRepository profiloStaffRepository) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/utenti/registrazione", "/api/utenti/accesso").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/gestore/**").hasRole("GESTORE")
                        .requestMatchers(HttpMethod.POST, "/api/hackathon")
                        .access((authentication, context) ->
                                new AuthorizationDecision(
                                        isOrganizzatore(authentication.get(), profiloStaffRepository)))
                        .requestMatchers(HttpMethod.POST, "/api/hackathon/*/mentori")
                        .access((authentication, context) ->
                               new AuthorizationDecision(
                                       isOrganizzatore(authentication.get(), profiloStaffRepository)))                
                        .requestMatchers(HttpMethod.PUT, "/api/hackathon/*/avvio")
                        .access((authentication, context) ->
                                new AuthorizationDecision(
                                        isOrganizzatore(authentication.get(), profiloStaffRepository)))
                        .requestMatchers(HttpMethod.GET, "/api/hackathon/*/giudici-disponibili")
                        .access((authentication, context) ->
                                new AuthorizationDecision(
                                        isOrganizzatore(authentication.get(), profiloStaffRepository)))
                        .requestMatchers(HttpMethod.PUT, "/api/hackathon/*/giudice")
                        .access((authentication, context) ->
                                new AuthorizationDecision(
                                        isOrganizzatore(authentication.get(), profiloStaffRepository)))   
                        .requestMatchers(HttpMethod.GET, "/api/hackathon/*/team-partecipanti")
                        .authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/hackathon/*/vincitore")
                        .access((authentication, context) ->
                                new AuthorizationDecision(
                                        isOrganizzatore(authentication.get(), profiloStaffRepository)))
                        .requestMatchers(HttpMethod.PUT, "/api/hackathon/*/teams/*/squalifica")
                        .access((authentication, context) ->
                                new AuthorizationDecision(
                                        isOrganizzatore(authentication.get(), profiloStaffRepository)))
                        .requestMatchers(HttpMethod.POST, "/api/hackathon/*/teams/*/segnalazioni")
                        .authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/hackathon/*/premio")
                        .access((authentication, context) ->
                                new AuthorizationDecision(
                                        isOrganizzatore(authentication.get(), profiloStaffRepository)))
                        .requestMatchers(HttpMethod.GET, "/api/hackathon/assegnati", "/api/hackathon/*/sottomissioni")
                        .authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/hackathon/*/segnalazioni").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/hackathon", "/api/hackathon/**").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, exception) ->
                                response.sendError(401, "Autenticazione richiesta.")))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    UserDetailsService userDetailsService(UtenteRepository utenteRepository) {
        return email -> utenteRepository.findByEmail(email)
                .map(utente -> User.withUsername(utente.getEmail())
                        .password(utente.getPassword())
                        .roles(utente.getRuolo().name())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Utente non trovato."));
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilterRegistration(
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(jwtAuthenticationFilter);
        registration.setEnabled(false);
        return registration;
    }
    private static boolean isOrganizzatore(
            Authentication autenticazione,
            ProfiloStaffRepository profiloStaffRepository) {

        return autenticazione != null
                && autenticazione.isAuthenticated()
                && profiloStaffRepository.findAll().stream()
                .anyMatch(profilo ->
                        profilo instanceof Organizzatore
                                && profilo.getEmail()
                                .equalsIgnoreCase(autenticazione.getName()));
    }
}
