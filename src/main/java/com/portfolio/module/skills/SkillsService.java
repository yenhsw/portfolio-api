package com.portfolio.module.skills;

import com.portfolio.module.skills.domain.SkillsCategory;
import com.portfolio.module.skills.domain.SkillsCategoryRepository;
import com.portfolio.module.skills.domain.SkillsItem;
import com.portfolio.module.skills.domain.SkillsItemRepository;
import com.portfolio.module.skills.domain.SkillsSectionConfig;
import com.portfolio.module.skills.domain.SkillsSectionConfigRepository;
import com.portfolio.module.skills.domain.SkillsStatistic;
import com.portfolio.module.skills.domain.SkillsStatisticRepository;
import com.portfolio.module.skills.dto.SkillsDto;
import com.portfolio.module.skills.dto.SkillsMapper;
import com.portfolio.shared.base.AuditorContext;
import com.portfolio.shared.exception.BusinessException;
import com.portfolio.shared.exception.ResourceNotFoundException;
import com.portfolio.shared.logging.MdcUtils;
import com.portfolio.shared.response.ApiError;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SkillsService {

    private final SkillsSectionConfigRepository sectionRepository;
    private final SkillsStatisticRepository statisticRepository;
    private final SkillsCategoryRepository categoryRepository;
    private final SkillsItemRepository skillRepository;
    private final SkillsMapper mapper;

    public SkillsDto.PublicAggregateResponse getPublicAggregate(Integer type) {
        SkillsTypeValidator.validateQueryType(type);
        List<SkillsItem> activeSkills =
            skillRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type);

        List<SkillsDto.CategoryPublicResponse> categories = new ArrayList<>();
        for (SkillsCategory category :
            categoryRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type)) {
            List<SkillsDto.SkillPublicResponse> skills = activeSkills.stream()
                .filter(skill -> category.getId().equals(skill.getCategoryId()))
                .map(mapper::toSkillPublicResponse)
                .toList();
            if (!skills.isEmpty()) {
                categories.add(new SkillsDto.CategoryPublicResponse(
                    category.getId().toString(),
                    category.getSectionType(),
                    category.getName(),
                    category.getIcon(),
                    category.getColor(),
                    category.getSortOrder(),
                    skills
                ));
            }
        }

        return new SkillsDto.PublicAggregateResponse(
            SkillsConstants.SECTION_TYPE,
            getSection(type),
            statisticRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type)
                .stream().map(mapper::toStatisticPublicResponse).toList(),
            categories
        );
    }

    public SkillsDto.SectionConfigResponse getSection(Integer type) {
        SkillsTypeValidator.validateQueryType(type);
        return mapper.toSectionResponse(findSection(type));
    }

    @Transactional
    public SkillsDto.SectionConfigResponse upsertSection(SkillsDto.SectionConfigRequest request) {
        SkillsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            SkillsSectionConfig entity = sectionRepository.findBySectionTypeAndDeletedFalse(request.type())
                .orElseGet(SkillsSectionConfig::new);
            mapper.updateSection(entity, request);
            return mapper.toSectionResponse(sectionRepository.save(entity));
        });
    }

    public List<SkillsDto.StatisticResponse> listStatistics(Integer type) {
        SkillsTypeValidator.validateQueryType(type);
        return statisticRepository.findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(type)
            .stream().map(mapper::toStatisticResponse).toList();
    }

    @Transactional
    public SkillsDto.StatisticResponse createStatistic(SkillsDto.StatisticCreateRequest request) {
        SkillsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> mapper.toStatisticResponse(
            statisticRepository.save(mapper.toStatisticEntity(request))));
    }

    @Transactional
    public SkillsDto.StatisticResponse updateStatistic(UUID id, SkillsDto.StatisticUpdateRequest request) {
        SkillsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            SkillsStatistic entity = findStatistic(id, request.type());
            mapper.updateStatistic(entity, request);
            return mapper.toStatisticResponse(statisticRepository.save(entity));
        });
    }

    @Transactional
    public void deleteStatistic(UUID id, Integer type) {
        SkillsTypeValidator.validateQueryType(type);
        withAuditor(() -> {
            SkillsStatistic entity = findStatistic(id, type);
            entity.markDeleted();
            statisticRepository.save(entity);
            return null;
        });
    }

    @Transactional
    public SkillsDto.StatisticResponse patchStatisticStatus(UUID id, SkillsDto.StatusRequest request) {
        SkillsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            SkillsStatistic entity = findStatistic(id, request.type());
            entity.setIsActive(request.isActive());
            return mapper.toStatisticResponse(statisticRepository.save(entity));
        });
    }

    public List<SkillsDto.CategoryResponse> listCategories(Integer type) {
        SkillsTypeValidator.validateQueryType(type);
        return categoryRepository.findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(type)
            .stream().map(mapper::toCategoryResponse).toList();
    }

    @Transactional
    public SkillsDto.CategoryResponse createCategory(SkillsDto.CategoryCreateRequest request) {
        SkillsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            validateUniqueCategoryName(request.type(), request.name(), null);
            return mapper.toCategoryResponse(categoryRepository.save(mapper.toCategoryEntity(request)));
        });
    }

    @Transactional
    public SkillsDto.CategoryResponse updateCategory(UUID id, SkillsDto.CategoryUpdateRequest request) {
        SkillsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            validateUniqueCategoryName(request.type(), request.name(), id);
            SkillsCategory entity = findCategory(id, request.type());
            mapper.updateCategory(entity, request);
            return mapper.toCategoryResponse(categoryRepository.save(entity));
        });
    }

    @Transactional
    public void deleteCategory(UUID id, Integer type) {
        SkillsTypeValidator.validateQueryType(type);
        withAuditor(() -> {
            SkillsCategory entity = findCategory(id, type);
            entity.markDeleted();
            categoryRepository.save(entity);
            skillRepository.findByCategoryIdAndDeletedFalseOrderBySortOrderAsc(id).forEach(skill -> {
                skill.markDeleted();
                skillRepository.save(skill);
            });
            return null;
        });
    }

    @Transactional
    public SkillsDto.CategoryResponse patchCategoryStatus(UUID id, SkillsDto.StatusRequest request) {
        SkillsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            SkillsCategory entity = findCategory(id, request.type());
            entity.setIsActive(request.isActive());
            return mapper.toCategoryResponse(categoryRepository.save(entity));
        });
    }

    public List<SkillsDto.SkillResponse> listSkills(Integer type) {
        SkillsTypeValidator.validateQueryType(type);
        return skillRepository.findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(type)
            .stream().map(mapper::toSkillResponse).toList();
    }

    @Transactional
    public SkillsDto.SkillResponse createSkill(SkillsDto.SkillCreateRequest request) {
        SkillsTypeValidator.validateBodyType(request.type());
        UUID categoryId = parseCategoryId(request.categoryId());
        validateCategoryExists(categoryId, request.type());
        return withAuditor(() -> mapper.toSkillResponse(
            skillRepository.save(mapper.toSkillEntity(request, categoryId))));
    }

    @Transactional
    public SkillsDto.SkillResponse updateSkill(UUID id, SkillsDto.SkillUpdateRequest request) {
        SkillsTypeValidator.validateBodyType(request.type());
        UUID categoryId = parseCategoryId(request.categoryId());
        validateCategoryExists(categoryId, request.type());
        return withAuditor(() -> {
            SkillsItem entity = findSkill(id, request.type());
            mapper.updateSkill(entity, request, categoryId);
            return mapper.toSkillResponse(skillRepository.save(entity));
        });
    }

    @Transactional
    public void deleteSkill(UUID id, Integer type) {
        SkillsTypeValidator.validateQueryType(type);
        withAuditor(() -> {
            SkillsItem entity = findSkill(id, type);
            entity.markDeleted();
            skillRepository.save(entity);
            return null;
        });
    }

    @Transactional
    public SkillsDto.SkillResponse patchSkillStatus(UUID id, SkillsDto.StatusRequest request) {
        SkillsTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            SkillsItem entity = findSkill(id, request.type());
            entity.setIsActive(request.isActive());
            return mapper.toSkillResponse(skillRepository.save(entity));
        });
    }

    private SkillsSectionConfig findSection(Integer type) {
        return sectionRepository.findBySectionTypeAndDeletedFalse(type)
            .orElseThrow(() -> new ResourceNotFoundException("SkillsSectionConfig", "type", type.toString()));
    }

    private SkillsStatistic findStatistic(UUID id, Integer type) {
        return statisticRepository.findByIdAndSectionTypeAndDeletedFalse(id, type)
            .orElseThrow(() -> new ResourceNotFoundException("SkillsStatistic", "id", id.toString()));
    }

    private SkillsCategory findCategory(UUID id, Integer type) {
        return categoryRepository.findByIdAndSectionTypeAndDeletedFalse(id, type)
            .orElseThrow(() -> new ResourceNotFoundException("SkillsCategory", "id", id.toString()));
    }

    private SkillsItem findSkill(UUID id, Integer type) {
        return skillRepository.findByIdAndSectionTypeAndDeletedFalse(id, type)
            .orElseThrow(() -> new ResourceNotFoundException("SkillsItem", "id", id.toString()));
    }

    private void validateCategoryExists(UUID categoryId, Integer type) {
        categoryRepository.findByIdAndSectionTypeAndDeletedFalse(categoryId, type)
            .orElseThrow(() -> new BusinessException(ApiError.BAD_REQUEST, "Category not found: " + categoryId));
    }

    private void validateUniqueCategoryName(Integer type, String name, UUID excludeId) {
        boolean exists = excludeId == null
            ? categoryRepository.existsBySectionTypeAndNameIgnoreCaseAndDeletedFalse(type, name)
            : categoryRepository.existsBySectionTypeAndNameIgnoreCaseAndDeletedFalseAndIdNot(type, name, excludeId);
        if (exists) {
            throw new BusinessException(ApiError.BAD_REQUEST, "Category name already exists: " + name);
        }
    }

    private UUID parseCategoryId(String categoryId) {
        try {
            return UUID.fromString(categoryId);
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ApiError.BAD_REQUEST, "Invalid categoryId: " + categoryId);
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
