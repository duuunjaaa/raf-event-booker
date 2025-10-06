package org.example.events_backend.repositories;

import org.example.events_backend.entities.RSVP;

import java.sql.*;

public class MySqlRSVPRepository extends MySqlAbstractRepository implements RSVPRepository {
    @Override
    public void saveRSVP(RSVP rsvp) {
        Connection connection = null;
        PreparedStatement insertStatement = null;

        try {
            connection = this.newConnection();

            insertStatement = connection.prepareStatement("INSERT IGNORE INTO rsvps (event_id, user_id) VALUES (?, ?)");

            insertStatement.setInt(1, rsvp.getEventId());
            insertStatement.setInt(2, rsvp.getUserId());
            //insertStatement.setTimestamp(3, Timestamp.valueOf(rsvp.getCreatetAt()));
            int affectedRows = insertStatement.executeUpdate();
            System.out.println("---->>>  U saveRSVP() imamo ovoliko affectedRows: "+ affectedRows);
            if(affectedRows == 1) {
                PreparedStatement updateStatement = connection.prepareStatement("UPDATE events SET capacity = capacity - 1 WHERE event_id = ? AND capacity > 0");
                updateStatement.setInt(1, rsvp.getEventId());
                updateStatement.executeUpdate();
                closeStatement(updateStatement);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(insertStatement);
            this.closeConnection(connection);
        }
    }

    @Override
    public boolean findRSVP(int eventId, int userId)
    {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet rs = null;
        boolean rsvpFound = false;
        try{
            connection = this.newConnection();
            preparedStatement = connection.prepareStatement("SELECT * FROM rsvps WHERE event_id=? AND user_id=?");
            preparedStatement.setInt(1, eventId);
            preparedStatement.setInt(2, userId);
            rs = preparedStatement.executeQuery();
            if(rs.next()) {
                rsvpFound = true;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        finally {
            this.closeStatement(preparedStatement);
            this.closeConnection(connection);
        }
        return rsvpFound;
    }
}
