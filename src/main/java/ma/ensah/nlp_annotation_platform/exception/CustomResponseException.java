package ma.ensah.nlp_annotation_platform.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class CustomResponseException extends RuntimeException {

    private final HttpStatus status;

    public CustomResponseException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    // Constructeur par défaut qui donne un code 400 (Bad Request)
    public CustomResponseException(String message) {
        super(message);
        this.status = HttpStatus.BAD_REQUEST;
    }
}