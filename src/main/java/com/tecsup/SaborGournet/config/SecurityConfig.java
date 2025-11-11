package com.tecsup.SaborGournet.config;

import com.tecsup.SaborGournet.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final UsuarioRepository usuarioRepository;

    public SecurityConfig(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/login").permitAll()
                .requestMatchers("/dashboard/mozo").hasAnyRole("ADMIN", "MOZO")
                .requestMatchers("/dashboard/admin").hasAnyRole("ADMIN", "MOZO")
                // Mesas: assign and liberar for ADMIN or MOZO (declare BEFORE generic /mesas/* rule)
                .requestMatchers(HttpMethod.GET, "/mesas/*/asignar").hasAnyRole("ADMIN", "MOZO")
                .requestMatchers(HttpMethod.POST, "/mesas/*/asignar").hasAnyRole("ADMIN", "MOZO")
                .requestMatchers(HttpMethod.POST, "/mesas/*/liberar").hasAnyRole("ADMIN", "MOZO")
                // Mesas: ADMIN only for create/edit
                .requestMatchers(HttpMethod.GET, "/mesas/nuevo").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/mesas").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/mesas/*/editar").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/mesas/*").hasRole("ADMIN")
                // Mesas list view
                .requestMatchers(HttpMethod.GET, "/mesas").hasAnyRole("ADMIN", "MOZO")
                // Clientes remain for ADMIN and MOZO
                .requestMatchers("/clientes/**").hasAnyRole("ADMIN", "MOZO")
                .requestMatchers("/usuarios/**", "/bitacora/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler((request, response, authentication) -> {
                    String role = authentication.getAuthorities().iterator().next().getAuthority();
                    if (role.equals("ROLE_MOZO")) {
                        response.sendRedirect("/dashboard/mozo");
                    } else if (role.equals("ROLE_ADMIN")) {
                        response.sendRedirect("/dashboard/admin");
                    } else {
                        response.sendRedirect("/");
                    }
                })
                .permitAll()
            )
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout").permitAll())
            .csrf(Customizer.withDefaults());
        http.authenticationProvider(authenticationProvider());
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> usuarioRepository.findByCorreo(username)
            .filter(u -> u.getEstado() == com.tecsup.SaborGournet.entity.Usuario.Estado.ACTIVO)
            .map(u -> {
                String role = "ROLE_" + u.getRol().name();
                UserDetails user = User.withUsername(u.getCorreo())
                        .password(u.getPassword())
                        .authorities(new SimpleGrantedAuthority(role))
                        .disabled(false)
                        .build();
                return user;
            })
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado o inactivo"));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
}
