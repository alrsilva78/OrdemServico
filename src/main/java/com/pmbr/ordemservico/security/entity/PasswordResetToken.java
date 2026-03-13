/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/


package com.pmbr.ordemservico.security.entity;


import jakarta.persistence.*;


import java.time.LocalDateTime;

@Entity
@Table(name = "password_reset_token")

public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String token;

    public void setToken(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    private String email;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setDataExpiracao(LocalDateTime dataExpiracao) {
        this.dataExpiracao = dataExpiracao;
    }

    public LocalDateTime getDataExpiracao() {
        return dataExpiracao;
    }

    private LocalDateTime dataExpiracao;

    // Getters e setters

    public boolean isExpirado() {
        return LocalDateTime.now().isAfter(dataExpiracao);
    }

    // Getters e setters...
}
