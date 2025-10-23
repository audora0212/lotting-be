package com.audora.lotting_be.repository;

import com.audora.lotting_be.model.notice.Notice;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
  List<Notice> findByTitleContainingIgnoreCase(String keyword);

  List<Notice> findByContentContainingIgnoreCase(String keyword);
}
