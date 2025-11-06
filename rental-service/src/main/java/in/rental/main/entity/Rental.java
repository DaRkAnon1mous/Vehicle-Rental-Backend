package in.rental.main.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "rentals")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long renterId; // user making the rental

    private Long vehicleId; // rented vehicle

    private LocalDate rentalStart;

    private LocalDate rentalEnd;

    private Double pricePerDay;

    @Enumerated(EnumType.STRING)
    private RentalStatus status;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getRenterId() {
		return renterId;
	}

	public void setRenterId(Long renterId) {
		this.renterId = renterId;
	}

	public Long getVehicleId() {
		return vehicleId;
	}

	public void setVehicleId(Long vehicleId) {
		this.vehicleId = vehicleId;
	}

	public LocalDate getRentalStart() {
		return rentalStart;
	}

	public void setRentalStart(LocalDate rentalStart) {
		this.rentalStart = rentalStart;
	}

	public LocalDate getRentalEnd() {
		return rentalEnd;
	}

	public void setRentalEnd(LocalDate rentalEnd) {
		this.rentalEnd = rentalEnd;
	}

	public RentalStatus getStatus() {
		return status;
	}

	public void setStatus(RentalStatus status) {
		this.status = status;
	}

	public Double getPricePerDay() {
		return pricePerDay;
	}

	public void setPricePerDay(Double pricePerDay) {
		this.pricePerDay = pricePerDay;
	}
    
    

    // getters, setters, constructors
}
