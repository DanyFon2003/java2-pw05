package fr.isen.java2.db.daos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.isen.java2.db.entities.Genre;
import fr.isen.java2.db.entities.Movie;

public class MovieDaoTestCase {
	@BeforeEach
	public void initDb() throws Exception {
		Connection connection = DataSourceFactory.getDataSource().getConnection();
		Statement stmt = connection.createStatement();
		stmt.executeUpdate(
				"CREATE TABLE IF NOT EXISTS genre (idgenre INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT , name VARCHAR(50) NOT NULL);");
		stmt.executeUpdate(
				"CREATE TABLE IF NOT EXISTS movie (\r\n"
				+ "  idmovie INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,\r\n" + "  title VARCHAR(100) NOT NULL,\r\n"
				+ "  release_date DATETIME NULL,\r\n" + "  genre_id INT NOT NULL,\r\n" + "  duration INT NULL,\r\n"
				+ "  director VARCHAR(100) NOT NULL,\r\n" + "  summary MEDIUMTEXT NULL,\r\n"
				+ "  CONSTRAINT genre_fk FOREIGN KEY (genre_id) REFERENCES genre (idgenre));");
		stmt.executeUpdate("DELETE FROM movie");
		stmt.executeUpdate("DELETE FROM genre");
		stmt.executeUpdate("DELETE FROM sqlite_sequence WHERE name='movie'");
		stmt.executeUpdate("DELETE FROM sqlite_sequence WHERE name='genre'");
		stmt.executeUpdate("INSERT INTO genre(idgenre,name) VALUES (1,'Drama')");
		stmt.executeUpdate("INSERT INTO genre(idgenre,name) VALUES (2,'Comedy')");
		stmt.executeUpdate("INSERT INTO movie(idmovie,title, release_date, genre_id, duration, director, summary) "
				+ "VALUES (1, 'Title 1', '2015-11-26 12:00:00.000', 1, 120, 'director 1', 'summary of the first movie')");
		stmt.executeUpdate("INSERT INTO movie(idmovie,title, release_date, genre_id, duration, director, summary) "
				+ "VALUES (2, 'My Title 2', '2015-11-14 12:00:00.000', 2, 114, 'director 2', 'summary of the second movie')");
		stmt.executeUpdate("INSERT INTO movie(idmovie,title, release_date, genre_id, duration, director, summary) "
				+ "VALUES (3, 'Third title', '2015-12-12 12:00:00.000', 2, 176, 'director 3', 'summary of the third movie')");
		stmt.close();
		connection.close();
	}
	
	 @Test
	 public void shouldListMovies() {
		  MovieDao movieDao = new MovieDao();

		    List<Movie> movies = movieDao.listMovies();

		    assertThat(movies).hasSize(3);

		    assertThat(movies)
		        .extracting(Movie::getTitle)
		        .containsExactlyInAnyOrder(
		            "Title 1",
		            "My Title 2",
		            "Third title"
		        );

		    assertThat(movies)
		        .extracting(m -> m.getGenre().getName())
		        .containsExactlyInAnyOrder(
		            "Drama",
		            "Comedy",
		            "Comedy"
		        );

		    assertThat(movies).allSatisfy(movie -> {
		        assertThat(movie.getId()).isNotNull();
		        assertThat(movie.getReleaseDate()).isNotNull();
		        assertThat(movie.getGenre()).isNotNull();
		    });
	 }
	
	 @Test
	 public void shouldListMoviesByGenre() {
		 MovieDao movieDao = new MovieDao();

			List<Movie> movies = movieDao.listMoviesByGenre("Comedy");

			assertThat(movies).hasSize(2);
			assertThat(movies)
				.extracting(Movie::getTitle)
				.containsExactlyInAnyOrder("My Title 2", "Third title");

			assertThat(movies).allSatisfy(m -> {
				assertThat(m.getGenre()).isNotNull();
				assertThat(m.getGenre().getName()).isEqualTo("Comedy");
			});
	 }
	
	 @Test
	 public void shouldAddMovie() throws Exception {
		 MovieDao movieDao = new MovieDao();

			Genre comedy = new Genre(2, "Comedy");
			Movie toAdd = new Movie(
				"New Movie",
				LocalDate.of(2020, 1, 2),
				comedy,
				95,
				"New Director",
				"New summary"
			);

			Movie created = movieDao.addMovie(toAdd);

			assertThat(created).isNotNull();
			assertThat(created.getId()).isNotNull();

			assertThat(created.getId()).isEqualTo(4);

			assertThat(created.getTitle()).isEqualTo("New Movie");
			assertThat(created.getReleaseDate()).isEqualTo(LocalDate.of(2020, 1, 2));
			assertThat(created.getDuration()).isEqualTo(95);
			assertThat(created.getDirector()).isEqualTo("New Director");
			assertThat(created.getSummary()).isEqualTo("New summary");
			assertThat(created.getGenre().getId()).isEqualTo(2);
			assertThat(created.getGenre().getName()).isEqualTo("Comedy");


			List<Movie> all = movieDao.listMovies();
			assertThat(all).hasSize(4);
			assertThat(all).extracting(Movie::getTitle).contains("New Movie");
	 }
}
