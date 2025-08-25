package com.example.sbre.jwt;


import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;


@Service
public class JwtService {

	/* 토큰의 만료 시간 저장 변수( 단위 : ms) */
	static final long EXPIRATIONTIME = 24 * 60 * 60 * 1000;
	
	/* 토큰 타입(응답 헤더에 사용될 접두어) */
	static final String PREFIX = "Bearer ";
	
	/* 임시 서명 키 				
	 * 자동으로 서버 실행시 랜덤으로 일렬번호가 생김 */
	static final SecretKey KEY = Jwts.SIG.HS256.key().build();
								// SIG.HS256은 알고리즘
	
	// 권한 관련 클레임 키
	static final String ROLES_CLAIM = "roles";
	
	/*  토큰 생성 메서드 */
	public String createToken(String username, Collection<? extends GrantedAuthority> authorities) {
		Date now = new Date();
		// 현재 시간에서 토큰 만료 시간을 더해서 만료 시간이 지났을때의 시간을 담음
		Date exp = new Date(now.getTime() + EXPIRATIONTIME);
		// 한 사람에게 여러 권한이 있을 수 있기 때문에 List로 만듦
		List<String> roles = (authorities == null) ? List.of() : authorities.stream().map(GrantedAuthority::getAuthority).toList();
							// sub  				lat				exp				서명 			커스텀 클레임			마무리
		return Jwts.builder().subject(username).issuedAt(now).expiration(exp).signWith(KEY).claim(ROLES_CLAIM, roles).compact();
	}
	
	/* 요청 객체에서 헤더에 Authorization에 있는 토큰을 추출하는 메서드 */
	public String resolveToken(HttpServletRequest request) {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		if(header != null && header.startsWith(PREFIX)) {
			return header.substring(PREFIX.length()).trim();
		}
		return null;
	}
	
	/*  토큰 유효성 검사하는 메서드 */
	public boolean validate(String token) {
		if(token == null || token.isBlank()) {
			return false;
		}
		try {
			Jwts.parser()
				.verifyWith(KEY) // 서명 지정
				.clockSkewSeconds(30) // 30초 오차는 허용
				.build()
				.parseSignedClaims(token); // 검증

			return true;
		} catch(ExpiredJwtException e) {
			return false; // 만료
		} catch(JwtException e) {
			return false; // 서명, 형식 등등 검증 실패
		} catch (Exception e) {
			return false; // 기타
		}
	}
	/* 토큰에서 subject(uesrname) 꺼내주는 메서드 */
	public String getUsername(String token) {
		Claims claims = Jwts.parser()
							.verifyWith(KEY)
							.build()
							.parseSignedClaims(token)
							.getPayload();
		return claims.getSubject();
	}
	
	/* 토큰에서 권한 (role) 꺼내주는 메서드 */
	public List<? extends GrantedAuthority> getAuthorities(String token) {
		Claims claims = Jwts.parser()
				.verifyWith(KEY)
				.build()
				.parseSignedClaims(token)
				.getPayload();
		Object raw = claims.get(ROLES_CLAIM);
		// raw가 List면 list 변수에 형변환해서 넣음
		if(raw instanceof List<?> list) {
			return list.stream()
						.filter(String.class::isInstance) // 자료형이 String이 아니면 다 삭제
						.map(String.class::cast) // String 으로 형변환 (Object가 있을 수 있으니)
						.map(SimpleGrantedAuthority::new) // 권한 객체 생생
						.collect(Collectors.toList()); // List 형태로 만듦
		}
		return List.of();
		}
}
