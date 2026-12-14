package pl.krutikov.scoreboard.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import pl.krutikov.scoreboard.exception.ScoreboardException;

import java.util.stream.Collectors;

@ControllerAdvice
public class ScoreboardExceptionHandler {

    @ExceptionHandler(ScoreboardException.class)
    public ResponseEntity<ApiError> handleScoreboardException(ScoreboardException exception) {
        final var status = switch (exception.getCode()) {
            case MATCH_NOT_FOUND, TEAM_NOT_PLAYING, TEAM_NOT_IN_MATCH -> HttpStatus.NOT_FOUND;
            case MATCH_ALREADY_EXISTS, TEAM_ALREADY_PLAYING -> HttpStatus.CONFLICT;
            case INVALID_REQUEST, SAME_TEAM, UNSUPPORTED_TEAM, INVALID_HISTORY_LIMIT, INVALID_SCORE -> HttpStatus.BAD_REQUEST;
        };

        return ResponseEntity.status(status)
                .body(new ApiError(exception.getCode().name(), exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) {
        final var detail = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        return badRequest(detail);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        return badRequest("Invalid value for " + exception.getName());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableBody() {
        return badRequest("Missing or invalid JSON request body");
    }

    private ResponseEntity<ApiError> badRequest(String message) {
        return ResponseEntity.badRequest().body(new ApiError("INVALID_REQUEST", message));
    }

    public record ApiError(String code, String message) {
    }

}
