package org.example.events_backend.services;

import org.example.events_backend.entities.RSVP;
import org.example.events_backend.repositories.RSVPRepository;

import javax.inject.Inject;

public class RSVPService {

    @Inject
    private RSVPRepository rsvpRepository;

    public void saveRSVP(RSVP rsvp) {
        this.rsvpRepository.saveRSVP(rsvp);
    }

    public boolean findRsvp(int eventId, int userId) {
        return this.rsvpRepository.findRSVP(eventId, userId);
    }
}
