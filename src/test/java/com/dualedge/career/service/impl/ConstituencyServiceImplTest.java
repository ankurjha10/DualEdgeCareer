package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.CreateConstituencyRequest;
import com.dualedge.career.entity.Constituency;
import com.dualedge.career.entity.enums.ConstituencyType;
import com.dualedge.career.exception.DuplicateResourceException;
import com.dualedge.career.repository.ConstituencyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConstituencyServiceImplTest {

    @Mock
    private ConstituencyRepository constituencyRepository;

    @InjectMocks
    private ConstituencyServiceImpl constituencyService;

    @Test
    void createConstituencySuccess() {
        when(constituencyRepository.existsByCode("AC-01")).thenReturn(false);
        when(constituencyRepository.save(any(Constituency.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateConstituencyRequest request = new CreateConstituencyRequest(
                "Narela",
                "AC-01",
                ConstituencyType.ASSEMBLY,
                "North Delhi",
                null
        );

        Constituency created = constituencyService.createConstituency(request);

        assertNotNull(created);
        assertEquals("Narela", created.getName());
        assertEquals("AC-01", created.getCode());
        assertEquals(ConstituencyType.ASSEMBLY, created.getConstituencyType());
        verify(constituencyRepository).save(any(Constituency.class));
    }

    @Test
    void createConstituencyThrowsOnDuplicateCode() {
        when(constituencyRepository.existsByCode("AC-01")).thenReturn(true);

        CreateConstituencyRequest request = new CreateConstituencyRequest(
                "Narela",
                "AC-01",
                ConstituencyType.ASSEMBLY,
                "North Delhi",
                null
        );

        assertThrows(DuplicateResourceException.class, () -> constituencyService.createConstituency(request));
    }
}
