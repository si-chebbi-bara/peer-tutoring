package com.bara.peertutoring.api;

import com.bara.peertutoring.dto.AvailabilityDto;
import com.bara.peertutoring.service.AvailabilityService;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/availability")
@Produces(MediaType.APPLICATION_JSON)
public class AvailabilityResource {

    @Inject
    private AvailabilityService availabilityService;

    @Context
    private HttpServletRequest request;

    @GET
    public List<AvailabilityDto> mySlots() {
        return availabilityService.listForApi(userId());
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        availabilityService.deleteSlot(userId(), id);
        return Response.noContent().build();
    }

    private Long userId() {
        return (Long) request.getSession().getAttribute("userId");
    }
}
