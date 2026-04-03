package com.finance.controller;

import com.finance.dto.ApiResponse;
import com.finance.dto.PaginatedResponse;
import com.finance.dto.RecordDto;
import com.finance.service.FinancialRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/records")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Financial Record APIs", description = "Endpoints for managing financial records")
public class FinancialRecordController {

        private final FinancialRecordService recordService;

        @GetMapping
        @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
        @Operation(summary = "Retrieve all financial records", description = "Returns a paginated list of financial records. Optional parameters enable sorting and sizing.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"success\",\n  \"message\": \"Financial records retrieved successfully\",\n  \"data\": {\n    \"content\": [\n      {\n        \"id\": 1,\n        \"description\": \"Monthly Salary\",\n        \"amount\": 5000.00,\n        \"type\": \"INCOME\",\n        \"recordDate\": \"2026-04-01\",\n        \"category\": \"Salary\",\n        \"createdBy\": \"admin\",\n        \"createdAt\": \"2026-04-02T10:00:00\"\n      }\n    ],\n    \"pageNumber\": 0,\n    \"pageSize\": 10,\n    \"totalElements\": 1,\n    \"totalPages\": 1,\n    \"last\": true\n  }\n}")))
        })
        public ResponseEntity<ApiResponse<PaginatedResponse<RecordDto>>> getAllRecords(
                        @Parameter(description = "Page number to retrieve, starting at 0", example = "0") @RequestParam(defaultValue = "0", required = false) int page,
                        @Parameter(description = "Number of records per page", example = "5") @RequestParam(defaultValue = "10", required = false) int size,
                        @Parameter(description = "Sort property and direction", example = "amount,desc") @RequestParam(defaultValue = "createdAt,desc", required = false) String sort) {
                log.info("Received request to retrieve all financial records via pagination");

                String[] sortParams = sort.split(",");
                Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc")
                                ? Sort.Direction.ASC
                                : Sort.Direction.DESC;
                String sortBy = sortParams[0];

                Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

                PaginatedResponse<RecordDto> paginatedRecords = recordService.getAllRecords(pageable);
                return ResponseEntity
                                .ok(ApiResponse.success("Financial records retrieved successfully", paginatedRecords));
        }

        @GetMapping("/all")
        @PreAuthorize("hasRole('ADMIN')")
        @Operation(summary = "Retrieve all financial records (Admin only)", description = "Fetch all financial records from the database across all users. Unpaginated.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"success\",\n  \"message\": \"All financial records fetched successfully\",\n  \"data\": [\n    {\n      \"id\": 1,\n      \"description\": \"Server Costs\",\n      \"amount\": 300.00,\n      \"type\": \"EXPENSE\",\n      \"recordDate\": \"2026-04-02\",\n      \"category\": \"Infrastructure\",\n      \"createdBy\": \"adminUser\",\n      \"createdAt\": \"2026-04-02T10:00:00\"\n    }\n  ]\n}"))),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"error\",\n  \"message\": \"Access Denied\",\n  \"errors\": \"Access Denied\"\n}")))
        })
        public ResponseEntity<ApiResponse<java.util.List<RecordDto>>> getAllRecordsAdmin() {
                log.info("Received request to fetch all financial records (Admin)");
                java.util.List<RecordDto> records = recordService.getAllRecordsAdmin();
                return ResponseEntity.ok(ApiResponse.success("All financial records fetched successfully", records));
        }

        @GetMapping("/{id}")
        @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
        @Operation(summary = "Get financial record by ID", description = "Look up a specific financial record by its unique ID.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"success\",\n  \"message\": \"Financial record retrieved successfully\",\n  \"data\": {\n    \"id\": 1,\n    \"description\": \"Groceries\",\n    \"amount\": 150.00,\n    \"type\": \"EXPENSE\",\n    \"recordDate\": \"2026-04-02\",\n    \"category\": \"Food\"\n  }\n}"))),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Error occurred", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"error\",\n  \"message\": \"Resource not found\",\n  \"errors\": \"Financial Record not found with id: 99\"\n}")))
        })
        public ResponseEntity<ApiResponse<RecordDto>> getRecordById(@PathVariable Long id) {
                log.info("Received request to fetch financial record ID: {}", id);
                RecordDto record = recordService.getRecordById(id);
                return ResponseEntity.ok(ApiResponse.success("Financial record retrieved successfully", record));
        }

        @PostMapping
        @PreAuthorize("hasRole('ADMIN')")
        @Operation(summary = "Create financial record", description = "Create a new financial record. Restricted to ADMIN users.")
        @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(schema = @Schema(implementation = RecordDto.class), examples = @ExampleObject(value = "{\n  \"description\": \"Office Supplies\",\n  \"amount\": 250.00,\n  \"type\": \"EXPENSE\",\n  \"recordDate\": \"2026-04-02\",\n  \"category\": \"Equipment\"\n}")))
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Operation successful", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"success\",\n  \"message\": \"Financial record created successfully\",\n  \"data\": {\n    \"id\": 2,\n    \"description\": \"Office Supplies\",\n    \"amount\": 250.00,\n    \"type\": \"EXPENSE\",\n    \"recordDate\": \"2026-04-02\",\n    \"category\": \"Equipment\"\n  }\n}"))),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Error occurred", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"error\",\n  \"message\": \"Validation failed\",\n  \"errors\": {\n    \"amount\": \"Amount must be greater than zero\"\n  }\n}")))
        })
        public ResponseEntity<ApiResponse<RecordDto>> createRecord(@Valid @RequestBody RecordDto recordDto) {
                log.info("Received request to create a financial record");
                RecordDto created = recordService.createRecord(recordDto);
                return new ResponseEntity<>(ApiResponse.success("Financial record created successfully", created),
                                HttpStatus.CREATED);
        }

        @PutMapping("/{id}")
        @PreAuthorize("hasRole('ADMIN')")
        @Operation(summary = "Update financial record", description = "Update an existing financial record by its unique ID. Restricted to ADMIN users.")
        @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(schema = @Schema(implementation = RecordDto.class), examples = @ExampleObject(value = "{\n  \"description\": \"Updated Office Supplies\",\n  \"amount\": 275.00,\n  \"type\": \"EXPENSE\",\n  \"recordDate\": \"2026-04-03\",\n  \"category\": \"Equipment\"\n}")))
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"success\",\n  \"message\": \"Financial record updated successfully\",\n  \"data\": {\n    \"id\": 2,\n    \"description\": \"Updated Office Supplies\",\n    \"amount\": 275.00,\n    \"type\": \"EXPENSE\",\n    \"recordDate\": \"2026-04-03\",\n    \"category\": \"Equipment\"\n  }\n}")))
        })
        public ResponseEntity<ApiResponse<RecordDto>> updateRecord(@PathVariable Long id,
                        @Valid @RequestBody RecordDto recordDto) {
                log.info("Received request to update financial record ID: {}", id);
                RecordDto updated = recordService.updateRecord(id, recordDto);
                return ResponseEntity.ok(ApiResponse.success("Financial record updated successfully", updated));
        }

        @DeleteMapping("/{id}")
        @PreAuthorize("hasRole('ADMIN')")
        @Operation(summary = "Delete financial record", description = "Delete an existing financial record by its unique ID. Restricted to ADMIN users.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"success\",\n  \"message\": \"Financial record deleted successfully\",\n  \"data\": null\n}")))
        })
        public ResponseEntity<ApiResponse<Void>> deleteRecord(@PathVariable Long id) {
                log.info("Received request to delete financial record ID: {}", id);
                recordService.deleteRecord(id);
                return ResponseEntity.ok(ApiResponse.success("Financial record deleted successfully", null));
        }
}
