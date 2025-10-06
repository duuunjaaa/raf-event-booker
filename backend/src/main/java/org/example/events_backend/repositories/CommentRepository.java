package org.example.events_backend.repositories;

import org.example.events_backend.entities.Comment;

import java.util.List;

public interface CommentRepository {
    Comment addComment(Comment comment);
    List<Comment> getAllCommentsForEvent(int eventId, int page, int size); // paginirano, sortirani opadajuće po datumu
    int getCommentsCountForEvent(int eventId);
//    void likeComment(int commentId);
//    void dislikeComment(int commentId);
}
