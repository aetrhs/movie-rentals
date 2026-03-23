package ie.tus.eng.rent.controller;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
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
public class RentalController {
	private final RentalRepository repository;
	private MovieClient movieClient;
	
	public RentalController(RentalRepository repository, MovieClient movieClient) {
		super();
		this.repository = repository;
		this.movieClient = movieClient;
	}
	
	@GetMapping
	public List<Rental> getAllRentals(){
		return repository.findAll();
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
	public ResponseEntity<Rental> createRental(@RequestBody Rental rental, Movie movie) {

		Rental savedRental = repository.save(rental);
		
		movie.setAvailability(false);
		System.out.println("movie ID = " + movie.getMovieId());
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
				.buildAndExpand(savedRental.getId()).toUri();
		return ResponseEntity.created(location).build();
	}

	@PutMapping("/{id}")
	public ResponseEntity<Rental> editRental(@RequestBody Rental rental, @PathVariable Long id) {
		if (repository.findById(id).isPresent()) {
			rental.setMovieId(id);
			repository.saveAndFlush(rental);
			System.out.println("Rent details edited!");
			return ResponseEntity.ok(rental);
		} else {
			return ResponseEntity.notFound().build();
		}
	}
	
	
	
}
