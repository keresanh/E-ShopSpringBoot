package ear.semestralni_projekt.ear_semestralka.exeption;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class RestExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(RestExceptionHandler.class);

    private void logException(Exception ex) {
        LOG.error("Exception caught: {}", ex.getMessage());
    }

    private static ErrorInfo errorInfo(HttpServletRequest request, Throwable e) {
        return new ErrorInfo(e.getMessage(), request.getRequestURI());
    }

    // When a resource is not found (404)
    @ExceptionHandler(ShopNotFoundException.class)
    public ResponseEntity<ErrorInfo> handleNotFound(HttpServletRequest request, ShopNotFoundException e) {
        return new ResponseEntity<>(errorInfo(request, e), HttpStatus.NOT_FOUND);
    }

    // When data fails validation (409 Conflict або 400 Bad Request)
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorInfo> handleValidation(HttpServletRequest request, ValidationException e) {
        logException(e);
        return new ResponseEntity<>(errorInfo(request, e), HttpStatus.CONFLICT);
    }

    // When there are no access rights (403)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorInfo> handleAccessDenied(HttpServletRequest request, AccessDeniedException e) {
        logException(e);
        return new ResponseEntity<>(errorInfo(request, e), HttpStatus.FORBIDDEN);
    }

    // General server error (500)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorInfo> handleAllOthers(HttpServletRequest request, Exception e) {
        LOG.error("Unexpected error:", e);
        return new ResponseEntity<>(new ErrorInfo("An unexpected error occurred", request.getRequestURI()),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
