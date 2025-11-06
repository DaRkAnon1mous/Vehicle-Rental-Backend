package in.auth.main.dto;

import in.auth.main.entity.Role;

public class UserDTO {

    private String name;
    private String email;
    private String password;
    private boolean isLender;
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
	public boolean isLender() {
		return isLender;
	}
	public void setLender(boolean isLender) {
		this.isLender = isLender;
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
    
    
}
