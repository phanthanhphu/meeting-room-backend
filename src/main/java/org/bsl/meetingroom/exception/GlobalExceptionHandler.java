package org.bsl.meetingroom.exception;

import org.bsl.meetingroom.dto.Dtos.ApiError;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import java.time.LocalDateTime;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import org.bsl.meetingroom.i18n.Messages;
import java.util.Locale;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static Locale locale(HttpServletRequest request){ return Messages.negotiate(request.getHeader("Accept-Language")); }
    private static final Locale VI = Locale.forLanguageTag("vi");
    private static ApiError localized(String code, String english, Locale locale,
                                      List<String> detailsEn, List<String> detailsVi) {
        String vietnamese = Messages.error(code, english, VI);
        return new ApiError(code, Messages.isVietnamese(locale) ? vietnamese : english,
            LocalDateTime.now(), Messages.isVietnamese(locale) ? detailsVi : detailsEn,
            english, vietnamese, detailsEn, detailsVi);
    }
    private static ApiError localized(String code, String english, Locale locale) {
        return localized(code, english, locale, List.of(), List.of());
    }
    @ExceptionHandler(AppException.class)
    ResponseEntity<ApiError> handleApp(AppException ex,HttpServletRequest request){
        return ResponseEntity.status(ex.getStatus()).body(localized(ex.getCode(),ex.getMessage(),locale(request)));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex,HttpServletRequest request){
        List<String> detailsEn=ex.getBindingResult().getFieldErrors().stream().map(e->e.getField()+": "+e.getDefaultMessage()).toList();
        List<String> detailsVi=ex.getBindingResult().getFieldErrors().stream().map(e->Messages.field(e.getField(),VI)+": "+Messages.text(e.getDefaultMessage(),VI)).toList();
        return ResponseEntity.badRequest().body(localized("VALIDATION_ERROR","Invalid request data.",locale(request),detailsEn,detailsVi));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex,HttpServletRequest request){
        return ResponseEntity.status(HttpStatus.CONFLICT).body(localized("DATA_CONFLICT","This request conflicts with existing data or violates a constraint.",locale(request)));
    }


    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ApiError> handleOptimisticLock(OptimisticLockingFailureException ex,HttpServletRequest request){
        return ResponseEntity.status(HttpStatus.CONFLICT).body(localized("CONCURRENT_UPDATE","This information was updated by another user. Refresh and try again.",locale(request)));
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    ResponseEntity<ApiError> handleDenied(org.springframework.security.access.AccessDeniedException ex,HttpServletRequest request){
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(localized("FORBIDDEN","Insufficient permission",locale(request)));
    }
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> handleMalformed(org.springframework.http.converter.HttpMessageNotReadableException ex,HttpServletRequest request){
        return ResponseEntity.badRequest().body(localized("VALIDATION_ERROR","Malformed request data.",locale(request)));
    }
    @ExceptionHandler(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class)
    ResponseEntity<ApiError> handleParameter(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException ex,HttpServletRequest request){
        return ResponseEntity.badRequest().body(localized("VALIDATION_ERROR","Invalid request parameter.",locale(request),List.of(ex.getName()),List.of(Messages.field(ex.getName(),VI))));
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> handleOther(Exception ex,HttpServletRequest request){
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(localized("INTERNAL_ERROR","An unexpected server error occurred.",locale(request)));
    }
}
