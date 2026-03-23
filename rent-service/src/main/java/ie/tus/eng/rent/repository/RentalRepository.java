package ie.tus.eng.rent.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ie.tus.eng.rent.model.Rental;

public interface RentalRepository extends JpaRepository<Rental, Long>{

}
