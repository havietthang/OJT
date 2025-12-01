package com.lms.testorder.config;

import com.lms.testorder.dto.ValidateTokenResponse;
import com.lms.testorder.service.IamClient;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter implements Filter {

    private final IamClient iamClient;

    @Value("${iam.api.key}")
    private String apiKey;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;

        // cho phép public API
        String path = request.getRequestURI();
        if (path.startsWith("/api/public")) {
            chain.doFilter(req, res);
            return;
        }

        // lấy token
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            ((HttpServletResponse) res).setStatus(401);
            return;
        }

        String jwt = auth.substring(7);

        // gọi IAM
        ValidateTokenResponse validation = iamClient.validateToken(jwt, apiKey);



        if (validation == null || !validation.isValid()) {
            ((HttpServletResponse) res).setStatus(401);
            return;
        }

        // lưu user vào context
        UserContextHolder.set(
                new UserContext(validation.getUserId(),
                        validation.getEmail(),
                        validation.getFullName(),   // ⭐ thêm
                        validation.getPrivileges())
        );

        chain.doFilter(req, res);

        UserContextHolder.clear();
    }
}
