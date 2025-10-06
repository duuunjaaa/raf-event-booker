package org.example.events_backend.resources;

import org.example.events_backend.entities.Event;
import org.example.events_backend.services.EventService;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/events")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EventResource {
    @Inject
    private EventService eventService;

//    @GET
//    @Produces(MediaType.APPLICATION_JSON) //i bez ovog je radilo izgleda?
//    public Response getAllEvents() {
//        List<Event> events = eventService.getAllEventsSortedByDate();
//        return Response.ok(events).build();
//    }
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllEvents(@QueryParam("page") @DefaultValue("1") int page,
                              @QueryParam("size") @DefaultValue("10") int size) {
        List<Event> events = eventService.getEventsPaged(page, size);
        int totalCount = eventService.countEvents();
        return getResponseHashMap(totalCount, size, events);
    }

//    @GET
//    @Path("/with-authors")
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response getEventsWithAuthors(@QueryParam("page") @DefaultValue("1") int page,
//                                         @QueryParam("size") @DefaultValue("10") int size) {
//        List<Event> events = eventService.getEventsWithAuthors(page, size);
//        return getResponse(size, events);
//    }

//    private Response getResponse(@DefaultValue("10") @QueryParam("size") int size, List<Event> events) {
//        int totalCount = eventService.countEvents();
//        int totalPages = (int) Math.ceil((double) totalCount / size);
//
//        Map<String, Object> response = new HashMap<>();
//        response.put("events", events);
//        response.put("totalPages", totalPages);
//
//        return Response.ok(response).build();
//    }


    @GET
    @Path("/category/{name}")
    public Response getEventsInCategory(@PathParam("name") String categoryName, @QueryParam("page") @DefaultValue("1") int page,
                                         @QueryParam("size") @DefaultValue("10") int size) {
        List<Event> events = eventService.getEventsInCategory(categoryName, page, size);

        int totalCount = eventService.countEventsInCategory(categoryName);
        return getResponseHashMap(totalCount, size, events);
    }

    @GET
    @Path("/{id}")
    public Response getEventById(@PathParam("id") int id) {
        Event event = eventService.getEventById(id);
        if (event == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Event not found\"}")
                    .build();
        }
        return Response.ok(event).build();
    }

    @GET
    @Path("/newest")
    public Response getTenNewestEvents() {
        return Response.ok(eventService.getTenNewestEventsSortedByDate()).build();
    }

    @GET
    @Path("/most-viewed")
    public Response getTenMostViewed() {
        return Response.ok(eventService.getTenMostViewedEventsSortedByViews()).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addEvent(Event event) {
        Event created = eventService.addEvent(event);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateEvent(@PathParam("id") int id, Event event) {
        event.setId(id);
        eventService.updateEvent(event);
        return Response.ok("{\"message\":\"Event updated\"}").build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteEvent(@PathParam("id") int id) {
        boolean deleted = eventService.deleteEvent(id);
        if (deleted) {
            return Response.ok("{\"message\":\"Event deleted\"}").build();
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Event not found\"}")
                    .build();
        }
    }

    @POST
    @Path("/{id}/like")
    public Response likeEvent(@PathParam("id") int id) {
        eventService.likeEvent(id);
        return Response.ok("{\"message\":\"Event liked\"}").build();
    }

    @POST
    @Path("/{id}/dislike")
    public Response dislikeEvent(@PathParam("id") int id) {
        eventService.dislikeEvent(id);
        return Response.ok("{\"message\":\"Event disliked\"}").build();
    }

    // /events/search?query=nesto
    @GET
    @Path("/search")
    @Produces(MediaType.APPLICATION_JSON)
    public Response searchEvents(@QueryParam("query") String query, @QueryParam("page") @DefaultValue("1") int page,
                                 @QueryParam("size") @DefaultValue("10") int size) {
        List<Event> events = eventService.searchEvents(query, page, size);
        int totalCount = eventService.countSearchResults(query);
        return getResponseHashMap(totalCount, size, events);
    }

    private Response getResponseHashMap(int totalCount, @DefaultValue("10") @QueryParam("size") int size, List<Event> events) {
        int totalPages = (int) Math.ceil((double) totalCount / size);

        Map<String, Object> response = new HashMap<>();
        response.put("events", events);
        response.put("totalPages", totalPages);

        return Response.ok(response).build();
    }

    @PUT
    @Path("/{id}/view")
    public Response recordView(@PathParam("id") int id) {
        eventService.recordView(id);
        return Response.ok("{\"message\":\"View recorded\"}").build();
    }

    @GET
    @Path("/{id}/tags")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTagsForEvent(@PathParam("id") int eventId) {
        List<String> tags = eventService.getTagsForEvent(eventId);

        return Response.ok(tags).build();
    }

    @GET
    @Path("/tags/{tag_name}")
    public Response getEventsWithTag(@PathParam("tag_name") String tagName, @QueryParam("page") @DefaultValue("1") int page,
                                     @QueryParam("size") @DefaultValue("10") int size) {
        List<Event> events = eventService.getEventsWithTag(tagName, page, size);
        int totalCount = eventService.countEventsWithTag(tagName);
        return getResponseHashMap(totalCount, size, events);
    }
}

