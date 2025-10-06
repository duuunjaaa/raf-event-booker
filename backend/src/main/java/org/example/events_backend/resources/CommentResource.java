package org.example.events_backend.resources;


import org.example.events_backend.entities.Comment;
import org.example.events_backend.services.CommentService;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/comments")
public class CommentResource {
    @Inject
    private CommentService commentService;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createComment(Comment comment) {
        try {
            this.commentService.addComment(comment);
            return Response.status(Response.Status.CREATED).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }

    @GET
    @Path("/{event_id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllCommentsForEvent(@PathParam("event_id") int eventId, @QueryParam("page") @DefaultValue("1") int page,
                                           @QueryParam("size") @DefaultValue("5") int size) {
        try{
            List<Comment> comments = this.commentService.getComments(eventId, page, size);
            System.out.println("%%%%%%% We're back in CommentResource %%%%%%%%");
            //int totalCount = comments.size();
            int totalCount = this.commentService.countComments(eventId);
            int totalPages = (int) Math.ceil((double) totalCount / size);

            Map<String, Object> response = new HashMap<>();
            response.put("comments", comments);
            response.put("totalPages", totalPages);

            System.out.println("%%%%%%% CommentResource totalPages =  " + totalPages);

            return Response.ok(response).build();
        }
        catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }
}
