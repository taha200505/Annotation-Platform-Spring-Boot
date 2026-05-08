package ma.ensah.nlp_annotation_platform.exception;

import ma.ensah.nlp_annotation_platform.payload.GlobalExceptionResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Gérer notre CustomResponseException
    @ExceptionHandler(CustomResponseException.class)
    public ResponseEntity<GlobalExceptionResponse> handleCustomException(CustomResponseException ex, HttpServletRequest request) {

        GlobalExceptionResponse response = GlobalExceptionResponse.builder()
                .status(ex.getStatus().value())
                .error(ex.getStatus().getReasonPhrase())
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return new ResponseEntity<>(response, ex.getStatus());
    }

    // 2. Gérer toutes les autres exceptions non prévues (ex: NullPointerException)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<GlobalExceptionResponse> handleGlobalException(Exception ex, HttpServletRequest request) {

        GlobalExceptionResponse response = GlobalExceptionResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("Erreur Interne du Serveur")
                .message(ex.getMessage()) // En prod, il vaut mieux mettre "Une erreur inattendue s'est produite" pour cacher les détails techniques
                .path(request.getRequestURI())
                .build();

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}