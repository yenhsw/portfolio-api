package com.portfolio.module.experience;

import com.portfolio.module.experience.domain.ExperienceSectionConfig;
import com.portfolio.module.experience.domain.ExperienceSectionConfigRepository;
import com.portfolio.module.experience.domain.ExperienceWorkItem;
import com.portfolio.module.experience.domain.ExperienceWorkItemRepository;
import com.portfolio.module.experience.dto.ExperienceDto;
import com.portfolio.module.experience.dto.ExperienceMapper;
import com.portfolio.shared.base.AuditorContext;
import com.portfolio.shared.exception.ResourceNotFoundException;
import com.portfolio.shared.logging.MdcUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExperienceService {

    private final ExperienceSectionConfigRepository sectionRepository;
    private final ExperienceWorkItemRepository workItemRepository;
    private final ExperienceMapper mapper;

    public ExperienceDto.PublicAggregateResponse getPublicAggregate(Integer type) {
        ExperienceTypeValidator.validateQueryType(type);
        return new ExperienceDto.PublicAggregateResponse(
            ExperienceConstants.SECTION_TYPE,
            getSection(type),
            workItemRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type)
                .stream().map(mapper::toWorkExperiencePublicResponse).toList()
        );
    }

    public ExperienceDto.SectionConfigResponse getSection(Integer type) {
        ExperienceTypeValidator.validateQueryType(type);
        return mapper.toSectionResponse(findSection(type));
    }

    @Transactional
    public ExperienceDto.SectionConfigResponse upsertSection(ExperienceDto.SectionConfigRequest request) {
        ExperienceTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ExperienceSectionConfig entity = sectionRepository.findBySectionTypeAndDeletedFalse(request.type())
                .orElseGet(ExperienceSectionConfig::new);
            mapper.updateSection(entity, request);
            return mapper.toSectionResponse(sectionRepository.save(entity));
        });
    }

    public List<ExperienceDto.WorkExperienceResponse> listExperiences(Integer type) {
        ExperienceTypeValidator.validateQueryType(type);
        return workItemRepository.findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(type)
            .stream().map(mapper::toWorkExperienceResponse).toList();
    }

    @Transactional
    public ExperienceDto.WorkExperienceResponse createExperience(ExperienceDto.WorkExperienceCreateRequest request) {
        ExperienceTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> mapper.toWorkExperienceResponse(
            workItemRepository.save(mapper.toWorkItemEntity(request))));
    }

    @Transactional
    public ExperienceDto.WorkExperienceResponse updateExperience(
        UUID id,
        ExperienceDto.WorkExperienceUpdateRequest request) {
        ExperienceTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ExperienceWorkItem entity = findWorkItem(id, request.type());
            mapper.updateWorkItem(entity, request);
            return mapper.toWorkExperienceResponse(workItemRepository.save(entity));
        });
    }

    @Transactional
    public void deleteExperience(UUID id, Integer type) {
        ExperienceTypeValidator.validateQueryType(type);
        withAuditor(() -> {
            ExperienceWorkItem entity = findWorkItem(id, type);
            entity.markDeleted();
            workItemRepository.save(entity);
            return null;
        });
    }

    @Transactional
    public ExperienceDto.WorkExperienceResponse patchExperienceStatus(UUID id, ExperienceDto.StatusRequest request) {
        ExperienceTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ExperienceWorkItem entity = findWorkItem(id, request.type());
            entity.setIsActive(request.isActive());
            return mapper.toWorkExperienceResponse(workItemRepository.save(entity));
        });
    }

    private ExperienceSectionConfig findSection(Integer type) {
        return sectionRepository.findBySectionTypeAndDeletedFalse(type)
            .orElseThrow(() -> new ResourceNotFoundException("ExperienceSectionConfig", "type", type.toString()));
    }

    private ExperienceWorkItem findWorkItem(UUID id, Integer type) {
        return workItemRepository.findByIdAndSectionTypeAndDeletedFalse(id, type)
            .orElseThrow(() -> new ResourceNotFoundException("ExperienceWorkItem", "id", id.toString()));
    }

    private <T> T withAuditor(Supplier<T> action) {
        String auditor = MdcUtils.get(MdcUtils.USER_ID);
        AuditorContext.setAuditor(auditor != null ? auditor : "api-user");
        try {
            return action.get();
        } finally {
            AuditorContext.clear();
        }
    }
}
