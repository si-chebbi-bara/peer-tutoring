package com.bara.peertutoring.api;

import com.bara.peertutoring.dto.ReviewDto;
import com.bara.peertutoring.dto.ReviewRequest;
import com.bara.peertutoring.dto.SessionDto;
import com.bara.peertutoring.dto.SessionRequest;
import com.bara.peertutoring.dto.StatusRequest;
import com.bara.peertutoring.service.ReviewService;
import com.bara.peertutoring.service.SessionService;
import com.bara.peertutoring.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/sessions")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SessionResource {

    @Inject
    private SessionService sessionService;

    @Inject
    private ReviewService reviewService;

    @Context
    private HttpServletRequest request;

    @POST
    public Response create(SessionRequest body) {
        if (body == null) {
            throw new ValidationException("Request body is required.");
        }
        SessionDto created = sessionService.requestForApi(userId(), body.tutorId(),
                String.valueOf(body.subjectId()), body.date(), body.start(), body.end());
        return Response.status(201).entity(created).build();
    }

    @PATCH
    @Path("/{id}/status")
    public SessionDto changeStatus(@PathParam("id") Long id, StatusRequest body) {
        if (body == null) {
            throw new ValidationException("Request body is required.");
        }
        return sessionService.changeStatusForApi(userId(), id, body.action());
    }

    @POST
    @Path("/{id}/review")
    public Response review(@PathParam("id") Long id, ReviewRequest body) {
        if (body == null) {
            throw new ValidationException("Request body is required.");
        }
        ReviewDto created = reviewService.createForApi(userId(), id,
                String.valueOf(body.rating()), body.comment());
        return Response.status(201).entity(created).build();
    }

    private Long userId() {
        return (Long) request.getSession().getAttribute("userId");
    }
}
