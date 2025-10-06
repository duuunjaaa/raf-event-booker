package org.example.events_backend.resources;

import org.example.events_backend.entities.RSVP;
import org.example.events_backend.services.RSVPService;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/rsvp")
public class RSVPResource {
    @Inject
    private RSVPService rsvpService;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response saveRSVP(RSVP rsvp) {
        try {
            this.rsvpService.saveRSVP(rsvp);
            return Response.ok("{\"message\":\"Rsvp added\"}").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }

    @GET
    public Response findRSVPByID(@QueryParam("event_id") int eventId, @QueryParam("user_id") int userId) {
        try{
            boolean exists = this.rsvpService.findRsvp(eventId, userId);

            return Response.ok("{\"exists\":" + exists + "}").build();
        }
        catch(Exception e){
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }
}
