package com.forum.forumservice.dto;

import com.forum.forumservice.enums.ReactionType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ReactionRequestDTO {
    @NotNull(message = "Le type de réaction est obligatoire")
    private ReactionType type;
}
