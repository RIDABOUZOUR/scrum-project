package org.example.scrumproject.mapper;

import org.example.scrumproject.dto.epic.EpicDetailsDto;
import org.example.scrumproject.dto.epic.EpicRequestDto;
import org.example.scrumproject.dto.epic.EpicResponseDto;
import org.example.scrumproject.entity.Epic;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {ProductBacklogMapper.class})
public interface EpicMapper {

    Epic toEntity(EpicRequestDto dto);

    @Mapping(target = "productBacklogId", source = "productBacklog.id")
    EpicResponseDto toResponseDto(Epic epic);

    @Mapping(target = "productBacklogId", source = "productBacklog.id")
    EpicDetailsDto toDetailsDto(Epic epic);

    void updateEpicFromDto(EpicRequestDto dto, @MappingTarget Epic epic);
}
