package com.example.shopcore.auth.entity;


import com.example.shopcore.auth.enums.RoleName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "roles")
@Getter
@NoArgsConstructor
@AllArgsConstructor

public class Role {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "name", length = 16, nullable = false)
    private RoleName roleName;

    @ManyToMany(mappedBy = "roles")
    Set<User> users;
}
