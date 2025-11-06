package in.payment.main.util;

import org.apache.commons.codec.binary.Hex;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class RazorpayUtil {

	public static boolean isSignatureValid(String orderId, String paymentId, String razorpaySignature, String secret) {
	    try {
	        String data = orderId + "|" + paymentId;
	        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
	        SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
	        sha256_HMAC.init(secret_key);

	        byte[] hash = sha256_HMAC.doFinal(data.getBytes());
	        String generatedSignature = new String(Hex.encodeHex(hash)); // HEX encoding

	        return generatedSignature.equals(razorpaySignature);
	    } catch (Exception e) {
	        return false;
	    }
	}
}