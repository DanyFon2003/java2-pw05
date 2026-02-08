package fr.isen.java2.db.daos;

import java.util.List;

import fr.isen.java2.db.entities.Movie;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import fr.isen.java2.db.entities.Genre;
import fr.isen.java2.db.entities.Movie;

public class MovieDao {

	public List<Movie> listMovies() {
	    List<Movie> movies = new ArrayList<>();
	    String sqlQuery = "SELECT * FROM movie JOIN genre ON movie.genre_id = genre.idgenre";

	    try (
	        Connection connection = DataSourceFactory.getDataSource().getConnection();
	        PreparedStatement statement = connection.prepareStatement(sqlQuery);
	        ResultSet rs = statement.executeQuery();
	    ) {
	        while (rs.next()) {
	            Genre genre = new Genre(
	                rs.getInt("idgenre"),
	                rs.getString("name")
	            );

	            LocalDate releaseDate = null;
	            if (rs.getDate("release_date") != null) {
	                releaseDate = rs.getDate("release_date").toLocalDate();
	            }

	            Movie movie = new Movie(
	                rs.getInt("idmovie"),
	                rs.getString("title"),
	                releaseDate,
	                genre,
	                rs.getInt("duration"),
	                rs.getString("director"),
	                rs.getString("summary")
	            );

	            movies.add(movie);
	        }
	    } catch (SQLException e) {
	        throw new RuntimeException(e);
	    }

	    return movies;
	}


	public List<Movie> listMoviesByGenre(String genreName) {
	    List<Movie> movies = new ArrayList<>();
	    String sqlQuery = "SELECT * FROM movie JOIN genre ON movie.genre_id = genre.idgenre WHERE genre.name = ?";

	    try (
	        Connection connection = DataSourceFactory.getDataSource().getConnection();
	        PreparedStatement statement = connection.prepareStatement(sqlQuery);
	    ) {
	        statement.setString(1, genreName);

	        try (ResultSet rs = statement.executeQuery()) {
	            while (rs.next()) {
	                Genre genre = new Genre(
	                    rs.getInt("idgenre"),
	                    rs.getString("name")
	                );

	                LocalDate releaseDate = null;
	                if (rs.getDate("release_date") != null) {
	                    releaseDate = rs.getDate("release_date").toLocalDate();
	                }

	                Movie movie = new Movie(
	                    rs.getInt("idmovie"),
	                    rs.getString("title"),
	                    releaseDate,
	                    genre,
	                    rs.getInt("duration"),
	                    rs.getString("director"),
	                    rs.getString("summary")
	                );

	                movies.add(movie);
	            }
	        }
	    } catch (SQLException e) {
	        throw new RuntimeException(e);
	    }

	    return movies;
	}

	

	public Movie addMovie(Movie movie) {
	    String sqlQuery = "INSERT INTO movie(title, release_date, genre_id, duration, director, summary) VALUES (?, ?, ?, ?, ?, ?)";

	    try (
	        Connection connection = DataSourceFactory.getDataSource().getConnection();
	        PreparedStatement statement = connection.prepareStatement(sqlQuery, Statement.RETURN_GENERATED_KEYS);
	    ) {
	        statement.setString(1, movie.getTitle());
	        statement.setDate(2, java.sql.Date.valueOf(movie.getReleaseDate()));
	        statement.setInt(3, movie.getGenre().getId());
	        statement.setInt(4, movie.getDuration());
	        statement.setString(5, movie.getDirector());
	        statement.setString(6, movie.getSummary());

	        statement.executeUpdate();

	        try (ResultSet keys = statement.getGeneratedKeys()) {
	            if (keys.next()) {
	                int id = keys.getInt(1);
	                return new Movie(
	                    id,
	                    movie.getTitle(),
	                    movie.getReleaseDate(),
	                    movie.getGenre(),
	                    movie.getDuration(),
	                    movie.getDirector(),
	                    movie.getSummary()
	                );
	            }
	        }

	        throw new RuntimeException("No generated key returned for movie insert.");
	    } catch (SQLException e) {
	        throw new RuntimeException(e);
	    }
	}

}
