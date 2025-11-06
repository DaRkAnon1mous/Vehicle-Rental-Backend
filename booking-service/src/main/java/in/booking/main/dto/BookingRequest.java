package in.booking.main.dto;

import java.time.LocalDate;

import org.springframework.web.multipart.MultipartFile;

public class BookingRequest {

    private Long rentalId;      // optional
    private Long vehicleId;     // optional
    private LocalDate startDate;
    private LocalDate endDate;
    private double amount;
    private Long phoneNo;
    private MultipartFile govtIdImage;
    private MultipartFile drivingLicenseImage;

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

	public MultipartFile getGovtIdImage() {
		return govtIdImage;
	}

	public void setGovtIdImage(MultipartFile govtIdImage) {
		this.govtIdImage = govtIdImage;
	}

	public MultipartFile getDrivingLicenseImage() {
		return drivingLicenseImage;
	}

	public void setDrivingLicenseImage(MultipartFile drivingLicenseImage) {
		this.drivingLicenseImage = drivingLicenseImage;
	}

	public Long getPhoneNo() {
		return phoneNo;
	}

	public void setPhoneNo(Long phoneNo) {
		this.phoneNo = phoneNo;
	}



//	public BookingRequest(Long rentalId, Long vehicleId, LocalDate startDate, LocalDate endDate, double amount) {
//		super();
//		this.rentalId = rentalId;
//		this.vehicleId = vehicleId;
//		this.startDate = startDate;
//		this.endDate = endDate;
//		this.amount = amount;
//	}
//	
	
}
