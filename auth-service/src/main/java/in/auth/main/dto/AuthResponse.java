package in.auth.main.dto;

public class AuthResponse {

    private String token;
    private String role;
    private Long userId;
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		this.role = role;
	}
	public Long getUserId() {
		return userId;
	}
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	public AuthResponse(String token, String role, Long userId) {
		super();
		this.token = token;
		this.role = role;
		this.userId = userId;
	}
    
}
