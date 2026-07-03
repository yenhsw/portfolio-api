package com.portfolio.module.educational;

import com.portfolio.module.educational.domain.EducationalCertificate;
import com.portfolio.module.educational.domain.EducationalCertificateRepository;
import com.portfolio.module.educational.domain.EducationalFutureGoal;
import com.portfolio.module.educational.domain.EducationalFutureGoalRepository;
import com.portfolio.module.educational.domain.EducationalHighlight;
import com.portfolio.module.educational.domain.EducationalHighlightRepository;
import com.portfolio.module.educational.domain.EducationalSectionConfig;
import com.portfolio.module.educational.domain.EducationalSectionConfigRepository;
import com.portfolio.module.educational.domain.EducationalTimelineItem;
import com.portfolio.module.educational.domain.EducationalTimelineRepository;
import com.portfolio.module.educational.dto.EducationalDto;
import com.portfolio.module.educational.dto.EducationalMapper;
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
public class EducationalService {

    private final EducationalSectionConfigRepository sectionRepository;
    private final EducationalHighlightRepository highlightRepository;
    private final EducationalTimelineRepository timelineRepository;
    private final EducationalCertificateRepository certificateRepository;
    private final EducationalFutureGoalRepository futureGoalRepository;
    private final EducationalMapper mapper;

    public EducationalDto.PublicAggregateResponse getPublicAggregate(Integer type) {
        EducationalTypeValidator.validateQueryType(type);
        return new EducationalDto.PublicAggregateResponse(
            EducationalConstants.SECTION_TYPE,
            getSection(type),
            highlightRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type)
                .stream().map(mapper::toHighlightResponse).toList(),
            timelineRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type)
                .stream().map(mapper::toTimelineResponse).toList(),
            certificateRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type)
                .stream().map(mapper::toCertificateResponse).toList(),
            futureGoalRepository.findBySectionTypeAndIsActiveTrueAndDeletedFalseOrderBySortOrderAsc(type)
                .stream().map(mapper::toFutureGoalResponse).toList()
        );
    }

    public EducationalDto.SectionConfigResponse getSection(Integer type) {
        EducationalTypeValidator.validateQueryType(type);
        return mapper.toSectionResponse(findSection(type));
    }

    @Transactional
    public EducationalDto.SectionConfigResponse upsertSection(EducationalDto.SectionConfigRequest request) {
        EducationalTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            EducationalSectionConfig entity = sectionRepository.findBySectionTypeAndDeletedFalse(request.type())
                .orElseGet(EducationalSectionConfig::new);
            mapper.updateSection(entity, request);
            return mapper.toSectionResponse(sectionRepository.save(entity));
        });
    }

    public List<EducationalDto.HighlightResponse> listHighlights(Integer type) {
        EducationalTypeValidator.validateQueryType(type);
        return highlightRepository.findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(type)
            .stream().map(mapper::toHighlightResponse).toList();
    }

    @Transactional
    public EducationalDto.HighlightResponse createHighlight(EducationalDto.HighlightCreateRequest request) {
        EducationalTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> mapper.toHighlightResponse(
            highlightRepository.save(mapper.toHighlightEntity(request))));
    }

    @Transactional
    public EducationalDto.HighlightResponse updateHighlight(UUID id, EducationalDto.HighlightUpdateRequest request) {
        EducationalTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            EducationalHighlight entity = findHighlight(id, request.type());
            mapper.updateHighlight(entity, request);
            return mapper.toHighlightResponse(highlightRepository.save(entity));
        });
    }

    @Transactional
    public void deleteHighlight(UUID id, Integer type) {
        EducationalTypeValidator.validateQueryType(type);
        withAuditor(() -> {
            EducationalHighlight entity = findHighlight(id, type);
            entity.markDeleted();
            highlightRepository.save(entity);
            return null;
        });
    }

    @Transactional
    public EducationalDto.HighlightResponse patchHighlightStatus(UUID id, EducationalDto.StatusRequest request) {
        EducationalTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            EducationalHighlight entity = findHighlight(id, request.type());
            entity.setIsActive(request.isActive());
            return mapper.toHighlightResponse(highlightRepository.save(entity));
        });
    }

    public List<EducationalDto.TimelineResponse> listTimeline(Integer type) {
        EducationalTypeValidator.validateQueryType(type);
        return timelineRepository.findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(type)
            .stream().map(mapper::toTimelineResponse).toList();
    }

    @Transactional
    public EducationalDto.TimelineResponse createTimelineItem(EducationalDto.TimelineCreateRequest request) {
        EducationalTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> mapper.toTimelineResponse(
            timelineRepository.save(mapper.toTimelineEntity(request))));
    }

    @Transactional
    public EducationalDto.TimelineResponse updateTimelineItem(UUID id, EducationalDto.TimelineUpdateRequest request) {
        EducationalTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            EducationalTimelineItem entity = findTimelineItem(id, request.type());
            mapper.updateTimeline(entity, request);
            return mapper.toTimelineResponse(timelineRepository.save(entity));
        });
    }

    @Transactional
    public void deleteTimelineItem(UUID id, Integer type) {
        EducationalTypeValidator.validateQueryType(type);
        withAuditor(() -> {
            EducationalTimelineItem entity = findTimelineItem(id, type);
            entity.markDeleted();
            timelineRepository.save(entity);
            return null;
        });
    }

    @Transactional
    public EducationalDto.TimelineResponse patchTimelineStatus(UUID id, EducationalDto.StatusRequest request) {
        EducationalTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            EducationalTimelineItem entity = findTimelineItem(id, request.type());
            entity.setIsActive(request.isActive());
            return mapper.toTimelineResponse(timelineRepository.save(entity));
        });
    }

    public List<EducationalDto.CertificateResponse> listCertificates(Integer type) {
        EducationalTypeValidator.validateQueryType(type);
        return certificateRepository.findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(type)
            .stream().map(mapper::toCertificateResponse).toList();
    }

    @Transactional
    public EducationalDto.CertificateResponse createCertificate(EducationalDto.CertificateCreateRequest request) {
        EducationalTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> mapper.toCertificateResponse(
            certificateRepository.save(mapper.toCertificateEntity(request))));
    }

    @Transactional
    public EducationalDto.CertificateResponse updateCertificate(UUID id, EducationalDto.CertificateUpdateRequest request) {
        EducationalTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            EducationalCertificate entity = findCertificate(id, request.type());
            mapper.updateCertificate(entity, request);
            return mapper.toCertificateResponse(certificateRepository.save(entity));
        });
    }

    @Transactional
    public void deleteCertificate(UUID id, Integer type) {
        EducationalTypeValidator.validateQueryType(type);
        withAuditor(() -> {
            EducationalCertificate entity = findCertificate(id, type);
            entity.markDeleted();
            certificateRepository.save(entity);
            return null;
        });
    }

    @Transactional
    public EducationalDto.CertificateResponse patchCertificateStatus(UUID id, EducationalDto.StatusRequest request) {
        EducationalTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            EducationalCertificate entity = findCertificate(id, request.type());
            entity.setIsActive(request.isActive());
            return mapper.toCertificateResponse(certificateRepository.save(entity));
        });
    }

    public List<EducationalDto.FutureGoalResponse> listFutureGoals(Integer type) {
        EducationalTypeValidator.validateQueryType(type);
        return futureGoalRepository.findBySectionTypeAndDeletedFalseOrderBySortOrderAsc(type)
            .stream().map(mapper::toFutureGoalResponse).toList();
    }

    @Transactional
    public EducationalDto.FutureGoalResponse createFutureGoal(EducationalDto.FutureGoalCreateRequest request) {
        EducationalTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> mapper.toFutureGoalResponse(
            futureGoalRepository.save(mapper.toFutureGoalEntity(request))));
    }

    @Transactional
    public EducationalDto.FutureGoalResponse updateFutureGoal(UUID id, EducationalDto.FutureGoalUpdateRequest request) {
        EducationalTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            EducationalFutureGoal entity = findFutureGoal(id, request.type());
            mapper.updateFutureGoal(entity, request);
            return mapper.toFutureGoalResponse(futureGoalRepository.save(entity));
        });
    }

    @Transactional
    public void deleteFutureGoal(UUID id, Integer type) {
        EducationalTypeValidator.validateQueryType(type);
        withAuditor(() -> {
            EducationalFutureGoal entity = findFutureGoal(id, type);
            entity.markDeleted();
            futureGoalRepository.save(entity);
            return null;
        });
    }

    @Transactional
    public EducationalDto.FutureGoalResponse patchFutureGoalStatus(UUID id, EducationalDto.StatusRequest request) {
        EducationalTypeValidator.validateBodyType(request.type());
        return withAuditor(() -> {
            EducationalFutureGoal entity = findFutureGoal(id, request.type());
            entity.setIsActive(request.isActive());
            return mapper.toFutureGoalResponse(futureGoalRepository.save(entity));
        });
    }

    private EducationalSectionConfig findSection(Integer type) {
        return sectionRepository.findBySectionTypeAndDeletedFalse(type)
            .orElseThrow(() -> new ResourceNotFoundException("EducationalSectionConfig", "type", type.toString()));
    }

    private EducationalHighlight findHighlight(UUID id, Integer type) {
        return highlightRepository.findByIdAndSectionTypeAndDeletedFalse(id, type)
            .orElseThrow(() -> new ResourceNotFoundException("EducationalHighlight", "id", id.toString()));
    }

    private EducationalTimelineItem findTimelineItem(UUID id, Integer type) {
        return timelineRepository.findByIdAndSectionTypeAndDeletedFalse(id, type)
            .orElseThrow(() -> new ResourceNotFoundException("EducationalTimelineItem", "id", id.toString()));
    }

    private EducationalCertificate findCertificate(UUID id, Integer type) {
        return certificateRepository.findByIdAndSectionTypeAndDeletedFalse(id, type)
            .orElseThrow(() -> new ResourceNotFoundException("EducationalCertificate", "id", id.toString()));
    }

    private EducationalFutureGoal findFutureGoal(UUID id, Integer type) {
        return futureGoalRepository.findByIdAndSectionTypeAndDeletedFalse(id, type)
            .orElseThrow(() -> new ResourceNotFoundException("EducationalFutureGoal", "id", id.toString()));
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
