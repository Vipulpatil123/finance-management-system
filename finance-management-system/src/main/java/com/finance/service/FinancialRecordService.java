package com.finance.service;

import com.finance.dto.PaginatedResponse;
import com.finance.dto.RecordDto;
import com.finance.entity.FinancialRecord;
import com.finance.entity.User;
import com.finance.exception.ResourceNotFoundException;
import com.finance.repository.FinancialRecordRepository;
import com.finance.repository.UserRepository;
import com.finance.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FinancialRecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication()
                .getPrincipal();
        return userRepository.findById(userDetails.getUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Logged in user context could not be established"));
    }

    public PaginatedResponse<RecordDto> getAllRecords(Pageable pageable) {
        log.info("Fetching paginated financial records. Page: {}, Size: {}", pageable.getPageNumber(),
                pageable.getPageSize());
        Page<FinancialRecord> recordsPage = recordRepository.findAll(pageable);

        Page<RecordDto> dtoPage = recordsPage.map(this::mapToDto);

        return new PaginatedResponse<>(
                dtoPage.getContent(),
                dtoPage.getNumber(),
                dtoPage.getSize(),
                dtoPage.getTotalElements(),
                dtoPage.getTotalPages(),
                dtoPage.isLast());
    }

    public java.util.List<RecordDto> getAllRecordsAdmin() {
        log.info("Admin fetching all records globally across all users");
        return recordRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    public RecordDto getRecordById(Long id) {
        log.info("Fetching financial record with id: {}", id);
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial Record not found with id: " + id));
        return mapToDto(record);
    }

    @Transactional
    public RecordDto createRecord(RecordDto recordDto) {
        User user = getCurrentUser();
        log.info("Creating new financial record by user: {}", user.getUsername());

        FinancialRecord record = FinancialRecord.builder()
                .description(recordDto.getDescription())
                .amount(recordDto.getAmount())
                .type(recordDto.getType())
                .recordDate(recordDto.getRecordDate())
                .category(recordDto.getCategory())
                .createdBy(user)
                .build();

        FinancialRecord savedRecord = recordRepository.save(record);
        log.info("Successfully created record with id: {}", savedRecord.getId());
        return mapToDto(savedRecord);
    }

    @Transactional
    public RecordDto updateRecord(Long id, RecordDto recordDto) {
        log.info("Updating financial record with id: {}", id);

        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial Record not found with id: " + id));

        record.setDescription(recordDto.getDescription());
        record.setAmount(recordDto.getAmount());
        record.setType(recordDto.getType());
        record.setRecordDate(recordDto.getRecordDate());
        record.setCategory(recordDto.getCategory());

        FinancialRecord updatedRecord = recordRepository.save(record);
        log.info("Successfully updated record with id: {}", updatedRecord.getId());
        return mapToDto(updatedRecord);
    }

    @Transactional
    public void deleteRecord(Long id) {
        log.info("Deleting financial record with id: {}", id);
        if (!recordRepository.existsById(id)) {
            throw new ResourceNotFoundException("Financial Record not found with id: " + id);
        }
        recordRepository.deleteById(id);
        log.info("Successfully deleted record with id: {}", id);
    }

    private RecordDto mapToDto(FinancialRecord record) {
        RecordDto dto = new RecordDto();
        dto.setId(record.getId());
        dto.setDescription(record.getDescription());
        dto.setAmount(record.getAmount());
        dto.setType(record.getType());
        dto.setRecordDate(record.getRecordDate());
        dto.setCategory(record.getCategory());
        dto.setCreatedBy(record.getCreatedBy().getUsername());
        dto.setCreatedAt(record.getCreatedAt());
        dto.setUpdatedAt(record.getUpdatedAt());
        return dto;
    }
}
