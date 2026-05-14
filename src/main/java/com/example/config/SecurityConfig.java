package com.example.config;

import com.example.ui.view.LoginView;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static com.vaadin.flow.spring.security.VaadinSecurityConfigurer.vaadin;

@EnableWebSecurity
@Configuration
public class SecurityConfig {


    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> {
            auth.requestMatchers(HttpMethod.GET, "/styles.css").permitAll();
            auth.requestMatchers(HttpMethod.GET, "/images/*.png").permitAll();
        });
        http.with(vaadin(), vaadin -> vaadin.loginView(LoginView.class));
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails dev = User.builder()
                .username("dev")
                .password("{bcrypt}dev")
                .roles("USER")
                .build();

        UserDetails qa = User.builder()
                .username("qa")
                .password("{bcrypt}qa")
                .roles("USER")
                .build();

        UserDetails manager = User.builder()
                .username("manager")
                .password("{bcrypt}manager")
                .roles("USER", "ADMIN")
                .build();

        return new InMemoryUserDetailsManager(dev, qa, manager);
    }


}
