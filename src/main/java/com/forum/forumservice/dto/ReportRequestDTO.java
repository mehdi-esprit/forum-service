package com.forum.forumservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ReportRequestDTO {

    // L'utilisateur précisera l'un ou l'autre
    private UUID postId;
    private UUID commentId;

    @NotBlank(message = "La raison du signalement est obligatoire")
    private String reason;

    private String description;
}
