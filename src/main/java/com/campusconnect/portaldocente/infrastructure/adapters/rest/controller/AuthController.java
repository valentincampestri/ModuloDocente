/*package com.campusconnect.portaldocente.infrastructure.adapters.rest.controller;



import com.campusconnect.portaldocente.application.dto.RefreshRequest;
import com.campusconnect.portaldocente.application.dto.TeacherProfileDto;
import com.campusconnect.portaldocente.application.dto.UsuarioCreateDTO;
import com.campusconnect.portaldocente.domain.model.Usuario;
import com.campusconnect.portaldocente.infrastructure.dto.LoginRequest;
import com.campusconnect.portaldocente.infrastructure.dto.TokenResponse;
import com.campusconnect.portaldocente.infrastructure.jwt.JwtService;
import com.campusconnect.portaldocente.infrastructure.repository.jpa.DocenteRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final DocenteRepository usuarioRepo;
    private final PasswordEncoder encoder;

    public AuthController(AuthenticationManager authManager, JwtService jwtService,
                          DocenteRepository usuarioRepo, PasswordEncoder encoder) {
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.usuarioRepo = usuarioRepo;
        this.encoder = encoder;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest req) {
        Authentication authentication = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        Usuario u = usuarioRepo.findByEmail(req.email()).orElseThrow();
        String access = jwtService.generateAccessToken(
                u.getEmail(),
                Map.of("uid", u.getUserId(), "rol", u.getRolUsuario(), "nombre", u.getNombre())
        );
        String refresh = jwtService.generateRefreshToken(u.getEmail());

        return ResponseEntity.ok(new TokenResponse(access, refresh, "Bearer", jwtService.getAccessTtlSeconds()));
    }

    /*@PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshRequest req) {
        var jws = jwtService.parseRefresh(req.refreshToken());
        String username = jws.getPayload().getSubject();

        Usuario u = usuarioRepo.findByEmail(username).orElseThrow();
        String access = jwtService.generateAccessToken(
                u.getEmail(),
                Map.of("uid", u.getUserId(), "rol", u.getRolUsuario(), "nombre", u.getNombre())
        );
        String refresh = jwtService.generateRefreshToken(u.getEmail());

        return ResponseEntity.ok(new TokenResponse(access, refresh, "Bearer", jwtService.getAccessTtlSeconds()));
    }*/

   /* @GetMapping("/me")
    public ResponseEntity<TeacherProfileDto> me() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Usuario u = usuarioRepo.findByEmail(username).orElseThrow();
        return ResponseEntity.ok(new TeacherProfileDto(u.getUserId(), u.getEmail(), u.getNombre(), u.isActivo() ,u.getRolUsuario()));
    }

    // OPCIONAL: alta rápida de usuario (dev)
    @PostMapping("/signup")
    public ResponseEntity<UsuarioCreateDTO> signup(@RequestBody UsuarioCreateDTO req) {
        try {
            if (usuarioRepo.existsByEmail(req.email())) return ResponseEntity.badRequest().build();
            Usuario u = new Usuario();
            u.setNombre(req.nombre());
            u.setEmail(req.email());
            u.setPassword(encoder.encode(req.password()));
            u.setDni(req.dni());
            u.setRolUsuario(req.rol());
            usuarioRepo.save(u);
            return ResponseEntity.ok(new UsuarioCreateDTO(u.getUserId(),u.getNombre(), u.getEmail(), u.getPassword() , u.getDni() ,u.getRolUsuario()));
        }catch (Exception ex) {
            ex.printStackTrace(); // temporal
            return ResponseEntity.badRequest().build();
        }
    }
}*/
