package ie.tus.eng.rent.controller;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import ie.tus.eng.rent.model.Rental;
import ie.tus.eng.rent.model.RentalResponse;
import ie.tus.eng.rent.movies.Movie;
import ie.tus.eng.rent.movies.MovieClient;
import ie.tus.eng.rent.repository.RentalRepository;

@RestController
@RequestMapping("/rentals")
@CrossOrigin(origins = "*", exposedHeaders = { "ETag" })
public class RentalController {
	private final RentalRepository repository;
	private MovieClient movieClient;

	public RentalController(RentalRepository repository, MovieClient movieClient) {
		super();
		this.repository = repository;
		this.movieClient = movieClient;
	}
	
	@GetMapping
	public ResponseEntity<List<Rental>> getAllRentals() {
		List<Rental> rentals = repository.findAll();

		return ResponseEntity.ok()
				.cacheControl(CacheControl.maxAge(0, TimeUnit.SECONDS).mustRevalidate())
				.body(rentals);
	}

	@GetMapping("/{id}")
	public ResponseEntity<RentalResponse> getOneRental(@PathVariable long id) {
		Optional<Rental> rental = repository.findById(id);

		if (rental.isEmpty()) {
			System.out.println("Rental not found in database");
			return ResponseEntity.notFound().build();
		} else {
			Movie movie = movieClient.findByMovieId(rental.get().getMovieId());
			RentalResponse rentalResponse = new RentalResponse(rental.get(), movie);
			return ResponseEntity.ok(rentalResponse);
		}
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteRental(@PathVariable long id) {
		Optional<Rental> rental = repository.findById(id);

		if (rental.isEmpty()) {
			System.out.println("Rental not found in database");
			return ResponseEntity.notFound().build();
		} else {
			repository.deleteById(id);
			return ResponseEntity.noContent().build();
		}
	}

	@DeleteMapping
	public ResponseEntity<Void> deleteAllRentals() {
		repository.deleteAll();
		return ResponseEntity.noContent().build();
	}

	@PostMapping
	public ResponseEntity<Rental> createRental(@RequestBody Rental rental) {
		Movie movie = movieClient.findByMovieId(rental.getMovieId());
		if (movie == null) {
			System.out.println("Movie not found");
			return ResponseEntity.notFound().build();
		}

		if (!movie.getAvailability()) {
			System.out.println("Movie is not available for rent");
			return ResponseEntity.status(409).build();
		}

		Rental savedRental = repository.save(rental);
		
		movie.setAvailability(false);
		movieClient.updateMovieAvailability(movie.getMovieId(), false);
		System.out.println("new rental for movieId = " + movie.getMovieId() + " with status =  + movie.getAvailability());");

		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}").buildAndExpand(savedRental.getId()).toUri();

		return ResponseEntity.created(location).body(savedRental);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Rental> editRental(@RequestBody Rental rental, @PathVariable Long id) {
		if (repository.findById(id).isPresent()) {

			// need to see if the movieId got changed, need to update the movie availability
			Rental currentRental = repository.findById(id).get();
			Long currentMovieId = currentRental.getMovieId();
			Long newMovieId = rental.getMovieId();

			System.out.println("currentMovieId = " + currentMovieId);
			System.out.println("newMovieId = " + newMovieId);
			if (!currentMovieId.equals(newMovieId) && newMovieId != null) {
				Movie newMovie = movieClient.findByMovieId(newMovieId);

				if (newMovie == null || !newMovie.getAvailability()) {
					return ResponseEntity.status(409).build();
				}

				movieClient.updateMovieAvailability(newMovieId, false);
				if (currentMovieId != null) movieClient.updateMovieAvailability(currentMovieId, true);
			}

			// edit rental details like normal
			rental.setId(id);
			repository.saveAndFlush(rental);
			System.out.println("Rent details edited!");

			if (rental.getStatus().equalsIgnoreCase("Returned")) {
				if (rental.getMovieId() != null) {
					movieClient.updateMovieAvailability(rental.getMovieId(), true);
					System.out.println("movieId = " + rental.getMovieId() + " is now available");
				} else {
					System.out.println("movieId is null");
				}
			}
			return ResponseEntity.ok(rental);
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	
	
}
