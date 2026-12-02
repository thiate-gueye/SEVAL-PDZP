package com.gestion.app.config;


import com.gestion.app.service.CustomAuthenticationSuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private final UserDetailsService userDetailsService;
    public SecurityConfig(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/", "/home", "/register", "/css/**", "/js/**", "/icon/**", "/webjars/**").permitAll()
                        // COMPOSANTES ET SOUS COMPOSANTES
                        .requestMatchers( "/params/sous-composantes/suppression/**", "/params/composantes/suppression/**")
                        .hasAuthority("COMPOSANTES_SUPPRIMER")
                        .requestMatchers(  "/params/composantes/modif/**")
                        .hasAuthority("COMPOSANTES_MODIFIER")
                        .requestMatchers( "/params/sous_composantes/add/**", "/params/composantes/ajout/**")
                        .hasAuthority("COMPOSANTES_AJOUTER")
                        .requestMatchers( "/params/api/composantes/**", "/params/composantes/**")
                        .hasAuthority("COMPOSANTES_CONSULTER")
                        // SECTEURS
                        .requestMatchers( "/params/secteurs/suppression/**")
                        .hasAuthority("SECTEURS_SUPPRIMER")
                        .requestMatchers(  "/params/secteurs/modif/**")
                        .hasAuthority("SECTEURS_MODIFIER")
                        .requestMatchers( "/params/secteurs/ajout/**")
                        .hasAuthority("SECTEURS_AJOUTER")
                        .requestMatchers( "/params/secteurs/**")
                        .hasAuthority("SECTEURS_CONSULTER")
                        // INDICATEURS
                        .requestMatchers( "/params/indicateurs/suppression/**")
                        .hasAuthority("INDICATEURS_SUPPRIMER")
                        .requestMatchers(  "/params/indicateurs/modif/**")
                        .hasAuthority("INDICATEURS_MODIFIER")
                        .requestMatchers( "/params/indicateurs/ajout/**")
                        .hasAuthority("INDICATEURS_AJOUTER")
                        .requestMatchers( "/params/api/suivis/save/**")
                        .hasAuthority("INDICATEURS_SUIVRE")
                        .requestMatchers( "/params/indicateurs/**", "/params/suivi-indicateurs/**", "/params/api/indicateurs/**")
                        .hasAuthority("INDICATEURS_CONSULTER")
                        // PRESTATAIRES
                        .requestMatchers( "/params/prestataires/suppression/**")
                        .hasAuthority("PRESTATAIRES_SUPPRIMER")
                        .requestMatchers(  "/params/prestataires/modif/**")
                        .hasAuthority("PRESTATAIRES_MODIFIER")
                        .requestMatchers( "/params/prestataires/ajout/**")
                        .hasAuthority("PRESTATAIRES_AJOUTER")
                        .requestMatchers( "/params/prestataires/**")
                        .hasAuthority("PRESTATAIRES_CONSULTER")
                        // STRATEGIES
                        .requestMatchers( "/activites/strategies/suppression/**")
                        .hasAuthority("STRATEGIES_SUPPRIMER")
                        .requestMatchers(  "/activites/strategies/modif/**", "/params/prestatairesList/**")
                        .hasAuthority("STRATEGIES_MODIFIER")
                        .requestMatchers( "/activites/strategies/ajout/**")
                        .hasAuthority("STRATEGIES_AJOUTER")
                        .requestMatchers( "/activites/strategies/**")
                        .hasAuthority("STRATEGIES_CONSULTER")
                        // PTBA
                        .requestMatchers( "/ptba/taches/suppression/**", "/ptba/suppression/**")
                        .hasAuthority("PTBA_SUPPRIMER")
                        .requestMatchers( "/ptba/approuve/**")
                        .hasAuthority("PTBA_APPROUVER")
                        .requestMatchers(  "/ptba/taches/modif/**", "/ptba/modif/**")
                        .hasAuthority("PTBA_MODIFIER")
                        .requestMatchers( "/ptba/taches/ajout/**", "/ptba/ajout/**")
                        .hasAuthority("PTBA_AJOUTER")
                        .requestMatchers( "/ptba/taches/suivi/**")
                        .hasAuthority("PTBA_SUIVRE")
                        .requestMatchers( "/ptba/**",  "/ptba/suivis/**")
                        .hasAuthority("PTBA_CONSULTER")
                        // MARCHES
                        .requestMatchers(  "/activites/marches/modif/**")
                        .hasAuthority("MARCHES_MODIFIER")
                        .requestMatchers( "/activites/marches/**")
                        .hasAuthority("MARCHES_CONSULTER")
                        // ATELIERS ET FORMATIONS
                        .requestMatchers("/formations/planning/suppression/**")
                        .hasAuthority("ATL_FORM_SUPPRIMER")
                        .requestMatchers("/formations/planning/modif/**")
                        .hasAuthority("ATL_FORM_MODIFIER")
                        .requestMatchers("/formations/planning/ajout/**")
                        .hasAuthority("ATL_FORM_AJOUTER")
                        .requestMatchers( "/formations/execution/suivis/**")
                        .hasAuthority("ATL_FORM_SUIVRE")
                        .requestMatchers("/formations/execution/**", "/formations/planning/**")
                        .hasAuthority("ATL_FORM_CONSULTER")
                        // MARCHES TRAVAUX
                        .requestMatchers("/marches/travaux/planning/suppression/**")
                        .hasAuthority("TRAVAUX_SUPPRIMER")
                        .requestMatchers("/marches/travaux/planning/modif/**")
                        .hasAuthority("TRAVAUX_MODIFIER")
                        .requestMatchers("/marches/travaux/planning/ajout/**")
                        .hasAuthority("TRAVAUX_AJOUTER")
                        .requestMatchers( "/marches/travaux/api/execution/ajout/**", "/marches/travaux/updateTaux/**","/marches/travaux/execution/suppression/**")
                        .hasAuthority("TRAVAUX_SUIVRE")
                        .requestMatchers("/marches/travaux/execution/**", "/marches/travaux/api/suivi-travaux/**", "/marches/travaux/suivi/**", "/marches/travaux/**")
                        .hasAuthority("TRAVAUX_CONSULTER")
                        // MARCHES FOURNITURES
                        .requestMatchers("/marches/fournitures/planning/suppression/**")
                        .hasAuthority("FOURNITURES_SUPPRIMER")
                        .requestMatchers("/marches/fournitures/planning/modif/**")
                        .hasAuthority("FOURNITURES_MODIFIER")
                        .requestMatchers("/marches/fournitures/planning/ajout/**")
                        .hasAuthority("FOURNITURES_AJOUTER")
                        .requestMatchers( "/marches/fournitures/execution/suivi/**")
                        .hasAuthority("FOURNITURES_SUIVRE")
                        .requestMatchers("/marches/fournitures/execution/**", "/marches/fournitures/planning/**")
                        .hasAuthority("FOURNITURES_CONSULTER")
                        // MARCHES CONSULTANCES
                        .requestMatchers("/marches/consultances/planning/suppression/**")
                        .hasAuthority("CONSULTANCES_SUPPRIMER")
                        .requestMatchers("/marches/consultances/planning/modif/**")
                        .hasAuthority("CONSULTANCES_MODIFIER")
                        .requestMatchers("/marches/consultances/planning/ajout/**")
                        .hasAuthority("CONSULTANCES_AJOUTER")
                        .requestMatchers( "/marches/consultances/execution/suivi/**")
                        .hasAuthority("CONSULTANCES_SUIVRE")
                        .requestMatchers("/marches/consultances/execution/**", "/marches/consultances/planning/**")
                        .hasAuthority("CONSULTANCES_CONSULTER")
                        // SECTORIEL
                        .requestMatchers( "/secteurs/associations/suppression/**")
                        .hasAuthority("SECTORIEL_SUPPRIMER")
                        .requestMatchers(  "/secteurs/associations/modif/**")
                        .hasAuthority("SECTORIEL_MODIFIER")
                        .requestMatchers( "/secteurs/associations/ajout/**")
                        .hasAuthority("SECTORIEL_AJOUTER")
                        .requestMatchers( "/associations/**", "/secteurs/api/**")
                        .hasAuthority("SECTORIEL_CONSULTER")
                        // UTILISATEURS
                        .requestMatchers( "/users/suppression/**")
                        .hasAuthority("UTILISATEURS_SUPPRIMER")
                        .requestMatchers(  "/users/modif/**")
                        .hasAuthority("UTILISATEURS_MODIFIER")
                        .requestMatchers( "/users/ajout/**")
                        .hasAuthority("UTILISATEURS_AJOUTER")
                        .requestMatchers( "/changestatus/**","/{userId}/permissions/{permission}/**")
                        .hasAuthority("UTILISATEURS_SUIVRE")
                        .requestMatchers( "/users/**", "/utilisateurs/**")
                        .hasAuthority("UTILISATEURS_CONSULTER")
                        .anyRequest().authenticated()
                )
                .exceptionHandling(exception -> exception
                    .accessDeniedPage("/403")
                )
                .formLogin(form -> form
                    .loginPage("/login")
                        .successHandler(new CustomAuthenticationSuccessHandler())
                        .permitAll()
                )
                .logout(logout -> logout
                    .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                    .logoutSuccessUrl("/login?logout")
                    .permitAll()
                );
        return http.build();
    }
}