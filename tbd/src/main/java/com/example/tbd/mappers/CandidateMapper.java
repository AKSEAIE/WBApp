package com.example.tbd.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.tbd.ResponseDTOS.Candidate.CandidateResponse;
import com.example.tbd.models.Candidate;

@Mapper(componentModel = "spring")
public interface CandidateMapper {

    @Mapping(source="initiator.firstName", target="firstName")
    @Mapping(source="initiator.lastName", target="lastName")
    CandidateResponse EntityToResponse(Candidate candidate);

    List<CandidateResponse> ListEntityToResponse(List<Candidate> candidates);
}
