package com.nicole.banking.client.entities;

import jakarta.persistence.*;
import lombok.Data;


@Data
@Entity
@Table(name = "clientes")
@PrimaryKeyJoinColumn(name = "persona_id")
public class Cliente extends Persona {

    @Column(unique = true, nullable = false)
    private Long clienteId;

    @Column(nullable = false)
    private String contrasena;

    @Column(nullable = false)
    private Boolean estado;
}
