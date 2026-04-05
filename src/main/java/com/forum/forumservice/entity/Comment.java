package com.forum.forumservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "comments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Where(clause = "deleted = false") // 🔥 filtre automatique
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // 🔥 RELATION AVEC POST
    @ManyToOne
    @JoinColumn(name = "post_id", nullable = false)
    @JsonIgnore // ✅ éviter boucle infinie
    private Post post;

    @NotNull
    private UUID userId;

    @NotBlank
    @Column(length = 1000)
    private String content;

    // 🔥 SELF RELATION (reply)
    @ManyToOne
    @JoinColumn(name = "parent_id")
    @JsonIgnore // ✅ éviter boucle infinie replies
    private Comment parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    @Builder.Default // 🔥 IMPORTANT avec Lombok
    private List<Comment> replies = new ArrayList<>();
    private Integer likesCount = 0;
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private boolean deleted = false;
}