package com.example.sbre.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.sbre.domain.Board;

@Repository
public interface BoardRepository extends JpaRepository<Board, Integer>{

	// jpa에서 아이디필드를 내림차순으로 정렬해서 찾음
	List<Board> findAllByOrderByIdDesc();
	
}
