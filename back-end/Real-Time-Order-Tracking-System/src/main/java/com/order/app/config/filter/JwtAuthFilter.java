package com.order.app.config.filter;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.order.app.utils.JwtTokenUtils;

import io.jsonwebtoken.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

  	  private final JwtTokenUtils jwtUtil;
	    private final UserDetailsService userDetailsService;

	    public JwtAuthFilter(JwtTokenUtils jwtUtil, UserDetailsService userDetailsService){
	        this.jwtUtil = jwtUtil;
	        this.userDetailsService = userDetailsService;
	    }

	    @Override
	    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
	            throws ServletException, IOException, java.io.IOException {
	        String authHeader = request.getHeader("Authorization");
	        String authHeader1 = request.getHeader("authorization");
	        String token = null;
	        String username = null;
//	        System.out.println("authHearder -> " + authHeader);
//          System.out.println("authHearder1 -> " + authHeader1);
	        if (authHeader != null && authHeader.startsWith("Bearer ")) {
	            token = authHeader.substring(7);
	            username = jwtUtil.getUsernameFromToken(token);
//	            System.out.println("token -> " + token);
//	            System.out.println("username -> "+username);
	        }

	        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
	            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
//	            System.out.println("userdetails -> "+userDetails);
	            if (jwtUtil.validateToken(token)) {
	                UsernamePasswordAuthenticationToken authToken =
	                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
//	                System.out.println("auth token 1-> " + authToken);
	                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//	                System.out.println("auth token 2-> " + authToken);
	                SecurityContextHolder.getContext().setAuthentication(authToken);
//	                System.out.println("auth token 3-> " + authToken);
	            }
	        }

	        filterChain.doFilter(request, response);
	    }
}
