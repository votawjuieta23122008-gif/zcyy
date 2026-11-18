package edu.campus.gongkao.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final JdbcTemplate jdbc;
    public JwtAuthenticationFilter(JwtService jwt, JdbcTemplate jdbc) { this.jwt=jwt; this.jdbc=jdbc; }
    @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain) throws ServletException,IOException {
        String h=req.getHeader("Authorization");if(h!=null&&h.startsWith("Bearer "))try{Claims c=jwt.parse(h.substring(7));var users=jdbc.queryForList("SELECT role,token_version FROM sys_user WHERE id=? AND email=? AND enabled=1",c.get("uid",Number.class).longValue(),c.getSubject());if(users.size()==1 && c.get("tv",Number.class)!=null && c.get("tv",Number.class).intValue()==((Number)users.get(0).get("token_version")).intValue()){String role=String.valueOf(users.get(0).get("role"));SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(c.getSubject(),null,List.of(new SimpleGrantedAuthority("ROLE_"+role))));}else SecurityContextHolder.clearContext();}catch(RuntimeException ex){SecurityContextHolder.clearContext();}
        chain.doFilter(req,res);
    }
}
