package ie.tus.eng.rent.movies;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "movie-service", url = "${movie.service.url}")
public interface MovieClient {
	@GetMapping("/movies/{movieId}")
	Movie findByMovieId(@PathVariable long movieId);

	@PutMapping("/movies/{id}/availability")
  void updateMovieAvailability(@PathVariable("id") Long id, @RequestParam("status") boolean status);

}
