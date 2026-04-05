package com.forum.forumservice.dto;

import com.forum.forumservice.enums.PostStatus; // ✅ AJOUTE CET IMPORT
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PostRequestDTO {

    @NotBlank(message = "Le titre est obligatoire")
    private String title;

    @NotBlank(message = "Le contenu est obligatoire")
    private String content;

    // ✅ AJOUTE CE CHAMP ICI
    private PostStatus status;

}