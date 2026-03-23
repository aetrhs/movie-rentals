package ie.tus.eng.rent.model;

import java.time.LocalDate;

import ie.tus.eng.rent.movies.Movie;

public class RentalResponse {
	private Long id;
	private String custName;
	private Movie movie;
	private LocalDate rentalDate;
	private String status;
	
	public RentalResponse() {
		super();
	}

	public RentalResponse(Rental rental, Movie movie) {
		super();
		this.id = rental.getId();
		this.custName = rental.getCustName();
		this.movie = movie;
		this.rentalDate = rental.getRentalDate();
		this.status = rental.getStatus();
	}

	public Long getRentalId() {
		return id;
	}

	public void setRentalId(Long id) {
		this.id = id;
	}

	public String getCustName() {
		return custName;
	}

	public void setCustName(String custName) {
		this.custName = custName;
	}

	public Movie getMovie() {
		return movie;
	}

	public void setMovie(Movie movie) {
		this.movie = movie;
	}

	public LocalDate getRentalDate() {
		return rentalDate;
	}

	public void setRentalDate(LocalDate rentalDate) {
		this.rentalDate = rentalDate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	@Override
	public String toString() {
		return "RentalResponse [id=" + id + ", custName=" + custName + ", movie=" + movie + ", rentalDate=" + rentalDate
				+ ", status=" + status + "]";
	}
	
}
