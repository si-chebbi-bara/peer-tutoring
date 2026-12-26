package com.bara.peertutoring.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.bara.peertutoring.dto.ErrorDto;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

/** REST layer: a body the JSON parser can't read is a 400, and the parser's own message stays hidden. */
class InvalidJsonMapperTest {

    @Test
    void brokenJsonIs400WithoutInternalDetails() {
        Response r = new InvalidJsonMapper().toResponse(
                new ProcessingException("RESTEASY008200: jakarta.json.bind.JsonbException: Invalid token"));
        assertEquals(400, r.getStatus());
        assertFalse(((ErrorDto) r.getEntity()).message().contains("RESTEASY"));
    }
}
