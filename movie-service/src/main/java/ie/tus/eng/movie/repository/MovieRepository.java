package ie.tus.eng.movie.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ie.tus.eng.movie.model.Movie;

public interface MovieRepository extends JpaRepository<Movie, Long>{
	Movie findByMovieId(Long movieId);
}
