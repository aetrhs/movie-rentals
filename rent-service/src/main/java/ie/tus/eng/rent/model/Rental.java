package ie.tus.eng.rent.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "rentals")
public class Rental {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false)
	private String custName;
	
	@Column(nullable = false)
	private Long movieId;
	
	@Column(nullable = false)
	private LocalDate rentalDate;
	
	@Column(nullable = false)
	private String status;

	public Rental(Long id, String custName, Long movieId, LocalDate rentalDate, String status) {
		super();
		this.id = id;
		this.custName = custName;
		this.movieId = movieId;
		this.rentalDate = rentalDate;
		this.status = status;
	}

	public Rental() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCustName() {
		return custName;
	}

	public void setCustName(String custName) {
		this.custName = custName;
	}

	public Long getMovieId() {
		return movieId;
	}

	public void setMovieId(Long movieId) {
		this.movieId = movieId;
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
		return "Rental [id=" + id + ", custName=" + custName + ", movieId=" + movieId + ", rentalDate=" + rentalDate
				+ ", status=" + status + "]";
	}
	
	
}
