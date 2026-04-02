package com.app.Notifications.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "notificationtype")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    private String description;
}