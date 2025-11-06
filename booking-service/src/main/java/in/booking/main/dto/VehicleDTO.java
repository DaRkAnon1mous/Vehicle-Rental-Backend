package in.booking.main.dto;

public class VehicleDTO {
    private Long id;  
    private Long ownerId;
    private Double pricePerDay;
    private String ownerRole;

    // Constructors
    public VehicleDTO() {}

    public VehicleDTO(Long id, Long ownerId) {
        this.id = id;
        this.ownerId = ownerId;
    }

    // Getters & Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

	public Double getPricePerDay() {
		return pricePerDay;
	}

	public void setPricePerDay(Double pricePerDay) {
		this.pricePerDay = pricePerDay;
	}

	public String getOwnerRole() {
		return ownerRole;
	}

	public void setOwnerRole(String ownerRole) {
		this.ownerRole = ownerRole;
	}
}
