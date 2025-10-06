package org.example.events_backend.repositories;

import org.example.events_backend.entities.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySqlUserRepository extends MySqlAbstractRepository implements UserRepository {


    @Override
    public int countUsers() {
        int count = 0;
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try{
            conn = newConnection();
            stmt = conn.prepareStatement("SELECT COUNT(*) AS total FROM users");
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
    public User findUser(String email) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        User user = null;
        try {
            connection = this.newConnection();
            preparedStatement = connection.prepareStatement("SELECT * FROM users WHERE email = ?");
            preparedStatement.setString(1, email);

            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                user = new User();
                user.setId(resultSet.getInt("user_id"));
                user.setEmail(resultSet.getString("email"));
                user.setFirstName(resultSet.getString("first_name"));
                user.setLastName(resultSet.getString("last_name"));
                user.setRole(resultSet.getString("role"));
                user.setActive(resultSet.getBoolean("is_active"));
                user.setHashedPassword(resultSet.getString("hashed_password"));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        finally {
            this.closeStatement(preparedStatement);
            this.closeResultSet(resultSet);
            this.closeConnection(connection);
        }

        return user;
    }
        @Override
    public User insertUser(User user) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        //String query = "INSERT INTO users (email, first_name, last_name, role, is_active, hashed_password) VALUES (?, ?, ?, ?, ?, ?)";
        try {
            connection = this.newConnection();

            String[] generatedColumns = {"id"};
            preparedStatement = connection.prepareStatement("INSERT INTO users (email, first_name, last_name, role, is_active, hashed_password) VALUES (?, ?, ?, ?, ?, ?)",generatedColumns);

            preparedStatement.setString(1, user.getEmail());
            preparedStatement.setString(2, user.getFirstName());
            preparedStatement.setString(3, user.getLastName());
            preparedStatement.setString(4, user.getRole());
            preparedStatement.setBoolean(5, user.getActive());
            preparedStatement.setString(6, user.getHashedPassword());
            preparedStatement.executeUpdate();

            resultSet = preparedStatement.getGeneratedKeys();

            if (resultSet.next()) {
                user.setId(resultSet.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(preparedStatement);
            this.closeResultSet(resultSet);
            this.closeConnection(connection);
        }
        return user;
    }

    @Override
    public List<User> getAll() {
        List<User> users = new ArrayList<>();
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        //String sql = "SELECT *  FROM users";
        try {

            connection = this.newConnection();
            preparedStatement = connection.prepareStatement("SELECT *  FROM users");
            resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                User u = new User();
                u.setId(resultSet.getInt("user_id"));
                u.setEmail(resultSet.getString("email"));
                u.setFirstName(resultSet.getString("first_name"));
                u.setLastName(resultSet.getString("last_name"));
                u.setRole(resultSet.getString("role"));
                u.setActive(resultSet.getBoolean("is_active"));
                u.setHashedPassword(resultSet.getString("hashed_password"));
                users.add(u);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(preparedStatement);
            this.closeResultSet(resultSet);
            this.closeConnection(connection);
        }
        return users;
    }
    @Override
    public List<User> getAllUsersPaged(int page, int size) {
        List<User> users = new ArrayList<>();
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        //String sql = "SELECT *  FROM users LIMIT ? OFFSET ?";
        try {

            connection = this.newConnection();
            preparedStatement = connection.prepareStatement("SELECT *  FROM users LIMIT ? OFFSET ?");
            preparedStatement.setInt(1, size);
            preparedStatement.setInt(2, (page - 1) * size);
            System.out.println("SQL: SELECT * FROM users LIMIT " + size + " OFFSET " + ((page - 1) * size));
            resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                User u = new User();
                System.out.println("Found user: " + resultSet.getString("email"));
                u.setId(resultSet.getInt("user_id"));
                u.setEmail(resultSet.getString("email"));
                u.setFirstName(resultSet.getString("first_name"));
                u.setLastName(resultSet.getString("last_name"));
                u.setRole(resultSet.getString("role"));
                u.setActive(resultSet.getBoolean("is_active"));
                u.setHashedPassword(resultSet.getString("hashed_password"));
                users.add(u);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(preparedStatement);
            this.closeResultSet(resultSet);
            this.closeConnection(connection);
        }
        System.out.println("Returning " + users.size() + " users");
        return users;
    }

    @Override
    public void update(User user) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        //String sql = "UPDATE users SET ime=?, prezime=?, email=?, tip=? WHERE id=?";
        try {
            connection = this.newConnection();
            preparedStatement = connection.prepareStatement("UPDATE users SET first_name=?, last_name=?, email=?, role=? WHERE user_id=?");

            preparedStatement.setString(1, user.getFirstName());
            preparedStatement.setString(2, user.getLastName());
            preparedStatement.setString(3, user.getEmail());
            preparedStatement.setString(4, user.getRole());
            preparedStatement.setInt(5, user.getId());
            preparedStatement.executeUpdate();
        }
        catch (Exception e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(preparedStatement);
            this.closeConnection(connection);
        }
    }

    @Override
    public void setActive(int userId, boolean active){
        String sql = "UPDATE users SET is_active=? WHERE user_id=?";
        Connection connection = null;
        PreparedStatement preparedStatement = null;

        try {
            connection = this.newConnection();

            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setBoolean(1, active);
            preparedStatement.setInt(2, userId);
            preparedStatement.executeUpdate();
        }
        catch (Exception e) {
            e.printStackTrace();
        } finally {
            this.closeStatement(preparedStatement);
            this.closeConnection(connection);
        }
        System.out.println("Setting active user " + userId + " to " + active);
    }
}
