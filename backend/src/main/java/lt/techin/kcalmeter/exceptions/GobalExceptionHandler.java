package lt.techin.kcalmeter.exceptions;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.util.List;

@RestControllerAdvice
public class GobalExceptionHandler extends ResponseEntityExceptionHandler {
    public record ErrorDisplay(String field, String message){}

    private ProblemDetail problem(HttpStatusCode status, String message, WebRequest request, List<ErrorDisplay> errors){
        String detail = switch (status.value()){
            case 400 -> "Something was entered wrong. Try sending a good request....";
            case 404 -> "The thing you're asking for does not exist";
            case 409 -> "It appears we ran into a conflict with the data in this request";
            default -> "nuh-uh. Try again";
        };
        ProblemDetail display = ProblemDetail.forStatus(status);

        display.setDetail(detail);
        display.setType(URI.create("about:blank"));
        display.setTitle(HttpStatus.valueOf(status.value()).getReasonPhrase());
        display.setInstance(URI.create(((ServletWebRequest) request).getRequest().getRequestURI()));
        display.setProperty("errorList", errors);
        return display;
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
                                                             HttpHeaders headers, HttpStatusCode status, WebRequest request){
        return new ResponseEntity<>(problem(status, "", request, List.of()), headers, status);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request){
        List<ErrorDisplay> errors = ex.getBindingResult().getFieldErrors().stream().map(e->new ErrorDisplay(e.getField(), e.getDefaultMessage())).toList();
        return new ResponseEntity<>(problem(status, "", request, errors), headers, status);
    }

    @ExceptionHandler(RuntimeException.class)
    ResponseEntity<ProblemDetail> notFound(RuntimeException ex, WebRequest request){
        ResponseStatus declared = ex.getClass().getAnnotation(ResponseStatus.class);
        if (declared != null && (declared.value()==HttpStatus.NOT_FOUND || declared.code()==HttpStatus.NOT_FOUND)){
            return ResponseEntity.status(404).body(problem(HttpStatus.NOT_FOUND, ex.getMessage(), request, List.of()));
        }
        throw ex;
    }

    @ExceptionHandler(FoodNotFoundException.class)
    ResponseEntity<ProblemDetail> notFoundFood(RuntimeException ex, WebRequest request){
        return ResponseEntity.status(404).body(problem(HttpStatus.NOT_FOUND, ex.getMessage(), request, List.of()));
    }

    @ExceptionHandler(UserNotFoundException.class)
    ResponseEntity<ProblemDetail> notFoundUser(RuntimeException ex, WebRequest request){
        return ResponseEntity.status(404).body(problem(HttpStatus.NOT_FOUND, ex.getMessage(), request, List.of()));
    }

    @ExceptionHandler(UserFoodNotFoundException.class)
    ResponseEntity<ProblemDetail> notFoundUserFood(RuntimeException ex, WebRequest request){
        return ResponseEntity.status(404).body(problem(HttpStatus.NOT_FOUND, ex.getMessage(), request, List.of()));
    }

    @ExceptionHandler(FoodConflictException.class)
    ResponseEntity<ProblemDetail> conflictFood(RuntimeException ex, WebRequest request){
        return ResponseEntity.status(409).body(problem(HttpStatus.CONFLICT, ex.getMessage(), request, List.of()));
    }






}
