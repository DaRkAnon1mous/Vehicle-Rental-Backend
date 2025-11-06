package in.booking.main.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bookings")
//@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private Long rentalId;    // for renter-provided vehicle
    
    private Long vehicleId;   // for admin-listed vehicle
    
    private LocalDate bookingDate;

    private LocalDate startDate;

    private LocalDate endDate;

    private double amount;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    private boolean paymentDone;
    private String govtIdImage;
    private String drivingLicenseImage;
    private Long phoneNo;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Long getRentalId() {
		return rentalId;
	}

	public void setRentalId(Long rentalId) {
		this.rentalId = rentalId;
	}

	public Long getVehicleId() {
		return vehicleId;
	}

	public void setVehicleId(Long vehicleId) {
		this.vehicleId = vehicleId;
	}

	public LocalDate getBookingDate() {
		return bookingDate;
	}

	public void setBookingDate(LocalDate bookingDate) {
		this.bookingDate = bookingDate;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public double getAmount() {
		return amount;
	}

	public void setAmount(double amount) {
		this.amount = amount;
	}

	public BookingStatus getStatus() {
		return status;
	}

	public void setStatus(BookingStatus status) {
		this.status = status;
	}

	public boolean isPaymentDone() {
		return paymentDone;
	}

	public void setPaymentDone(boolean paymentDone) {
		this.paymentDone = paymentDone;
	}

	public String getGovtIdImage() {
		return govtIdImage;
	}

	public void setGovtIdImage(String govtIdImage) {
		this.govtIdImage = govtIdImage;
	}

	public String getDrivingLicenseImage() {
		return drivingLicenseImage;
	}

	public void setDrivingLicenseImage(String drivingLicenseImage) {
		this.drivingLicenseImage = drivingLicenseImage;
	}

	public Long getPhoneNo() {
		return phoneNo;
	}

	public void setPhoneNo(Long phoneNo) {
		this.phoneNo = phoneNo;
	}



//	public Booking(Long id, Long userId, Long rentalId, Long vehicleId, LocalDate bookingDate, LocalDate startDate,
//			LocalDate endDate, double amount, BookingStatus status, boolean paymentDone) {
//		super();
//		this.id = id;
//		this.userId = userId;
//		this.rentalId = rentalId;
//		this.vehicleId = vehicleId;
//		this.bookingDate = bookingDate;
//		this.startDate = startDate;
//		this.endDate = endDate;
//		this.amount = amount;
//		this.status = status;
//		this.paymentDone = paymentDone;
//	}

    

    
    
    
}