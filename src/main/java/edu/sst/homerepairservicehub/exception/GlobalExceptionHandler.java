package edu.sst.homerepairservicehub.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import edu.sst.homerepairservicehub.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CustomerProfileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCustomerProfileNotFound(CustomerProfileNotFoundException ex,
            HttpServletRequest request) {

        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(RepairRequestNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRepairRequestNotFound(RepairRequestNotFoundException ex,
            HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(DuplicateCustomerProfileEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateCustomerProfileEmail(DuplicateCustomerProfileEmailException ex,
            HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();

        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }

        return build(HttpStatus.BAD_REQUEST, "Validation failed", request, errors);
    }

    @ExceptionHandler({ ConstraintViolationException.class, HandlerMethodValidationException.class })
    public ResponseEntity<ErrorResponse> handleParameterValidation(Exception ex, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();

        if (ex instanceof ConstraintViolationException cve) {
            cve.getConstraintViolations()
                    .forEach(v -> {
                        String path = v.getPropertyPath().toString();
                        String param = path.contains(".") ? path.substring(path.lastIndexOf(".") + 1) : path;
                        errors.putIfAbsent(param, v.getMessage());
                    });
        } else if (ex instanceof HandlerMethodValidationException hmve) {
            for (ParameterValidationResult result : hmve.getParameterValidationResults()) {
                String param = result.getMethodParameter().getParameterName();
                String key = param != null ? param : "parameter";

                if (!result.getResolvableErrors().isEmpty()) {
                    errors.putIfAbsent(key, result.getResolvableErrors().get(0).getDefaultMessage());
                }
            }
        }
        return build(HttpStatus.BAD_REQUEST, "Invalid request parameter", request, errors);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public ResponseEntity<ErrorResponse> handleMalformedRequest(Exception ex, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();

        String message = "Malformed request";

        if(ex instanceof HttpMessageNotReadableException h)
        {
            message = "Malformed or unreadable JSON request body";
        }
        else if(ex instanceof MethodArgumentTypeMismatchException mt)
        {
            message = "Invalid parameter type";
            errors.put(mt.getName(), "Expected type " + (mt.getRequiredType() != null ? mt.getRequiredType().getSimpleName() : "valid value"));
        }
        else if(ex instanceof MissingServletRequestParameterException m)
        {
            message = "Missing required query parameter";
            errors.put(m.getParameterName(), "Parameter is required");
        }
        return build(HttpStatus.BAD_REQUEST, message, request, errors);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest request)
    {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "Method Not Allowed", request, Map.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex, HttpServletRequest request)
    {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Media Type Not Supported", request, Map.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(
        NoResourceFoundException ex,
        HttpServletRequest request
    )
    {
        return build(HttpStatus.NOT_FOUND, "No Resource Found", request, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> catchAll(Exception ex, HttpServletRequest request)
    {
        log.error("Unhandled exception at {} {}", request.getMethod(), request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request, Map.of());
    }

    private ResponseEntity<ErrorResponse> build(
        HttpStatus status,
        String message,
        HttpServletRequest request,
        Map<String, String> errors
    )
    {
        return ResponseEntity.status(status).body(new ErrorResponse(
            status.value(),
            message,
            request.getRequestURI(),
            errors
        ));
    }
}
