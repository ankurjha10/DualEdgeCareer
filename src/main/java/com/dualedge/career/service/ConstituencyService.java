package com.dualedge.career.service;

import com.dualedge.career.dto.request.CreateConstituencyRequest;
import com.dualedge.career.entity.Constituency;
import com.dualedge.career.entity.enums.ConstituencyType;

import java.util.List;
import java.util.UUID;

public interface ConstituencyService {

    Constituency createConstituency(CreateConstituencyRequest request);

    Constituency getConstituencyById(UUID id);

    List<Constituency> getActiveConstituencies();

    List<Constituency> getConstituenciesByType(ConstituencyType type);
}
