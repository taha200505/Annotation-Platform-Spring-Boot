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
public class GlobalResponse<T> {

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    private int status; // Code HTTP (ex: 200, 201)

    private String message; // Message de succès

    private T data; // La donnée générique (Objet, Liste, etc.)

    // Méthode statique pour faciliter la création des réponses de succès
    public static <T> GlobalResponse<T> success(String message, T data) {
        return GlobalResponse.<T>builder()
                .status(200)
                .message(message)
                .data(data)
                .build();
    }
}