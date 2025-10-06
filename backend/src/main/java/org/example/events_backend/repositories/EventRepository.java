package org.example.events_backend.repositories;

import org.example.events_backend.entities.Event;

import java.util.List;

public interface EventRepository {
    public int countEvents();
    int countEventsInCategory(String category);
    int countEventsWithTag(String tag);
    int countSearchResults(String query);
    public List<Event> getAllEventsSortedByDatePaged(int page, int pageSize);
    public List<Event> getAllEventsSortedByDate();
    public List<Event> getEventsInCategory(String categoryName, int page, int pageSize);
    public Event getEventById(int eventId);
    public List<Event> getTenNewestEventsSortedByDate();
    public List<Event> getTenMostViewedEventsSortedByViews();
    public Event addEvent(Event event);
    public void update(Event event);
    List<String> getTagsForEvent(int eventId);
    public boolean delete(int eventId);
    public void likeEvent(int eventId);
    public void dislikeEvent(int eventId);
    List<Event> searchEvents(String query, int page, int pageSize);
    List<Event> getEventsWithTag(String tagName, int page, int pageSize);
    void recordView(int eventId);
}
