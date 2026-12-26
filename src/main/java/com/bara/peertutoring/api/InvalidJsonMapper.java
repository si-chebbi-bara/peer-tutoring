package com.bara.peertutoring.api;

import com.bara.peertutoring.dto.ErrorDto;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Broken JSON, or a wrong type such as "tutorId": "abc": answer 400 without the parser's internal message. */
@Provider
public class InvalidJsonMapper implements ExceptionMapper<ProcessingException> {

    @Override
    public Response toResponse(ProcessingException e) {
        return Response.status(400)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDto("The request body is not valid JSON for this endpoint.", null))
                .build();
    }
}
