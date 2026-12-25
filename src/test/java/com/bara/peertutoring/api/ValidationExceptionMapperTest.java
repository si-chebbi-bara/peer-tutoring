package com.bara.peertutoring.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.bara.peertutoring.dto.ErrorDto;
import com.bara.peertutoring.service.ConflictException;
import com.bara.peertutoring.service.FieldErrorsException;
import com.bara.peertutoring.service.ForbiddenException;
import com.bara.peertutoring.service.NotFoundException;
import com.bara.peertutoring.service.ValidationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** REST layer: each business exception becomes the right HTTP status with a JSON ErrorDto body. */
class ValidationExceptionMapperTest {

    private final ValidationExceptionMapper mapper = new ValidationExceptionMapper();

    private Response map(ValidationException e) {
        return mapper.toResponse(e);
    }

    @Test
    void plainValidationErrorIs400() {
        Response r = map(new ValidationException("Choose a valid date and times."));
        assertEquals(400, r.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_TYPE, r.getMediaType());
        ErrorDto body = (ErrorDto) r.getEntity();
        assertEquals("Choose a valid date and times.", body.message());
        assertNull(body.errors());
    }

    @Test
    void notFoundIs404() {
        assertEquals(404, map(new NotFoundException("Session not found.")).getStatus());
    }

    @Test
    void forbiddenIs403() {
        assertEquals(403, map(new ForbiddenException("Only students can request a session.")).getStatus());
    }

    @Test
    void conflictIs409() {
        assertEquals(409, map(new ConflictException("The tutor is already booked at that time.")).getStatus());
    }

    @Test
    void fieldErrorsAre400WithTheMap() {
        Response r = map(new FieldErrorsException(Map.of("date", "Date must look like 2027-01-10.")));
        assertEquals(400, r.getStatus());
        assertEquals("Date must look like 2027-01-10.", ((ErrorDto) r.getEntity()).errors().get("date"));
    }
}
