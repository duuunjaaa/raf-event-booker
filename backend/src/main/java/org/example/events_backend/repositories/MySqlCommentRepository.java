package org.example.events_backend.repositories;

import org.example.events_backend.entities.Comment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MySqlCommentRepository extends MySqlAbstractRepository implements CommentRepository {

    @Override
    public int getCommentsCountForEvent(int eventId) {
        int count = 0;
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try{
            conn = newConnection();
            stmt = conn.prepareStatement("SELECT COUNT(*) AS total FROM comments WHERE event_id = ?");
            stmt.setInt(1, eventId);
            rs = stmt.executeQuery();
            if (rs.next()) {
                count = rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeConnection(conn);
            closeStatement(stmt);
            closeResultSet(rs);
        }
        return count;
    }

    @Override
    public Comment addComment(Comment comment) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            connection = this.newConnection();
            String[] generatedColumns = {"id"};

            preparedStatement = connection.prepareStatement("INSERT INTO comments (author, text, event_id) VALUES (?, ?, ?)", generatedColumns);

            preparedStatement.setString(1, comment.getAuthor());
            preparedStatement.setString(2, comment.getText());
            preparedStatement.setInt(3, comment.getEventId());
            preparedStatement.executeUpdate();

            resultSet = preparedStatement.getGeneratedKeys();

            if (resultSet.next()) {
                comment.setId(resultSet.getInt(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(preparedStatement);
            this.closeResultSet(resultSet);
            this.closeConnection(connection);
        }
        return comment;
    }

    @Override
    public List<Comment> getAllCommentsForEvent(int eventId, int page, int size) {
        List<Comment> comments;
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try{
            connection = this.newConnection();
            preparedStatement = connection.prepareStatement("SELECT * FROM comments WHERE event_id = ? ORDER BY created_at DESC LIMIT ? OFFSET ?");
            preparedStatement.setInt(1, eventId);
            preparedStatement.setInt(2, size);
            preparedStatement.setInt(3, (page-1)*size);
            resultSet = preparedStatement.executeQuery();

            System.out.println("########## Get all comments for event #########" + eventId);


            comments = new ArrayList<>();
            while (resultSet.next()) {
                 comments.add(mapComment(resultSet));
            }

            System.out.println("########## While loop for mapping comments done #########");

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("########## Yep something is wrong with getAllCommentsForEvent() #########" + eventId);
            throw new RuntimeException(e);
        }
        finally {
            this.closeStatement(preparedStatement);
            this.closeResultSet(resultSet);
            this.closeConnection(connection);
        }
        return comments;
    }

    private Comment mapComment(ResultSet rs) throws SQLException {
        Comment c = new Comment();
        c.setId(rs.getInt("comment_id"));
        c.setAuthor(rs.getString("author"));
        c.setText(rs.getString("text"));
        c.setEventId(rs.getInt("event_id"));
        c.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        c.setLikes(rs.getInt("likes"));
        c.setDislikes(rs.getInt("dislikes"));

        System.out.println("########## Map comment done ##########" + c);

        return c;
    }
}
