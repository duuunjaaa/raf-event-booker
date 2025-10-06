package org.example.events_backend.services;

import org.example.events_backend.entities.Comment;
import org.example.events_backend.repositories.CommentRepository;

import javax.inject.Inject;
import java.util.List;

public class CommentService {
    @Inject
    private CommentRepository commentRepository;

    public Comment addComment(Comment comment) {
        // 1. Validacija
        if (comment.getAuthor() == null || comment.getAuthor().isEmpty()) {
            throw new IllegalArgumentException("Author name is required.");
        }
        if (comment.getText() == null || comment.getText().isEmpty()) {
            throw new IllegalArgumentException("Comment text is required.");
        }
        if (comment.getEventId() == null) {
            throw new IllegalArgumentException("Event ID is required.");
        }
        return this.commentRepository.addComment(comment);
    }

    public List<Comment> getComments(int eventId, int page, int size) {
        return this.commentRepository.getAllCommentsForEvent(eventId, page, size);
    }

    public int countComments(int eventId) {
        return this.commentRepository.getCommentsCountForEvent(eventId);
    }
}
