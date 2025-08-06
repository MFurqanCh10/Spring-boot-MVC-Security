package com.furqan.crud_demo_inventory.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class DemoSecurityConfig {

    @Bean
    public InMemoryUserDetailsManager userDetailsManager() {

        UserDetails john = User.builder()
                .username("john")
                .password("{noop}furn123")
                .roles("EMPLOYEE")
                .build();

        UserDetails mary = User.builder()
                .username("mary")
                .password("{noop}furn123")
                .roles("EMPLOYEE", "MANAGER")
                .build();

        UserDetails susan = User.builder()
                .username("susan")
                .password("{noop}furn123")
                .roles("EMPLOYEE", "MANAGER", "ADMIN")
                .build();

        return new InMemoryUserDetailsManager(john, mary, susan);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(configurer ->
                        configurer
                                .requestMatchers("/products/showFormForAdd").hasRole("ADMIN")
                                .requestMatchers("/products/showFormForUpdate").hasAnyRole("MANAGER", "ADMIN")
                                .requestMatchers("/products/save").hasAnyRole("MANAGER", "ADMIN")
                                .requestMatchers("/products/delete").hasRole("ADMIN")
                                .requestMatchers("/products/import").hasRole("ADMIN")
                                .requestMatchers("/products/list").hasAnyRole("EMPLOYEE", "MANAGER", "ADMIN")

                                //  New role-based page mappings
                                .requestMatchers("/admin-role").hasRole("ADMIN")
                                .requestMatchers("/manager-role").hasAnyRole("MANAGER", "ADMIN")
                                .requestMatchers("/employ-role").hasAnyRole("EMPLOYEE", "MANAGER", "ADMIN")

                                .requestMatchers("/signup", "/verify", "/css/**", "/js/**").permitAll()

                                .anyRequest().authenticated()
                )
                .formLogin(form ->
                        form
                                .loginPage("/showMyLoginPage")
                                .loginProcessingUrl("/authenticateTheUser")
                                .defaultSuccessUrl("/", true)
                                .permitAll()
                )
                .logout(logout -> logout.permitAll());

        return http.build();
    }
}
