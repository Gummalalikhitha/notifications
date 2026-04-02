package com.app.Notifications.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Otppurpose")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OtpPurpose {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    private String description;
}