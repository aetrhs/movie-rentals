package ie.tus.eng.rent.movies;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "movie-service", url = "${movie.service.url}")
public interface MovieClient {
	@GetMapping("/movies/{movieId}")
	Movie findByMovieId(@PathVariable long movieId);
}
