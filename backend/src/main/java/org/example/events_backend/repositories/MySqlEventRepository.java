package org.example.events_backend.repositories;

import org.example.events_backend.entities.Event;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySqlEventRepository extends MySqlAbstractRepository implements EventRepository {

    private Event mapEvent(ResultSet rs) throws SQLException {
        Event e = new Event();
        e.setId(rs.getInt("event_id"));
        e.setTitle(rs.getString("title"));
        e.setDescription(rs.getString("description"));
        e.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        e.setEventTime(rs.getTimestamp("event_time").toLocalDateTime());
        e.setLocation(rs.getString("location"));
        e.setViews(rs.getInt("views"));
        e.setLikes(rs.getInt("likes"));
        e.setDislikes(rs.getInt("dislikes"));
        e.setCreatorId(rs.getInt("creator_id"));
        e.setCategoryName(rs.getString("category_name"));
        e.setCapacity((Integer) rs.getObject("capacity"));
        return e;
    }
    private Event mapEventWithAuthors(ResultSet rs) throws SQLException {
        Event e = new Event();
        e.setId(rs.getInt("event_id"));
        e.setTitle(rs.getString("title"));
        e.setDescription(rs.getString("description"));
        e.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        e.setEventTime(rs.getTimestamp("event_time").toLocalDateTime());
        e.setLocation(rs.getString("location"));
        e.setViews(rs.getInt("views"));
        e.setLikes(rs.getInt("likes"));
        e.setDislikes(rs.getInt("dislikes"));
        e.setCreatorId(rs.getInt("creator_id"));
        e.setCategoryName(rs.getString("category_name"));
        e.setCapacity((Integer) rs.getObject("capacity"));
        e.setCreatorName(rs.getString("first_name"));
        e.setCreatorLastName(rs.getString("last_name"));
        return e;
    }

    @Override
    public int countEvents() {
        int count = 0;
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try{
            conn = newConnection();
            stmt = conn.prepareStatement("SELECT COUNT(*) AS total FROM events");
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
    public int countEventsInCategory(String categoryName) {
        int count = 0;
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try{
            conn = newConnection();
            stmt = conn.prepareStatement("SELECT COUNT(*) AS total FROM events WHERE category_name = ?");
            stmt.setString(1, categoryName);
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

//    private int returnCount(String sql) {
//        int count = 0;
//        Connection conn = null;
//        PreparedStatement stmt = null;
//        ResultSet rs = null;
//
//    }

    @Override
    public int countSearchResults(String query) {
        int count = 0;
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        String sql = "SELECT COUNT(*) AS total FROM events WHERE title LIKE ? OR description LIKE ?";
        try {
            conn = this.newConnection();
            stmt = conn.prepareStatement(sql);
            String like = "%" + query + "%";
            stmt.setString(1, like);
            stmt.setString(2, like);
            rs = stmt.executeQuery();
            if (rs.next()) {
                count = rs.getInt("total");
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeConnection(conn);
            closeStatement(stmt);
            closeResultSet(rs);
        }
        return count;
    }

    @Override
    public int countEventsWithTag(String tag) {
        int count = 0;
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try{
            conn = newConnection();
            stmt = conn.prepareStatement("SELECT COUNT(*) AS total FROM events e JOIN events_tags et ON e.event_id = et.event_id WHERE et.tag_name = ?");
            stmt.setString(1, tag);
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
    public List<Event> getAllEventsSortedByDatePaged(int page, int size) {
        List<Event> events = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        String sql = "SELECT e.*, u.first_name, u.last_name FROM events e\n" +
                "JOIN users u ON e.creator_id = u.user_id\n" +
                "ORDER BY e.created_at DESC\n" +
                "LIMIT ? OFFSET ?";
        try {
            conn = this.newConnection();
            //stmt = conn.prepareStatement("SELECT * FROM events ORDER BY created_at DESC LIMIT ? OFFSET ?");
            stmt = conn.prepareStatement(sql);

            stmt.setInt(1, size);
            stmt.setInt(2, (page - 1) * size);
            rs = stmt.executeQuery();
            while (rs.next()) {
                events.add(mapEventWithAuthors(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        finally {
            this.closeStatement(stmt);
            this.closeResultSet(rs);
            this.closeConnection(conn);
        }

        return events;
    }

    @Override
    public List<Event> getAllEventsSortedByDate() {
        List<Event> events = new ArrayList<>();

        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try{
            connection = this.newConnection();
            preparedStatement = connection.prepareStatement("SELECT * FROM events ORDER BY created_at DESC");
            resultSet = preparedStatement.executeQuery();
            while(resultSet.next()){
                events.add(mapEvent(resultSet));
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(preparedStatement);
            this.closeResultSet(resultSet);
            this.closeConnection(connection);
        }
        return events;
    }

    @Override
    public List<Event> getEventsInCategory(String categoryName, int page, int size) {
        List<Event> events = new ArrayList<>();

        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try{
            connection = this.newConnection();
            preparedStatement = connection.prepareStatement("SELECT e.* FROM events e JOIN categories c ON e.category_name = c.category_name WHERE c.category_name = ? LIMIT ? OFFSET ?");
            preparedStatement.setString(1, categoryName);
            preparedStatement.setInt(2, size);
            preparedStatement.setInt(3, (page - 1) * size);
            resultSet = preparedStatement.executeQuery();
            while(resultSet.next()){
                events.add(mapEvent(resultSet));
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(preparedStatement);
            this.closeResultSet(resultSet);
            this.closeConnection(connection);
        }
        return events;
    }

    @Override
    public Event getEventById(int eventId) {
        Event event = null;
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        String sql = "SELECT e.*, u.first_name, u.last_name FROM events e\n" +
                "JOIN users u ON e.creator_id = u.user_id\n" +
                "WHERE e.event_id = ?";
        try{
            connection = this.newConnection();
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, eventId);
            resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                event = mapEventWithAuthors(resultSet);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(preparedStatement);
            this.closeResultSet(resultSet);
            this.closeConnection(connection);
        }
        return event;
    }

    @Override
    public List<Event> getTenNewestEventsSortedByDate() {
        List<Event> events = new ArrayList<>();

        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try{
            connection = this.newConnection();
            preparedStatement = connection.prepareStatement("SELECT * FROM events ORDER BY created_at DESC LIMIT 10");
            resultSet = preparedStatement.executeQuery();
            while(resultSet.next()){
                events.add(mapEvent(resultSet));
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(preparedStatement);
            this.closeResultSet(resultSet);
            this.closeConnection(connection);
        }
        return events;
    }

    @Override
    public List<Event> getTenMostViewedEventsSortedByViews() {
        List<Event> events = new ArrayList<>();

        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try{
            connection = this.newConnection();
            preparedStatement = connection.prepareStatement("SELECT * FROM events ORDER BY views DESC LIMIT 10");
            resultSet = preparedStatement.executeQuery();
            while(resultSet.next()){
                events.add(mapEvent(resultSet));
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(preparedStatement);
            this.closeResultSet(resultSet);
            this.closeConnection(connection);
        }
        return events;
    }

    @Override
    public Event addEvent(Event event) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try{
            connection = this.newConnection();
            String[] generatedColumns = {"event_id"};
//            System.out.println("########## Adding a new event");
//            System.out.println("########## Title :" + event.getTitle());
//            System.out.println("########## Description :" + event.getDescription());
//            System.out.println("########## Event Time: " + event.getEventTime().toString());
//            System.out.println("########## Location :" + event.getLocation());
//            System.out.println("########## Creator id :" + event.getCreatorId());
//            System.out.println("########## Category :" + event.getCategoryName());
//            System.out.println("########## Capacity :" + event.getCapacity());

            preparedStatement = connection.prepareStatement("INSERT INTO events (title, description, event_time, location, creator_id, category_name, capacity) VALUES (?, ?, ?, ?, ?, ?, ?)", generatedColumns);
            preparedStatement.setString(1, event.getTitle());
            preparedStatement.setString(2, event.getDescription());
            preparedStatement.setTimestamp(3, Timestamp.valueOf(event.getEventTime()));
            preparedStatement.setString(4, event.getLocation());
            preparedStatement.setInt(5, event.getCreatorId());
            preparedStatement.setString(6, event.getCategoryName());
            if (event.getCapacity() != null) {
                preparedStatement.setInt(7, event.getCapacity());
            } else {
                preparedStatement.setNull(7, Types.INTEGER);
            }

            preparedStatement.executeUpdate();

            resultSet = preparedStatement.getGeneratedKeys();

            if (resultSet.next()) {
                event.setId(resultSet.getInt(1));
                insertTags(event, connection);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(preparedStatement);
            this.closeResultSet(resultSet);
            this.closeConnection(connection);
        }
        return event;
    }
    private void insertTags(Event event, Connection connection) throws SQLException {
        if(event.getTags() != null) {
            for (String tag : event.getTags()) {
                PreparedStatement tagStmt = connection.prepareStatement(
                        "INSERT IGNORE INTO tags (tag_name) VALUES (?)"
                );
                tagStmt.setString(1, tag);
                tagStmt.executeUpdate();
                tagStmt.close();

                PreparedStatement etStmt = connection.prepareStatement(
                        "INSERT INTO events_tags (event_id, tag_name) VALUES (?, ?)"
                );
                etStmt.setInt(1, event.getId());
                etStmt.setString(2, tag);
                etStmt.executeUpdate();
                etStmt.close();
            }
        }
    }

    @Override
    public void update(Event event) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;

        try{
            connection = this.newConnection();
            preparedStatement = connection.prepareStatement("UPDATE events SET title=?, description=?, event_time=?, location=?, creator_id=?, category_name=?, capacity=? WHERE event_id=?");
            preparedStatement.setString(1, event.getTitle());
            preparedStatement.setString(2, event.getDescription());
            preparedStatement.setTimestamp(3, Timestamp.valueOf(event.getEventTime()));
            preparedStatement.setString(4, event.getLocation());
            preparedStatement.setInt(5, event.getCreatorId());
            preparedStatement.setString(6, event.getCategoryName());
            if (event.getCapacity() != null) {
                preparedStatement.setInt(7, event.getCapacity());
            } else {
                preparedStatement.setNull(7, Types.INTEGER);
            }
            preparedStatement.setInt(8, event.getId());
            preparedStatement.executeUpdate();

            // delete all event <-> tag
            preparedStatement = connection.prepareStatement("DELETE FROM events_tags WHERE event_id=?");
            preparedStatement.setInt(1, event.getId());
            preparedStatement.executeUpdate();
            preparedStatement.close();

            insertTags(event, connection);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            this.closeStatement(preparedStatement);
            this.closeConnection(connection);
        }
    }

    public List<String> getTagsForEvent(int eventId) {
        List<String> tags = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = this.newConnection();
            ps = conn.prepareStatement("SELECT tag_name FROM events_tags WHERE event_id = ?");
            ps.setInt(1, eventId);
            rs = ps.executeQuery();

            while (rs.next()) {
                tags.add(rs.getString("tag_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeResultSet(rs);
            this.closeStatement(ps);
            this.closeConnection(conn);
        }

        return tags;
    }


    @Override
    public boolean delete(int eventId) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        try {
            connection = this.newConnection();
            preparedStatement = connection.prepareStatement("DELETE FROM events WHERE event_id = ?");
            preparedStatement.setInt(1, eventId);

            int affectedRows = preparedStatement.executeUpdate();
            return affectedRows > 0; // true ako je obrisao bar 1 red
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            this.closeStatement(preparedStatement);
            this.closeConnection(connection);
        }
    }

    @Override
    public void likeEvent(int eventId) {
        String sql = "UPDATE events SET likes = likes + 1 WHERE id=?";
        try (Connection conn = newConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, eventId);
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    @Override
    public void dislikeEvent(int eventId) {
        String sql = "UPDATE events SET dislikes = dislikes + 1 WHERE id=?";
        try (Connection conn = newConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, eventId);
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    @Override
    public List<Event> searchEvents(String query, int page, int size) {
        Connection connection = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events WHERE title LIKE ? OR description LIKE ? LIMIT ? OFFSET ?";
        try {
            connection = this.newConnection();
            stmt = connection.prepareStatement(sql);
            String like = "%" + query + "%";
            stmt.setString(1, like);
            stmt.setString(2, like);
            stmt.setInt(3, size);
            stmt.setInt(4, (page - 1) * size);
            rs = stmt.executeQuery();
            while (rs.next()) {
                events.add(mapEvent(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        finally {
            this.closeStatement(stmt);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }
        return events;
    }

    @Override
    public List<Event> getEventsWithTag(String tagName, int page, int size) {
        List<Event> events = new ArrayList<>();
        Connection connection = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try{
            connection = this.newConnection();
            stmt = connection.prepareStatement("SELECT e.* FROM events e JOIN events_tags et ON" +
                    " e.event_id = et.event_id WHERE et.tag_name = ? LIMIT ? OFFSET ?");
            stmt.setString(1, tagName);
            stmt.setInt(2, size);
            stmt.setInt(3, (page - 1) * size);

            rs = stmt.executeQuery();
            while (rs.next()) {
                events.add(mapEvent(rs));
            }

        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            this.closeStatement(stmt);
            this.closeResultSet(rs);
            this.closeConnection(connection);
        }
        return events;
    }

    //
    // 2) RSVP (samo insert u join tabelu event_user_rsvp)
//    public boolean rsvp(int userId, int eventId) {
//        String sql = "INSERT INTO event_rsvp (user_id, event_id, created_at) VALUES (?, ?, NOW())";
//        try (Connection conn = newConnection();
//             PreparedStatement stmt = conn.prepareStatement(sql)) {
//            stmt.setInt(1, userId);
//            stmt.setInt(2, eventId);
//            return stmt.executeUpdate() > 0;
//        } catch (SQLException e) { e.printStackTrace(); }
//        return false;
//    }
    // 3) recordView()
    @Override
    public void recordView(int eventId) {
        String sql = "UPDATE events SET views = views + 1 WHERE event_id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        try{
            conn = this.newConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, eventId);
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
        finally {
            closeStatement(stmt);
            closeConnection(conn);
        }
    }
}
