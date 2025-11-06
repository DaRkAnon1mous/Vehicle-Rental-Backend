package in.rental.main.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import in.rental.main.entity.Rental;

public interface RentalRepository extends JpaRepository<Rental, Long>{

}
