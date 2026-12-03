package com.opt_daw.tienda_informatica.security;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.opt_daw.tienda_informatica.dto.UsuarioDto;
import com.opt_daw.tienda_informatica.service.UsuarioActualService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class FirebaseTokenFilter extends OncePerRequestFilter {

    private final FirebaseAuth firebaseAuth;
    private final UsuarioActualService usuarioActualService;

    public FirebaseTokenFilter(FirebaseAuth firebaseAuth, UsuarioActualService usuarioActualService) {
        this.firebaseAuth = firebaseAuth;
        this.usuarioActualService = usuarioActualService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            try {
                FirebaseToken token = firebaseAuth.verifyIdToken(header.substring(7));

                // Lo lee UsuarioActualService
                request.setAttribute("firebaseToken", token);

                // Obtiene (o crea) el usuario para conocer su rol
                UsuarioDto usuario = usuarioActualService.obtenerUsuarioActual();

                var auth = new UsernamePasswordAuthenticationToken(
                        usuario,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name())));
                SecurityContextHolder.getContext().setAuthentication(auth);

            } catch (FirebaseAuthException | IllegalArgumentException e) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            } catch (RuntimeException e) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        }
        chain.doFilter(request, response);
    }
}