
package hu.nagraggini.budget_tracker.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import hu.nagraggini.budget_tracker.dto.ErrorResponse;

@RestControllerAdvice
// Lehetővé teszi, hogy a Controller osztályoktól elkülönítve, központilag
// kezeljük a
// REST API hibáit.
public class GlobalExceptionHandler {

        // DTO validációs hibák kezelése.
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidationException(
                        MethodArgumentNotValidException exception) {

                String message = exception.getBindingResult()
                                .getFieldErrors()
                                .get(0)
                                .getDefaultMessage();

                ErrorResponse error = new ErrorResponse(
                                400,
                                message);

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(error);
        }

        // Már regisztrált e-mail-cím kezelése.
        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
                        IllegalArgumentException exception) {

                ErrorResponse error = new ErrorResponse(
                                409,
                                exception.getMessage());

                return ResponseEntity
                                .status(HttpStatus.CONFLICT)
                                .body(error);
        }
}
