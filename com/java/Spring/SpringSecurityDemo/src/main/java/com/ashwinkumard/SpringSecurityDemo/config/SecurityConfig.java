package com.ashwinkumard.SpringSecurityDemo.config;

import com.ashwinkumard.SpringSecurityDemo.filter.JwtFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/*


In Java web apps, Cross-Site Request Forgery (CSRF) protection is handled mostly by your web framework—most commonly Spring Security, which turns CSRF tokens on by default for state-changing HTTP methods (POST, PUT, DELETE, PATCH). See the Spring Security CSRF Reference for full details on configuration and token handling.

How CSRF Happens

• A user is logged into a site, and their browser automatically sends session cookies (or cookie-stored tokens) with requests to that domain.
• A malicious site tricks the user's browser into sending an unwanted state-changing request (like changing a password or transferring money) to your Java backend.
• Because a cross-site page can't read secret CSRF tokens placed in forms or custom headers (via Same-Origin Policy), requiring a matching token blocks forged requests.

Common Java Approaches

• Spring Security (Forms / MVC): Uses CsrfFilter and HttpSessionCsrfTokenRepository by default. HTML forms include a hidden CSRF token field automatically when using Thymeleaf or Spring form tags, and Spring Security 6 uses deferred loading and BREACH-resistant token handling.
• Spring Security with SPAs: You can configure CookieCsrfTokenRepository (e.g., for XSRF-TOKEN) and SPA token request handling so frontend clients can read the cookie and send the token in a header. Check out this Java CSRF Attack and Defense Guide for practical Spring configuration patterns.
• JSF / Other Frameworks: Frameworks like JSF have built-in view-state and protected-view mechanisms, and multiple users on StackOverflow recommend using built-in framework CSRF defenses rather than rolling your own when a framework provides them.
• Plain Servlets: If you aren't using a framework with built-in CSRF support, you generate a random per-session token, store it on the server/session, include it in forms or headers, and validate it on state-changing requests.

When Do You Disable CSRF?

• Only disable CSRF if your app is not relying on browser-sent credentials like cookies/sessions for authentication—for example, stateless APIs using explicit Authorization: Bearer headers (not stored in cookies). If you store JWTs or session IDs in cookies, CSRF protection still matters.

 */

@Configuration // This is configuration file to spring, spring knows that this is configuration class, to search for configuration here.
@EnableWebSecurity // don't go for default flow, go with the flow defined here. go with this configuration
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // below code disables to get CSRF token (http://localhost:8080/csrf-token )

//        http.csrf(customizer -> customizer.disable());
//        http.authorizeHttpRequests(request -> request.anyRequest().authenticated());
//
//        // http.formLogin(Customizer.withDefaults()); // This will work on Browser it shows login screen
//        http.httpBasic(Customizer.withDefaults()); // for REST API Access it will login with Auth parameters in REST client like Bruno, Postman
//        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)); // on browser it will ask login crednetials everytime.

//        Customizer<CsrfConfigurer<HttpSecurity>> custCsrf = new Customizer<CsrfConfigurer<HttpSecurity>>() {
//            @Override
//            public void customize(CsrfConfigurer<HttpSecurity> httpSecurityCsrfConfigurer) {
//                httpSecurityCsrfConfigurer.disable();
//            }
//        };


        // http.csrf(customizer -> customizer.disable());


//        return http.csrf(AbstractHttpConfigurer::disable)
//                .authorizeHttpRequests(request -> request.anyRequest().authenticated())
//                .httpBasic(Customizer.withDefaults())
//                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .build();


        //skip security for login, register, skip it because at the before register and before login, user was not logged in. we needed after login.
        return http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(request ->
                        request
                                .requestMatchers("/register", "/login")
                                .permitAll()
                                .anyRequest()
                                .authenticated()
                )
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    // we can customize username and pwssword here by hardcoding default one, this is not good practice.
//    @Bean
//    public UserDetailsService userDetailsService() {
//        UserDetails kiran = User
//                .withDefaultPasswordEncoder()
//                .username("Kiran")
//                .password(("k@123"))
//                .roles("USER")
//                .build();
//
//        UserDetails harsh = User
//                .withDefaultPasswordEncoder()
//                .username("Harsh")
//                .password("h@123")
//                .roles("ADMIN")
//                .build();
//
//        return new InMemoryUserDetailsManager(kiran, harsh);
//    }

    @Autowired
    private UserDetailsService userDetailsService;

    @Bean
    public AuthenticationProvider authenticationProvider(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception{
        return config.getAuthenticationManager();
    }
}



// We are bypassing security
/*
@Configuration // This is configuration file to spring, spring knows that this is configuration class, to search for configuration here.
@EnableWebSecurity // don't go for default flow, go with the flow defined here. go with this configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        return http.build();
    }
}
 */
