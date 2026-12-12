package com.ved.librarymanagementsystem;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.*;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfig {
    private static final long WINDOW = 15 * 60 * 1000;
    // failed sign-ins per IP address: {count, time of first failure}
    private final Map<String, long[]> failures = new ConcurrentHashMap<>();

    @Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService accounts(UserRepo repo, PasswordEncoder encoder,
                                      @Value("${ADMIN_PASSWORD:}") String adminPassword) {
        if (adminPassword.length() < 12)
            throw new IllegalStateException("Set ADMIN_PASSWORD to at least 12 characters.");
        String adminHash = encoder.encode(adminPassword);
        return name -> {
            if (name.equals("admin"))
                return org.springframework.security.core.userdetails.User.withUsername(name)
                        .password(adminHash).roles("LIBRARIAN").build();
            return repo.findById(name).filter(u -> u.getPasswordHash() != null)
                    .map(u -> org.springframework.security.core.userdetails.User.withUsername(name)
                            .password(u.getPasswordHash()).roles("MEMBER").build())
                    .orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
        };
    }

    @Bean SecurityFilterChain chain(HttpSecurity http) throws Exception {
        OncePerRequestFilter limiter = new OncePerRequestFilter() {
            @Override protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain next)
                    throws ServletException, IOException {
                if (req.getMethod().equals("POST") && req.getServletPath().equals("/login")) {
                    failures.values().removeIf(f -> System.currentTimeMillis() - f[1] > WINDOW);
                    long[] f = failures.get(req.getRemoteAddr());
                    if (f != null && f[0] >= 5) { res.sendError(429, "Too many attempts. Try again in 15 minutes."); return; }
                }
                if (req.getMethod().equals("POST") && req.getServletPath().equals("/api/register")) {
                    failures.values().removeIf(f -> System.currentTimeMillis() - f[1] > WINDOW);
                    long[] f = failures.computeIfAbsent("r:" + req.getRemoteAddr(), k -> new long[]{0, System.currentTimeMillis()});
                    if (++f[0] > 10) { res.sendError(429, "Too many registrations. Try again in 15 minutes."); return; }
                }
                next.doFilter(req, res);
            }
        };
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/error", "/login.html", "/api/csrf").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/register").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/me", "/api/items").authenticated()
                .requestMatchers("/api/my/**").hasRole("MEMBER")
                .requestMatchers("/api/**").hasRole("LIBRARIAN")
                .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login.html").loginProcessingUrl("/login").permitAll().failureHandler((req, res, ex) -> {
                failures.computeIfAbsent(req.getRemoteAddr(), k -> new long[]{0, System.currentTimeMillis()})[0]++;
                res.sendRedirect("/login.html?error");
            }))
            .logout(l -> l.logoutSuccessUrl("/login.html?logout").permitAll())
            .csrf(c -> c.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                    .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .addFilterBefore(limiter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
