package in.booking.main.dto;

import java.time.LocalDate;

import in.booking.main.entity.BookingStatus;
import lombok.Builder;


@Builder
public class BookingResponse {

    private Long Id;
    private Long userId;
//    private Long rentalId;
    private Long vehicleId;
    private LocalDate bookingDate;
    private LocalDate startDate;
    private LocalDate endDate;
    private double amount;
    private BookingStatus status;
    private boolean paymentDone;
    private Long phoneNo;
    private String govtIdImage;
    private String drivingLicenseImage;
    
	public Long getId() {
		return Id;
	}
	public void setId(Long id) {
		Id = id;
	}
	public Long getUserId() {
		return userId;
	}
	public void setUserId(Long userId) {
		this.userId = userId;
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

    


}