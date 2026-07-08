package rs.ac.bg.fon.njt.prijemni.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import rs.ac.bg.fon.njt.prijemni.dto.GreskaDTO;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({NotFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<GreskaDTO> handleNotFound(Exception ex) {
        String poruka = ex instanceof NoResourceFoundException
                ? "Trazena putanja ne postoji"
                : ex.getMessage();
        return napraviOdgovor(HttpStatus.NOT_FOUND, poruka);
    }

    @ExceptionHandler({ConflictException.class, DataIntegrityViolationException.class})
    public ResponseEntity<GreskaDTO> handleConflict(Exception ex) {
        String poruka = ex instanceof DataIntegrityViolationException
                ? "Podaci su u sukobu sa vec postojecim podacima"
                : ex.getMessage();
        return napraviOdgovor(HttpStatus.CONFLICT, poruka);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<GreskaDTO> handleUnauthorized(UnauthorizedException ex) {
        return napraviOdgovor(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<GreskaDTO> handleValidation(MethodArgumentNotValidException ex) {
        String poruka = ex.getBindingResult().getFieldErrors().stream()
                .map(greska -> greska.getField() + ": " + greska.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return napraviOdgovor(HttpStatus.BAD_REQUEST, poruka);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<GreskaDTO> handleConstraintViolation(ConstraintViolationException ex) {
        String poruka = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        return napraviOdgovor(HttpStatus.BAD_REQUEST, poruka);
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<GreskaDTO> handleBadRequest(Exception ex) {
        if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            return napraviOdgovor(HttpStatus.BAD_REQUEST,
                    "Parametar '" + mismatch.getName() + "' ima neispravnu vrednost");
        }
        return napraviOdgovor(HttpStatus.BAD_REQUEST, "Telo zahteva nije u ispravnom formatu");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<GreskaDTO> handleMetodaNijePodrzana(HttpRequestMethodNotSupportedException ex) {
        return napraviOdgovor(HttpStatus.METHOD_NOT_ALLOWED, "HTTP metoda nije podrzana za ovu putanju");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<GreskaDTO> handleMediaType(HttpMediaTypeNotSupportedException ex) {
        return napraviOdgovor(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Telo zahteva mora biti application/json");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GreskaDTO> handleOstalo(Exception ex) {
        log.error("Neocekivana greska", ex);
        return napraviOdgovor(HttpStatus.INTERNAL_SERVER_ERROR, "Doslo je do neocekivane greske");
    }

    private ResponseEntity<GreskaDTO> napraviOdgovor(HttpStatus status, String poruka) {
        return ResponseEntity.status(status)
                .body(new GreskaDTO(LocalDateTime.now(), status.value(), poruka));
    }
}
