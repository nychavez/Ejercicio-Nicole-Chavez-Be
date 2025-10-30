package com.nicole.banking.account.dto;

import lombok.Data;

@Data
public class ClienteResponseDTO {
    private Long clienteId;
    private String nombre;
    private String identificacion;
    private String estado;
}