package com.audora.lotting_be;

import com.audora.lotting_be.model.notice.Notice;
import com.audora.lotting_be.repository.NoticeRepository;
import com.audora.lotting_be.service.NoticeService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class NoticeServiceUnitTest {

    @Mock
    private NoticeRepository noticeRepository;

    @InjectMocks
    private NoticeService noticeService;

    @Test
    void updateNotice_updatesFields_whenExists() {
        Notice existing = new Notice();
        existing.setId(1L);
        existing.setTitle("old");
        existing.setContent("oldc");

        when(noticeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(noticeRepository.save(Mockito.any())).thenAnswer(i -> i.getArgument(0));

        Notice updated = new Notice();
        updated.setTitle("new");
        updated.setContent("newc");

        Notice result = noticeService.updateNotice(1L, updated);
        Assertions.assertEquals("new", result.getTitle());
        Assertions.assertEquals("newc", result.getContent());
    }

    @Test
    void updateNotice_throws_whenNotFound() {
        when(noticeRepository.findById(999L)).thenReturn(Optional.empty());
        Notice updated = new Notice();
        Assertions.assertThrows(RuntimeException.class, () -> noticeService.updateNotice(999L, updated));
    }
}



