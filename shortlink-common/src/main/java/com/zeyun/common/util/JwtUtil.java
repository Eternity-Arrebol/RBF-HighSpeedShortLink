package com.zeyun.common.util;

import cn.hutool.json.JSONException;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
public class JwtUtil {
	private static final String ISSUER = "admin";
	private static final long DEFAULT_EXPIRE_MILLIS = TimeUnit.DAYS.toMillis(2);
	private static final long CLOCK_SKEW_SECONDS = 30;
	private static final DateTimeFormatter LEGACY_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	/**
	 * 生成token
	 *
	 * @param userId 用户id
	 * @return jwt token
	 */
	public static String generateToken(String userId, String username) {
		return generateTokenInternal(userId, username, DEFAULT_EXPIRE_MILLIS);
	}

	/**
	 * 生成自定义过期时间的token
	 *
	 * @param userId 用户id
	 * @return jwt token
	 */
	public static String generateToken(String userId, long expireTime, TimeUnit timeUnit) {
		long expireMillis = timeUnit.toMillis(expireTime);
		return generateTokenInternal(userId, null, expireMillis);
	}

	/**
	 * 解析token
	 *
	 * @param token token
	 * @return JSONObject对象包含payload信息
	 */
	public static JSONObject parseToken(String token) throws JSONException {
		try {
			String normalizedToken = normalizeToken(token);
			return parseAndVerify(normalizedToken).payload();
		} catch (Exception e) {
			throw new JSONException(e);
		}
	}

	/**
	 * 检查token是否有效
	 *
	 * @param token token
	 * @return 拆箱中要避免空指针异常
	 */
	public static Boolean verifyToken(String token) throws JSONException, NumberFormatException {
		try {
			String normalizedToken = normalizeToken(token);
			VerifiedJwt verifiedJwt = parseAndVerify(normalizedToken);
			JSONObject payload = verifiedJwt.payload();

			String issuer = payload.getStr("iss");
			if (!Objects.equals(ISSUER, issuer)) {
				return false;
			}

			long nowSeconds = Instant.now().getEpochSecond();

			Object exp = payload.get("exp");
			if (exp != null) {
				long expSeconds = parseEpochSeconds(exp);
				if (nowSeconds > (expSeconds + CLOCK_SKEW_SECONDS)) {
					return false;
				}
			}

			Object nbf = payload.get("nbf");
			if (nbf != null) {
				long nbfSeconds = parseEpochSeconds(nbf);
				if (nowSeconds + CLOCK_SKEW_SECONDS < nbfSeconds) {
					return false;
				}
			}

			return true;
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * 根据token解析出payload中的id
	 *
	 * @param token token
	 * @return userId
	 * @throws JSONException json解析异常
	 */
	public static String parseTokenId(String token) throws JSONException {
		JSONObject entries = parseToken(token);
		Object uid = entries.get("uid");
		return uid == null ? null : uid.toString();
	}

	private static String generateTokenInternal(String userId, String username, long expireMillis) {
		String uuid = UUID.randomUUID().toString().replace("-", "");
		long nowSeconds = Instant.now().getEpochSecond();
		long expSeconds = Instant.now().plusMillis(expireMillis).getEpochSecond();

		JSONObject payload = new JSONObject();
		payload.putOnce("iss", ISSUER);
		payload.putOnce("uuid", uuid);
		Object uidValue = userId;
		try {
			uidValue = Long.parseLong(userId);
		} catch (Exception ignored) {
		}
		payload.putOnce("uid", uidValue);
		if (username != null) {
			payload.putOnce("username", username);
		}
		payload.putOnce("iat", nowSeconds);
		payload.putOnce("nbf", nowSeconds);
		payload.putOnce("exp", expSeconds);

		JSONObject header = new JSONObject();
		header.putOnce("alg", "HS256");
		header.putOnce("typ", "JWT");

		String headerB64 = base64UrlEncode(header.toString().getBytes(StandardCharsets.UTF_8));
		String payloadB64 = base64UrlEncode(payload.toString().getBytes(StandardCharsets.UTF_8));
		String signingInput = headerB64 + "." + payloadB64;
		String signatureB64 = base64UrlEncode(hmacSha256(signingInput.getBytes(StandardCharsets.UTF_8), secretKeyBytes()));
		return signingInput + "." + signatureB64;
	}

	private static VerifiedJwt parseAndVerify(String token) {
		String[] parts = token.split("\\.");
		if (parts.length != 3) {
			throw new IllegalArgumentException("Invalid JWT format");
		}

		String headerJson = new String(base64UrlDecode(parts[0]), StandardCharsets.UTF_8);
		JSONObject header = JSONUtil.parseObj(headerJson);
		String alg = header.getStr("alg");
		if (!Objects.equals("HS256", alg)) {
			throw new IllegalArgumentException("Unsupported alg");
		}

		String payloadJson = new String(base64UrlDecode(parts[1]), StandardCharsets.UTF_8);
		JSONObject payload = JSONUtil.parseObj(payloadJson);

		String signingInput = parts[0] + "." + parts[1];
		byte[] expectedSig = hmacSha256(signingInput.getBytes(StandardCharsets.UTF_8), secretKeyBytes());
		byte[] actualSig = base64UrlDecode(parts[2]);
		if (!MessageDigest.isEqual(expectedSig, actualSig)) {
			throw new IllegalArgumentException("JWT signature invalid");
		}

		return new VerifiedJwt(header, payload);
	}

	private static String normalizeToken(String token) {
		if (token == null) {
			return null;
		}
		String trimmed = token.trim();
		if (trimmed.regionMatches(true, 0, "Bearer ", 0, "Bearer ".length())) {
			return trimmed.substring("Bearer ".length()).trim();
		}
		return trimmed;
	}

	private static String base64UrlEncode(byte[] bytes) {
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	private static byte[] base64UrlDecode(String value) {
		return Base64.getUrlDecoder().decode(value);
	}

	private static byte[] hmacSha256(byte[] data, byte[] secret) {
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(secret, "HmacSHA256"));
			return mac.doFinal(data);
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private static byte[] secretKeyBytes() {
		String secret = System.getProperty("shortlink.jwt.secret");
		if (secret == null || secret.isBlank()) {
			secret = System.getenv("SHORTLINK_JWT_SECRET");
		}
		if (secret == null || secret.isBlank()) {
			secret = "zeran";
		}
		return secret.getBytes(StandardCharsets.UTF_8);
	}

	private static long parseEpochSeconds(Object value) {
		if (value instanceof Number number) {
			long n = number.longValue();
			return n > 1_000_000_000_000L ? n / 1000 : n;
		}
		String raw = value.toString();
		if (raw.chars().allMatch(Character::isDigit)) {
			long n = Long.parseLong(raw);
			return n > 1_000_000_000_000L ? n / 1000 : n;
		}
		try {
			return Instant.parse(raw).getEpochSecond();
		} catch (Exception ignored) {
		}
		LocalDateTime dt = LocalDateTime.parse(raw, LEGACY_DATE_TIME_FORMATTER);
		return dt.atZone(ZoneId.systemDefault()).toEpochSecond();
	}

	private record VerifiedJwt(JSONObject header, JSONObject payload) {
	}
}
