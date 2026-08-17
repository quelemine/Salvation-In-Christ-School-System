package com.sicmss.communication.service;

import com.sicmss.common.exception.ResourceNotFoundException;
import com.sicmss.communication.dto.AnnouncementCreateDto;
import com.sicmss.communication.dto.AnnouncementResponseDto;
import com.sicmss.communication.dto.AnnouncementUpdateDto;
import com.sicmss.communication.entity.Announcement;
import com.sicmss.communication.entity.AnnouncementStatus;
import com.sicmss.communication.entity.Priority;
import com.sicmss.communication.entity.TargetAudience;
import com.sicmss.communication.repository.AnnouncementRepository;
import com.sicmss.school.entity.SchoolClass;
import com.sicmss.school.repository.ClassRepository;
import com.sicmss.school.repository.DepartmentRepository;
import com.sicmss.users.entity.User;
import com.sicmss.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Service for Announcement operations.
 */
@Service
public class AnnouncementService {

    private static final Logger log = LoggerFactory.getLogger(AnnouncementService.class);

    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;
    private final ClassRepository classRepository;
    private final DepartmentRepository departmentRepository;

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            UserRepository userRepository,
            ClassRepository classRepository,
            DepartmentRepository departmentRepository) {
        this.announcementRepository = announcementRepository;
        this.userRepository = userRepository;
        this.classRepository = classRepository;
        this.departmentRepository = departmentRepository;
    }

    @Transactional
    public AnnouncementResponseDto createAnnouncement(AnnouncementCreateDto dto, UUID createdById) {
        log.info("Creating announcement: {} by user: {}", dto.getTitle(), createdById);

        User createdBy = userRepository.findById(createdById)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + createdById));

        if (dto.getTargetAudience() == TargetAudience.SPECIFIC_CLASS && dto.getTargetClassId() != null) {
            classRepository.findById(dto.getTargetClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found with ID: " + dto.getTargetClassId()));
        }

        if (dto.getTargetAudience() == TargetAudience.SPECIFIC_DEPARTMENT && dto.getTargetDepartmentId() != null) {
            departmentRepository.findById(dto.getTargetDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + dto.getTargetDepartmentId()));
        }

        Announcement announcement = new Announcement();
        announcement.setCreatedBy(createdBy);
        announcement.setTitle(dto.getTitle());
        announcement.setContent(dto.getContent());
        announcement.setTargetAudience(dto.getTargetAudience());
        announcement.setTargetClassId(dto.getTargetClassId());
        announcement.setTargetDepartmentId(dto.getTargetDepartmentId());
        announcement.setPriority(dto.getPriority());
        announcement.setStatus(AnnouncementStatus.DRAFT);
        announcement.setPublishDate(dto.getPublishDate() != null ? dto.getPublishDate() : LocalDate.now());
        announcement.setExpiryDate(dto.getExpiryDate());

        Announcement savedAnnouncement = announcementRepository.save(announcement);
        log.info("Announcement created successfully with ID: {}", savedAnnouncement.getId());

        return toResponseDto(savedAnnouncement);
    }

    public AnnouncementResponseDto getAnnouncementById(UUID id) {
        log.info("Fetching announcement with ID: {}", id);
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with ID: " + id));
        return toResponseDto(announcement);
    }

    public Page<AnnouncementResponseDto> getAllAnnouncements(Pageable pageable) {
        log.info("Fetching all announcements with pagination");
        Page<Announcement> announcements = announcementRepository.findAllActive(pageable);
        return announcements.map(this::toResponseDto);
    }

    public Page<AnnouncementResponseDto> getAnnouncementsByStatus(AnnouncementStatus status, Pageable pageable) {
        log.info("Fetching announcements with status: {}", status);
        Page<Announcement> announcements = announcementRepository.findByStatus(status, pageable);
        return announcements.map(this::toResponseDto);
    }

    public Page<AnnouncementResponseDto> getAnnouncementsByTargetAudience(TargetAudience audience, Pageable pageable) {
        log.info("Fetching announcements for audience: {}", audience);
        Page<Announcement> announcements = announcementRepository.findByTargetAudience(audience, pageable);
        return announcements.map(this::toResponseDto);
    }

    public Page<AnnouncementResponseDto> getAnnouncementsByPriority(Priority priority, Pageable pageable) {
        log.info("Fetching announcements with priority: {}", priority);
        Page<Announcement> announcements = announcementRepository.findByPriority(priority, pageable);
        return announcements.map(this::toResponseDto);
    }

    public Page<AnnouncementResponseDto> getActiveAnnouncements(Pageable pageable) {
        log.info("Fetching active announcements");
        Page<Announcement> announcements = announcementRepository.findActiveAnnouncements(LocalDate.now(), pageable);
        return announcements.map(this::toResponseDto);
    }

    public Page<AnnouncementResponseDto> getAnnouncementsByCreatedBy(UUID userId, Pageable pageable) {
        log.info("Fetching announcements created by user: {}", userId);
        Page<Announcement> announcements = announcementRepository.findByCreatedBy(userId, pageable);
        return announcements.map(this::toResponseDto);
    }

    public Page<AnnouncementResponseDto> searchAnnouncements(String keyword, Pageable pageable) {
        log.info("Searching announcements with keyword: {}", keyword);
        Page<Announcement> announcements = announcementRepository.search(keyword, pageable);
        return announcements.map(this::toResponseDto);
    }

    @Transactional
    public AnnouncementResponseDto updateAnnouncement(UUID id, AnnouncementUpdateDto dto) {
        log.info("Updating announcement with ID: {}", id);

        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with ID: " + id));

        if (dto.getTitle() != null) {
            announcement.setTitle(dto.getTitle());
        }
        if (dto.getContent() != null) {
            announcement.setContent(dto.getContent());
        }
        if (dto.getTargetAudience() != null) {
            announcement.setTargetAudience(dto.getTargetAudience());
        }
        if (dto.getTargetClassId() != null) {
            announcement.setTargetClassId(dto.getTargetClassId());
        }
        if (dto.getTargetDepartmentId() != null) {
            announcement.setTargetDepartmentId(dto.getTargetDepartmentId());
        }
        if (dto.getPriority() != null) {
            announcement.setPriority(dto.getPriority());
        }
        if (dto.getStatus() != null) {
            announcement.setStatus(dto.getStatus());
        }
        if (dto.getPublishDate() != null) {
            announcement.setPublishDate(dto.getPublishDate());
        }
        if (dto.getExpiryDate() != null) {
            announcement.setExpiryDate(dto.getExpiryDate());
        }

        Announcement updatedAnnouncement = announcementRepository.save(announcement);
        log.info("Announcement updated successfully with ID: {}", updatedAnnouncement.getId());

        return toResponseDto(updatedAnnouncement);
    }

    @Transactional
    public void deleteAnnouncement(UUID id) {
        log.info("Deleting announcement with ID: {}", id);

        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with ID: " + id));

        announcementRepository.delete(announcement);
        log.info("Announcement deleted successfully with ID: {}", id);
    }

    private AnnouncementResponseDto toResponseDto(Announcement announcement) {
        AnnouncementResponseDto dto = new AnnouncementResponseDto();
        dto.setId(announcement.getId());
        dto.setCreatedById(announcement.getCreatedBy().getId());
        dto.setCreatedByFirstName(announcement.getCreatedBy().getFirstName());
        dto.setCreatedByLastName(announcement.getCreatedBy().getLastName());
        dto.setTitle(announcement.getTitle());
        dto.setContent(announcement.getContent());
        dto.setTargetAudience(announcement.getTargetAudience());
        dto.setTargetClassId(announcement.getTargetClassId());
        dto.setTargetDepartmentId(announcement.getTargetDepartmentId());
        dto.setPriority(announcement.getPriority());
        dto.setStatus(announcement.getStatus());
        dto.setPublishDate(announcement.getPublishDate());
        dto.setExpiryDate(announcement.getExpiryDate());
        dto.setCreatedAt(announcement.getCreatedAt());
        dto.setUpdatedAt(announcement.getUpdatedAt());

        // Fetch class name if applicable
        if (announcement.getTargetClassId() != null) {
            classRepository.findById(announcement.getTargetClassId()).ifPresent(schoolClass -> {
                dto.setTargetClassName(schoolClass.getName());
            });
        }

        // Fetch department name if applicable
        if (announcement.getTargetDepartmentId() != null) {
            departmentRepository.findById(announcement.getTargetDepartmentId()).ifPresent(department -> {
                dto.setTargetDepartmentName(department.getName());
            });
        }

        return dto;
    }
}
