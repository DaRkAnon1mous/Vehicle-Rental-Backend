
//Data Transfer Object(DTO)
package in.sp.main.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import in.sp.main.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
	private Long id;
	private String name;
    private String email;
    private String password;
    
    @JsonProperty("isLender")

    private boolean isRenter;
    private Role role;
    
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}

	public boolean isRenter() {
		return isRenter;
	}
	public void setRenter(boolean isRenter) {
		this.isRenter = isRenter;
	}

	public Role getRole() {
		return role;
	}
	public void setRole(Role role) {
		this.role = role;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}

    

}
