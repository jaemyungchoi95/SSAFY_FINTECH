package com.ssafy.fintech.gifthub.post.repository;

import com.ssafy.fintech.gifthub.post.entity.Post;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface PostRepository extends JpaRepository<Post, Long> {

    Slice<Post> findByIsActiveTrueOrderByCreatedAtDesc(Pageable pageable);
    
    // 커서 기반 페이징 - createdAt 기준
    Slice<Post> findByIsActiveTrueAndCreatedAtLessThanOrderByCreatedAtDesc(LocalDateTime createdAt, Pageable pageable);
    
    // 커서 기반 페이징 - 특정 ID보다 작은 것들을 조회 (최신순이므로 ID가 큰 것이 최신)
    Slice<Post> findByIsActiveTrueAndIdLessThanOrderByIdDesc(Long cursor, Pageable pageable);
    
    // 첫 페이지용 - 커서 없이 최신순 조회
    Slice<Post> findByIsActiveTrueOrderByIdDesc(Pageable pageable);

}
