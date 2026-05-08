package ma.ensah.nlp_annotation_platform.payload;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GlobalExceptionResponse {

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    private int status; // Code HTTP de l'erreur (ex: 400, 404, 500)

    private String error; // Type d'erreur (ex: "Bad Request", "Not Found")

    private String message; // Message détaillé de l'erreur

    private String path; // (Optionnel) L'URL qui a causé l'erreur
}