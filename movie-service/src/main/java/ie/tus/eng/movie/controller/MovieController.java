package ie.tus.eng.movie.controller;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import ie.tus.eng.movie.model.Movie;
import ie.tus.eng.movie.repository.MovieRepository;

@RestController
@RequestMapping("/movies")
@CrossOrigin(origins = "*")
public class MovieController {
	private final MovieRepository repository;

	public MovieController(MovieRepository repository) {
		this.repository = repository;
	}
	
	@GetMapping
	public List<Movie> retrieveAllMovies() {
		return repository.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Movie> retrieveOneMovie(@PathVariable long id) {
		Optional<Movie> movie = repository.findById(id);
		if (movie.isEmpty()) {
			System.out.println("Movie not found in database");
			return ResponseEntity.notFound().build();
		} else {
			return ResponseEntity.ok(movie.get());
		}
	}


	@PostMapping
	public ResponseEntity<Movie> createMovie(@RequestBody Movie movie) {
		Movie savedMovie = repository.save(movie);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
				.buildAndExpand(savedMovie.getMovieId()).toUri();
		return ResponseEntity.created(location).build();
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteMovie(@PathVariable long id) {
		Optional<Movie> movie = repository.findById(id);
		if (movie.isPresent()) {
			repository.deleteById(id);
			System.out.println("Movie deleted!");
			return ResponseEntity.noContent().build();
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	@DeleteMapping
	public ResponseEntity<Void> deleteAllMovies() {
		repository.deleteAll();
		return ResponseEntity.noContent().build();
	}

	@PutMapping("/{movieId}")
	public ResponseEntity<Movie> editMovie(@PathVariable Long movieId, @RequestBody Movie movie) {
		if (repository.findById(movieId).isPresent()) {
			movie.setMovieId(movieId);
			repository.saveAndFlush(movie);
			System.out.println("Movie edited!");
			return ResponseEntity.ok(movie);
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	@PutMapping("/{id}/availability")
	public ResponseEntity<Void> updateAvailability(@PathVariable Long id, @RequestParam boolean status) {
		if (repository.findById(id).isPresent()) {
			Movie movie = repository.findById(id).get();
			movie.setAvailability(status);
			repository.saveAndFlush(movie);
			System.out.println("status edited!");
			return ResponseEntity.ok().build();
		} else {
			return ResponseEntity.notFound().build();
		}
	}

}
