package in.sp.main.dto;

public class AuthResponse {
    private String token;
    private String role;
	private Long userId;

    public AuthResponse(String token, String role,Long userId) {
        this.token = token;
        this.role = role;
        this.userId = userId;
    }

    public Long getUserId() {
		return userId;
	}

	public String getToken() {
        return token;
    }

    public String getRole() {
        return role;
    }
}