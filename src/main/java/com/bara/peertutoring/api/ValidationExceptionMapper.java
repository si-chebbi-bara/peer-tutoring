package com.bara.peertutoring.api;

import com.bara.peertutoring.dto.ErrorDto;
import com.bara.peertutoring.service.ConflictException;
import com.bara.peertutoring.service.ForbiddenException;
import com.bara.peertutoring.service.NotFoundException;
import com.bara.peertutoring.service.ValidationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ValidationException> {

    @Override
    public Response toResponse(ValidationException e) {
        int status = 400;
        if (e instanceof NotFoundException) {
            status = 404;
        } else if (e instanceof ForbiddenException) {
            status = 403;
        } else if (e instanceof ConflictException) {
            status = 409;
        }
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDto(e.getMessage()))
                .build();
    }
}
