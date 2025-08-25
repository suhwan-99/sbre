package com.example.sbre.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.sbre.domain.Member;
import com.example.sbre.jwt.JwtService;
import com.example.sbre.service.MemberService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class MemberController {
	
	private final JwtService jwtService;
	private final AuthenticationManager authenticationManager;
	private final MemberService memberService;
	
	@PostMapping("/signup")
	public ResponseEntity<?> signup(@RequestBody Member member) {
		memberService.insert(member);
		return new ResponseEntity<>("회원 가입 성공", HttpStatus.OK);
	}
	
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody Member member) {
		// 토큰 생성
		UsernamePasswordAuthenticationToken cred = new UsernamePasswordAuthenticationToken(member.getUsername(), member.getPassword());
		// 매니저한테 토큰 보내서 인증하고 그 객체를 담음
		Authentication auth = authenticationManager.authenticate(cred);
		// 인증 성공한 사람에게 토큰을 발금
		String jwt = jwtService.createToken(auth.getName(),	auth.getAuthorities());
		// 발급한 토큰을 헤더에 담아서 리턴
		return ResponseEntity.ok().header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt).header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Authorization").build();
		
	}
	
	@GetMapping("/userinfo")
	public ResponseEntity<?> userinfo(Authentication auth) {
		Member member = memberService.getMember(auth.getName());
		
		return new ResponseEntity<>(member, HttpStatus.OK);
	}
}
