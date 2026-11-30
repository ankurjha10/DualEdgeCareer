package com.dualedge.career.service;

import com.dualedge.career.dto.request.CreateSchoolRequest;
import com.dualedge.career.entity.School;

import java.util.List;
import java.util.UUID;

public interface SchoolService {

    School createSchool(CreateSchoolRequest request);

    School getSchoolById(UUID id);

    List<School> getSchoolsByConstituency(UUID constituencyId);

    List<School> getActiveSchools();
}
