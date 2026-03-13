/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/

package com.pmbr.ordemservico.security.service.authenticator;



import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.pmbr.ordemservico.security.service.CookieService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component

public class LoginInterceptor implements HandlerInterceptor {


    @Override

    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException{
        if (CookieService.getCookie(request, "usuarioId")!=null) {
            return true;
            
        }
        response.sendRedirect("/login");
        return false;
    }
    

}
