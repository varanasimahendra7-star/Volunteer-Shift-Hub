package edu.sst.volunteershifthub.exception;

import edu.sst.volunteershifthub.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(false));
    }

    @ExceptionHandler(OrganizerProfileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleOrganizerProfileNotFound(
            OrganizerProfileNotFoundException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.NOT_FOUND.value(), ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(VolunteerShiftNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleVolunteerShiftNotFound(
            VolunteerShiftNotFoundException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.NOT_FOUND.value(), ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(DuplicateOrganizerProfileEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateOrganizerProfileEmail(
            DuplicateOrganizerProfileEmailException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.CONFLICT.value(), ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(
            InvalidRequestException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            String message = fieldError.getDefaultMessage() != null ? fieldError.getDefaultMessage() : "Invalid value";
            errors.putIfAbsent(fieldError.getField(), message);
        }
        for (ObjectError objectError : ex.getBindingResult().getGlobalErrors()) {
            String message = objectError.getDefaultMessage() != null ? objectError.getDefaultMessage() : "Invalid request";
            errors.putIfAbsent(objectError.getObjectName(), message);
        }
        return build(HttpStatus.BAD_REQUEST.value(), "Validation failed", request, errors);
    }

    @ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class})
    public ResponseEntity<ErrorResponse> handleParameterValidation(
            Exception ex,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (ex instanceof ConstraintViolationException cve) {
            for (ConstraintViolation<?> violation : cve.getConstraintViolations()) {
                String paramName = extractLeafName(violation.getPropertyPath());
                errors.putIfAbsent(paramName, violation.getMessage());
            }
        } else if (ex instanceof HandlerMethodValidationException hmve) {
            for (var result : hmve.getParameterValidationResults()) {
                String paramName = result.getMethodParameter().getParameterName();
                if (paramName == null) {
                    paramName = "param" + result.getMethodParameter().getParameterIndex();
                }
                for (MessageSourceResolvable resolvable : result.getResolvableErrors()) {
                    String message = resolvable.getDefaultMessage() != null ? resolvable.getDefaultMessage() : "Invalid value";
                    errors.putIfAbsent(paramName, message);
                }
            }
        }
        return build(HttpStatus.BAD_REQUEST.value(), "Invalid request parameters", request, errors);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public ResponseEntity<ErrorResponse> handleMalformedRequest(
            Exception ex,
            HttpServletRequest request
    ) {
        if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            String name = mismatch.getName() != null ? mismatch.getName() : "parameter";
            return build(
                    HttpStatus.BAD_REQUEST.value(),
                    "Invalid value for parameter '" + name + "'",
                    request,
                    Map.of(name, "Invalid parameter type")
            );
        }
        if (ex instanceof MissingServletRequestParameterException missing) {
            String name = missing.getParameterName();
            return build(
                    HttpStatus.BAD_REQUEST.value(),
                    "Required parameter '" + name + "' is missing",
                    request,
                    Map.of(name, "Parameter is required")
            );
        }
        return build(HttpStatus.BAD_REQUEST.value(), "Malformed JSON request body", request, Map.of());
    }

    @ExceptionHandler(ServletRequestBindingException.class)
    public ResponseEntity<ErrorResponse> handleBindingException(
            ServletRequestBindingException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.METHOD_NOT_ALLOWED.value(), ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(), ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotAcceptable(
            HttpMediaTypeNotAcceptableException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.NOT_ACCEPTABLE.value(), ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFoundFrameworkErrors(
            Exception ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.NOT_FOUND.value(), ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(ErrorResponseException.class)
    public ResponseEntity<ErrorResponse> handleErrorResponseException(
            ErrorResponseException ex,
            HttpServletRequest request
    ) {
        int status = ex.getStatusCode().value();
        String message = ex.getBody().getDetail() != null ? ex.getBody().getDetail() : ex.getMessage();
        return build(status, message, request, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> catchAll(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("Unhandled exception for {} {}", request.getMethod(), request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal server error", request, Map.of());
    }

    private ResponseEntity<ErrorResponse> build(
            int status,
            String message,
            HttpServletRequest request,
            Map<String, String> errors
    ) {
        ErrorResponse body = new ErrorResponse(
                status,
                message,
                request.getRequestURI(),
                errors != null ? errors : Map.of()
        );
        return ResponseEntity.status(status).body(body);
    }

    private String extractLeafName(Path path) {
        String last = "parameter";
        for (Path.Node node : path) {
            if (node.getName() != null && !node.getName().isBlank()) {
                last = node.getName();
            }
        }
        return last;
    }
}
