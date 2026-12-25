package com.bara.peertutoring.api;

import com.bara.peertutoring.dto.TutorDto;
import com.bara.peertutoring.service.TutorProfileService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/tutors")
@Produces(MediaType.APPLICATION_JSON)
public class TutorResource {

    @Inject
    private TutorProfileService tutorProfileService;

    @GET
    public List<TutorDto> search(@QueryParam("subjectId") String subjectId,
                                 @QueryParam("subject") String subject,
                                 @QueryParam("day") String day) {
        return tutorProfileService.searchForApi(subjectId, subject, day);
    }

    @GET
    @Path("/{id}")
    public TutorDto getById(@PathParam("id") Long id) {
        return tutorProfileService.getApprovedForApi(id);
    }
}
