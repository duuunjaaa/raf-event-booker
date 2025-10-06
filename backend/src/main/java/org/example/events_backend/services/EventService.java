package org.example.events_backend.services;

import org.example.events_backend.entities.Event;
import org.example.events_backend.repositories.EventRepository;

import javax.inject.Inject;
import java.util.List;

public class EventService {
    @Inject
    private EventRepository eventRepository;

    public List<Event> getEventsPaged(int page, int size) {
        return eventRepository.getAllEventsSortedByDatePaged(page, size);
    }
    public int countEvents() {
        return eventRepository.countEvents();
    }
    public int countEventsInCategory(String categoryName) {
        return eventRepository.countEventsInCategory(categoryName);
    }

    public int countSearchResults(String query) {
        return eventRepository.countSearchResults(query);
    }

    public int countEventsWithTag(String tagName) {
        return eventRepository.countEventsWithTag(tagName);
    }

//    public List<Event> getEventsWithAuthors(int page, int size) {
//        return eventRepository.getAllEventsSortedByDatePaged(page, size);
//    }

    public List<Event> getAllEventsSortedByDate() {
        return eventRepository.getAllEventsSortedByDate();
    }

    public List<Event> getEventsInCategory(String categoryName, int page, int size) {
        return eventRepository.getEventsInCategory(categoryName, page, size);
    }

    public Event getEventById(int eventId) {
        return eventRepository.getEventById(eventId);
    }

    public List<Event> getTenNewestEventsSortedByDate() {
        return eventRepository.getTenNewestEventsSortedByDate();
    }

    public List<Event> getTenMostViewedEventsSortedByViews() {
        return eventRepository.getTenMostViewedEventsSortedByViews();
    }

    public Event addEvent(Event event) {
        return eventRepository.addEvent(event);
    }

    public void updateEvent(Event event) {
        eventRepository.update(event);
    }

    public boolean deleteEvent(int eventId) {
        return eventRepository.delete(eventId);
    }

    public void likeEvent(int eventId) {
        eventRepository.likeEvent(eventId);
    }

    public void dislikeEvent(int eventId) {
        eventRepository.dislikeEvent(eventId);
    }


    public List<Event> searchEvents(String query, int page, int size) {
        return eventRepository.searchEvents(query, page, size);
    }
//
//    public boolean rsvp(int userId, int eventId) {
//        return eventRepository.rsvp(userId, eventId);
//    }
//
    public void recordView(int eventId) {
        eventRepository.recordView(eventId);
    }
    public List<String> getTagsForEvent(int eventId) {
        return eventRepository.getTagsForEvent(eventId);
    }

    public List<Event> getEventsWithTag(String tagName, int page, int size) {
        return eventRepository.getEventsWithTag(tagName, page, size);
    }


}
