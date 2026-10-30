package com.utp.bodyplan.coach;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CoachRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre es muy largo")
        String nombre,

        @NotBlank(message = "El apellido paterno es obligatorio")
        @Size(max = 100, message = "El apellido es muy largo")
        String apePaterno,

        @NotBlank(message = "El apellido materno es obligatorio")
        @Size(max = 100, message = "El apellido es muy largo")
        String apeMaterno,

        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "^[0-9]{8}$", message = "El DNI debe tener 8 dígitos")
        String dni,

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "^9[0-9]{8}$", message = "El teléfono debe tener 9 dígitos y empezar con 9")
        String telefono,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 254, message = "El correo es muy largo")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 64, message = "La contraseña debe tener entre 8 y 64 caracteres")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*[0-9]).+$", message = "La contraseña debe tener letras y números")
        String password,

        @NotNull(message = "El sueldo es obligatorio")
        @DecimalMin(value = "0.00", message = "El sueldo no puede ser negativo")
        BigDecimal sueldo,

        @NotBlank(message = "La especialidad es obligatoria")
        @Size(max = 120, message = "La especialidad es muy larga")
        String especialidad,

        @NotBlank(message = "El horario es obligatorio")
        @Size(max = 120, message = "El horario es muy largo")
        String horario) {
}