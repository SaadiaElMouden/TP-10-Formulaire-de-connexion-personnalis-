package ma.fst.demo.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public UserDetailsService userDetailsService(){
        UserDetails admin = User.withUsername("admin")
                .password("{noop}1234")
                .roles("ADMIN")
                .build();

        UserDetails user = User.withUsername("user")
                .password("{noop}1111")
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth //éfinit les règles d’accès
                        .requestMatchers("/login", "/css/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")
                        .anyRequest().authenticated()

                )
                .formLogin(form -> form // configure la page de login
                        .loginPage("/login")
                        .loginProcessingUrl("/authenticate") // URL pour traiter les données de login
                        .defaultSuccessUrl("/home", true) // URL de redirection après un login réussi
                        .failureUrl("/login?error=true") // URL de redirection après un login échoué
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout") // URL pour déclencher la déconnexion
                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll()
                );
        return http.build();

    }

}
