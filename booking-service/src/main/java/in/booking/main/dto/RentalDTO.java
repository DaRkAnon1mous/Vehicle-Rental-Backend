package in.booking.main.dto;

import java.time.LocalDate;

public class RentalDTO {
	private Long id; 
	private LocalDate rentalStart;

    private LocalDate rentalEnd;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

}
