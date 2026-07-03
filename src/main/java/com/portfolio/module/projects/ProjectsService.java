package com.portfolio.module.projects;

import com.portfolio.module.projects.domain.ProjectsFilter;
import com.portfolio.module.projects.domain.ProjectsFilterRepository;
import com.portfolio.module.projects.domain.ProjectsItem;
import com.portfolio.module.projects.domain.ProjectsItemRepository;
import com.portfolio.module.projects.domain.ProjectsSectionConfig;
import com.portfolio.module.projects.domain.ProjectsSectionConfigRepository;
import com.portfolio.module.projects.dto.ProjectsDto;
import com.portfolio.module.projects.dto.ProjectsMapper;
import com.portfolio.shared.base.AuditorContext;
import com.portfolio.shared.exception.BusinessException;
import com.portfolio.shared.exception.ResourceNotFoundException;
import com.portfolio.shared.logging.MdcUtils;
import com.portfolio.shared.response.ApiError;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectsService {

    private final ProjectsSectionConfigRepository sectionRepository;
    private final ProjectsFilterRepository filterRepository;
    private final ProjectsItemRepository projectRepository;
    private final ProjectsMapper mapper;

    public ProjectsDto.PublicAggregateResponse getPublicAggregate(Integer type) {
        ProjectsTypeValidator.validateQueryType(type);
        return new ProjectsDto.PublicAggregateResponse(
            ProjectsConstants.SECTION_TYPE,
            getSection(type),
            filterRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type)
                .stream().map(mapper::toFilterPublicResponse).toList(),
            projectRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type)
                .stream().map(mapper::toProjectPublicResponse).toList()
        );
    }

    public ProjectsDto.SectionConfigResponse getSection(Integer type) {
        ProjectsTypeValidator.validateQueryType(type);
        return mapper.toSectionResponse(findSection(type));
    }

    @Transactional
    public ProjectsDto.SectionConfigResponse upsertSection(ProjectsDto.SectionConfigRequest request) {
        ProjectsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ProjectsSectionConfig entity = sectionRepository.findBySectionTypeAndDeletedFalse(request.type())
                .orElseGet(ProjectsSectionConfig::new);
            mapper.updateSection(entity, request);
            return mapper.toSectionResponse(sectionRepository.save(entity));
        });
    }

    public List<ProjectsDto.FilterResponse> listFilters(Integer type) {
        ProjectsTypeValidator.validateQueryType(type);
        return filterRepository.findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(type)
            .stream().map(mapper::toFilterResponse).toList();
    }

    @Transactional
    public ProjectsDto.FilterResponse createFilter(ProjectsDto.FilterCreateRequest request) {
        ProjectsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            validateUniqueFilterKey(request.type(), request.key(), null);
            return mapper.toFilterResponse(filterRepository.save(mapper.toFilterEntity(request)));
        });
    }

    @Transactional
    public ProjectsDto.FilterResponse updateFilter(UUID id, ProjectsDto.FilterUpdateRequest request) {
        ProjectsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ProjectsFilter entity = findFilter(id, request.type());
            if (ProjectsConstants.FILTER_KEY_ALL.equals(entity.getFilterKey())
                && !ProjectsConstants.FILTER_KEY_ALL.equalsIgnoreCase(request.key())) {
                throw new BusinessException(ApiError.BAD_REQUEST, "Cannot change key of filter 'all'");
            }
            validateUniqueFilterKey(request.type(), request.key(), id);
            mapper.updateFilter(entity, request);
            return mapper.toFilterResponse(filterRepository.save(entity));
        });
    }

    @Transactional
    public void deleteFilter(UUID id, Integer type) {
        ProjectsTypeValidator.validateQueryType(type);
        withAuditor(() -> {
            ProjectsFilter entity = findFilter(id, type);
            if (ProjectsConstants.FILTER_KEY_ALL.equals(entity.getFilterKey())) {
                throw new BusinessException(ApiError.BAD_REQUEST, "Cannot delete filter 'all'");
            }
            entity.markDeleted();
            filterRepository.save(entity);
            return null;
        });
    }

    @Transactional
    public ProjectsDto.FilterResponse patchFilterStatus(UUID id, ProjectsDto.StatusRequest request) {
        ProjectsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ProjectsFilter entity = findFilter(id, request.type());
            entity.setIsActive(request.isActive());
            return mapper.toFilterResponse(filterRepository.save(entity));
        });
    }

    public List<ProjectsDto.ProjectResponse> listProjects(Integer type, Boolean activeOnly) {
        ProjectsTypeValidator.validateQueryType(type);
        List<ProjectsItem> items = Boolean.TRUE.equals(activeOnly)
            ? projectRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type)
            : projectRepository.findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(type);
        return items.stream().map(mapper::toProjectResponse).toList();
    }

    @Transactional
    public ProjectsDto.ProjectResponse createProject(ProjectsDto.ProjectCreateRequest request) {
        ProjectsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> mapper.toProjectResponse(
            projectRepository.save(mapper.toProjectEntity(request))));
    }

    @Transactional
    public ProjectsDto.ProjectResponse updateProject(UUID id, ProjectsDto.ProjectUpdateRequest request) {
        ProjectsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ProjectsItem entity = findProject(id, request.type());
            mapper.updateProject(entity, request);
            return mapper.toProjectResponse(projectRepository.save(entity));
        });
    }

    @Transactional
    public void deleteProject(UUID id, Integer type) {
        ProjectsTypeValidator.validateQueryType(type);
        withAuditor(() -> {
            ProjectsItem entity = findProject(id, type);
            entity.markDeleted();
            projectRepository.save(entity);
            return null;
        });
    }

    @Transactional
    public ProjectsDto.ProjectResponse patchProjectStatus(UUID id, ProjectsDto.StatusRequest request) {
        ProjectsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ProjectsItem entity = findProject(id, request.type());
            entity.setIsActive(request.isActive());
            return mapper.toProjectResponse(projectRepository.save(entity));
        });
    }

    @Transactional
    public ProjectsDto.ProjectResponse patchProjectFeatured(UUID id, ProjectsDto.FeaturedRequest request) {
        ProjectsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            ProjectsItem entity = findProject(id, request.type());
            entity.setIsFeatured(request.isFeatured());
            return mapper.toProjectResponse(projectRepository.save(entity));
        });
    }

    private ProjectsSectionConfig findSection(Integer type) {
        return sectionRepository.findBySectionTypeAndDeletedFalse(type)
            .orElseThrow(() -> new ResourceNotFoundException("ProjectsSectionConfig", "type", type.toString()));
    }

    private ProjectsFilter findFilter(UUID id, Integer type) {
        return filterRepository.findByIdAndSectionTypeAndDeletedFalse(id, type)
            .orElseThrow(() -> new ResourceNotFoundException("ProjectsFilter", "id", id.toString()));
    }

    private ProjectsItem findProject(UUID id, Integer type) {
        return projectRepository.findByIdAndSectionTypeAndDeletedFalse(id, type)
            .orElseThrow(() -> new ResourceNotFoundException("ProjectsItem", "id", id.toString()));
    }

    private void validateUniqueFilterKey(Integer type, String key, UUID excludeId) {
        String normalizedKey = key.toLowerCase();
        boolean exists = excludeId == null
            ? filterRepository.existsBySectionTypeAndFilterKeyIgnoreCaseAndDeletedFalse(type, normalizedKey)
            : filterRepository.existsBySectionTypeAndFilterKeyIgnoreCaseAndDeletedFalseAndIdNot(
                type, normalizedKey, excludeId);
        if (exists) {
            throw new BusinessException(ApiError.BAD_REQUEST, "Filter key already exists: " + normalizedKey);
        }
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
