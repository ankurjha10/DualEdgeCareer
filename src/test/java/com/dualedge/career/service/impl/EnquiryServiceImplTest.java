package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.AddEnquiryFollowUpRequest;
import com.dualedge.career.dto.request.CreateEnquiryRequest;
import com.dualedge.career.dto.request.UpdateEnquiryStatusRequest;
import com.dualedge.career.entity.Constituency;
import com.dualedge.career.entity.Enquiry;
import com.dualedge.career.entity.EnquiryFollowUp;
import com.dualedge.career.entity.School;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.ConstituencyType;
import com.dualedge.career.entity.enums.EnquiryStatus;
import com.dualedge.career.entity.enums.EnquiryType;
import com.dualedge.career.repository.ConstituencyRepository;
import com.dualedge.career.repository.EnquiryFollowUpRepository;
import com.dualedge.career.repository.EnquiryRepository;
import com.dualedge.career.repository.SchoolRepository;
import com.dualedge.career.repository.UsersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnquiryServiceImplTest {

    @Mock
    private EnquiryRepository enquiryRepository;
    @Mock
    private EnquiryFollowUpRepository enquiryFollowUpRepository;
    @Mock
    private ConstituencyRepository constituencyRepository;
    @Mock
    private SchoolRepository schoolRepository;
    @Mock
    private UsersRepository usersRepository;

    @InjectMocks
    private EnquiryServiceImpl enquiryService;

    @Test
    void createEnquirySucceedsWithConstituencyAndSchool() {
        UUID constituencyId = UUID.randomUUID();
        UUID schoolId = UUID.randomUUID();

        Constituency constituency = Constituency.builder()
                .id(constituencyId)
                .name("Rohini")
                .constituencyType(ConstituencyType.ASSEMBLY)
                .build();
        School school = School.builder()
                .id(schoolId)
                .name("DPS Rohini")
                .constituency(constituency)
                .build();

        when(constituencyRepository.findById(constituencyId)).thenReturn(Optional.of(constituency));
        when(schoolRepository.findById(schoolId)).thenReturn(Optional.of(school));
        when(enquiryRepository.save(any(Enquiry.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateEnquiryRequest request = new CreateEnquiryRequest(
                "Rahul Sharma",
                "9876543210",
                "rahul@example.com",
                EnquiryType.MANAGEMENT_QUOTA_ADMISSION,
                "JEE Main",
                "DTU",
                "Computer Science",
                constituencyId,
                schoolId,
                "SCHOOL_SEMINAR",
                "Interested in management quota / direct admission"
        );

        Enquiry created = enquiryService.createEnquiry(request);

        assertNotNull(created);
        assertEquals("Rahul Sharma", created.getStudentName());
        assertEquals(EnquiryStatus.NEW, created.getStatus());
        assertEquals("Rohini", created.getConstituency().getName());
        assertEquals("DPS Rohini", created.getSchool().getName());
        verify(enquiryRepository).save(any(Enquiry.class));
    }

    @Test
    void addFollowUpUpdatesEnquiryStatusAndLogsFollowUp() {
        UUID enquiryId = UUID.randomUUID();
        UUID staffId = UUID.randomUUID();

        Enquiry enquiry = Enquiry.builder()
                .id(enquiryId)
                .studentName("Rahul Sharma")
                .status(EnquiryStatus.NEW)
                .build();

        Users staff = Users.builder()
                .id(staffId)
                .fullName("Counsellor Amit")
                .build();

        when(enquiryRepository.findById(enquiryId)).thenReturn(Optional.of(enquiry));
        when(usersRepository.findById(staffId)).thenReturn(Optional.of(staff));
        when(enquiryFollowUpRepository.save(any(EnquiryFollowUp.class))).thenAnswer(inv -> inv.getArgument(0));
        when(enquiryRepository.save(any(Enquiry.class))).thenAnswer(inv -> inv.getArgument(0));

        Instant now = Instant.now();
        AddEnquiryFollowUpRequest request = new AddEnquiryFollowUpRequest(
                "Called parent, discussed B.Tech fee structure",
                now,
                now.plusSeconds(86400),
                EnquiryStatus.CONTACTED,
                staffId
        );

        EnquiryFollowUp followUp = enquiryService.addFollowUp(enquiryId, request);

        assertNotNull(followUp);
        assertEquals(EnquiryStatus.CONTACTED, enquiry.getStatus());
        assertEquals("Counsellor Amit", followUp.getConductedBy().getFullName());
        verify(enquiryRepository).save(enquiry);
        verify(enquiryFollowUpRepository).save(any(EnquiryFollowUp.class));
    }
}
