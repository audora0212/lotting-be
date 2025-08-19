package com.audora.lotting_be;

import com.audora.lotting_be.model.Fee.Fee;
import com.audora.lotting_be.model.Fee.FeePerPhase;
import com.audora.lotting_be.repository.FeeRepository;
import com.audora.lotting_be.service.FeeService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class FeeServiceUnitTest {

    @Mock
    private FeeRepository feeRepository;

    @InjectMocks
    private FeeService feeService;

    @Test
    void createFee_setsBackReferences_andPersists() {
        Fee fee = new Fee();
        FeePerPhase p1 = new FeePerPhase();
        FeePerPhase p2 = new FeePerPhase();
        fee.setFeePerPhases(Arrays.asList(p1, p2));

        when(feeRepository.save(fee)).thenReturn(fee);

        Fee saved = feeService.createFee(fee);
        Assertions.assertNotNull(saved);
        Assertions.assertEquals(fee, p1.getFee());
        Assertions.assertEquals(fee, p2.getFee());

        ArgumentCaptor<Fee> captor = ArgumentCaptor.forClass(Fee.class);
        verify(feeRepository).save(captor.capture());
        Assertions.assertEquals(fee, captor.getValue());
    }
}



