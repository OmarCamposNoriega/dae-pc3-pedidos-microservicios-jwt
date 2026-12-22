package pe.tecsup.catalogo.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import pe.tecsup.catalogo.dto.ErrorResponse;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> productoNoEncontrado(ProductoNoEncontradoException ex,
                                                              HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, "PRODUCTO_NO_ENCONTRADO", ex.getMessage(), request);
    }

    @ExceptionHandler(DatosInvalidosException.class)
    public ResponseEntity<ErrorResponse> datosInvalidos(DatosInvalidosException ex, HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", ex.getMessage(), request);
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<ErrorResponse> parametroInvalido(Exception ex, HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", "Falta un parámetro o no es numérico", request);
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String codigo, String mensaje,
                                                HttpServletRequest request) {
        return ResponseEntity.status(status).body(
                new ErrorResponse(LocalDateTime.now(), status.value(), codigo, mensaje, request.getRequestURI()));
    }
}
