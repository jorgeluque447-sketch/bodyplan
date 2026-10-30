package com.utp.bodyplan.auth;

public record LoginResponse(String token, String perfil, String nombre, long expiraEnSegundos) {
}