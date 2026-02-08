package fr.isen.java2.db.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import fr.isen.java2.db.entities.Genre;

public class GenreDao {

	/**
	 * Gets all the genres stored in the database
	 * 
	 * @return a list of genres
	 */
	public List<Genre> listGenres() {
	    List<Genre> genres = new ArrayList<>();

	    String sqlQuery = "SELECT * FROM genre";

	    // the try opens the conection, does the query, in the while places the information in the arraylist, and closes the conection
	    
	    try (
	        Connection connection = DataSourceFactory.getDataSource().getConnection();
	        PreparedStatement statement = connection.prepareStatement(sqlQuery);
	        ResultSet resultSet = statement.executeQuery();
	    ) {
	        while (resultSet.next()) {
	            Genre genre = new Genre(
	                resultSet.getInt("idgenre"),
	                resultSet.getString("name")
	            );
	            genres.add(genre);
	        }
	    } catch (SQLException e) {
	        throw new RuntimeException(e);
	    }

	    return genres;
	}
	
	/**
	 * this method searchs and returns the genre by its name
	 * 
	 * @param name the name of the genre
	 * @return the genre found or null if it does not exist
	 */
	public Genre getGenre(String name) {

		String sqlQuery = "SELECT * FROM genre WHERE name = ?";

	    try (
	        Connection connection = DataSourceFactory.getDataSource().getConnection();
	        PreparedStatement statement = connection.prepareStatement(sqlQuery);
	    ) {
	        statement.setString(1, name);

	        try (ResultSet resultSet = statement.executeQuery()) {
	            if (resultSet.next()) {
	                return new Genre(
	                    resultSet.getInt("idgenre"),
	                    resultSet.getString("name")
	                );
	            }
	        }

	    } catch (SQLException e) {
	        throw new RuntimeException(e);
	    }

	    return null;
	}

	/**
	 * insert to the databse the item 
	 * 
	 * @param name the name of the item in a string
	 */
	public void addGenre(String name) {

		String sqlQuery = "INSERT INTO genre(name) VALUES (?)";

	    try (
	        Connection connection = DataSourceFactory.getDataSource().getConnection();
	        PreparedStatement statement = connection.prepareStatement(sqlQuery);
	    ) {
	        statement.setString(1, name);
	        statement.executeUpdate();
	    } catch (SQLException e) {
	        throw new RuntimeException(e);
	    }
		
	}
}
