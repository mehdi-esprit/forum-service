package com.forum.forumservice.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. 🛡️ Gestion des erreurs métier (Ex: Propriétaire, Non trouvé)
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex, HttpServletRequest request) {

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR; // Par défaut 500
        String message = ex.getMessage();

        // Personnalisation selon le message lancé dans vos services
        if (message.contains("Forbidden") || message.contains("owner")) {
            status = HttpStatus.FORBIDDEN; // 403
        } else if (message.contains("not found") || message.contains("deleted")) {
            status = HttpStatus.NOT_FOUND; // 404
        }

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI()
        );

        return new ResponseEntity<>(error, status);
    }

    // 2. 🛡️ Gestion des erreurs de validation (Ex: @NotBlank dans vos DTOs)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {

        // On récupère tous les messages d'erreur des champs (ex: "title: Le titre est obligatoire")
        String errorMessage = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        HttpStatus status = HttpStatus.BAD_REQUEST; // 400

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                "Validation Error",
                errorMessage,
                request.getRequestURI()
        );

        return new ResponseEntity<>(error, status);
    }
}