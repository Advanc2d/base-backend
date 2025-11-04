package com.base.backend.application.controller;

import com.base.backend.global.error.ErrorCode;
import com.base.backend.global.exception.CustomException;
import com.base.backend.global.response.ApiResponse;
import io.micrometer.common.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Tag(
        name = "User API",
        description = "사용자 관련 API"
)
@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class UserController {

    @Operation(
            summary = "친구 목록 조회",
            description = "X-user-Id 헤더를 통해 사용자 ID를 받아 해당 사용자의 친구 목록을 페이징 및 정렬하여 조회합니다."
    )
    @GetMapping
    public ResponseEntity<?> getFriends(
            @Parameter(description = "사용자 ID, 헤더로 전달") @RequestHeader(value = "X-user-Id") @NotNull String xUserId,
            @Parameter(description = "페이지 번호, 0부터 시작") @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "한 페이지 최대 사이즈") @RequestParam(defaultValue = "20") @Min(1) int maxSize,
            @Parameter(description = "정렬 기준, 예: approvedAt,desc") @RequestParam(value = "sort", defaultValue = "approvedAt,desc") String sort
    ) {
        Long userId = this.validAndParseUserId(xUserId);
        List<Sort.Order> safeOrders = parseSortOrders(sort, "approvedAt");


        return ResponseEntity.ok(new ApiResponse<>(null, null));
    }

    @Operation(
            summary = "친구 요청 수락",
            description = "X-user-Id 헤더를 통해 사용자 ID를 받아 특정 친구 요청을 수락합니다. requestId 경로 변수로 친구 요청 ID를 전달해야 합니다."
    )
    @PostMapping("/accept/{requestId}")
    public ResponseEntity<?> acceptRequest(
            @Parameter(description = "사용자 ID, 헤더로 전달") @RequestHeader("X-user-Id") @NotNull String xUserId,
            @Parameter(description = "친구 요청 ID, 경로 변수로 전달") @PathVariable String requestId
    ) {
        Long userId = this.validAndParseUserId(xUserId);

        if (requestId == null) {
            throw new CustomException(ErrorCode.INVALID_PARAMETER, "requestId는 필수 값입니다.");
        }

        return ResponseEntity.ok(new ApiResponse<>(null, "친구 수락 성공"));
    }

    @Operation(
            summary = "친구 요청 거절",
            description = "X-user-Id 헤더를 통해 사용자 ID를 받아 특정 친구 요청을 거절합니다. requestId 경로 변수로 친구 요청 ID를 전달해야 합니다."
    )
    @PostMapping("/reject/{requestId}")
    public ResponseEntity<?> rejectRequest(
            @Parameter(description = "사용자 ID, 헤더로 전달") @RequestHeader("X-user-Id") @NotNull String xUserId,
            @Parameter(description = "친구 요청 ID, 경로 변수로 전달") @PathVariable String requestId
    ) {
        Long userId = this.validAndParseUserId(xUserId);

        if (requestId == null) {
            throw new CustomException(ErrorCode.INVALID_PARAMETER, "requestId는 필수 값입니다.");
        }

        return ResponseEntity.ok(new ApiResponse<>(null, "친구 거절 성공"));
    }

    private Long validAndParseUserId(String xUserId) {

        if (StringUtils.isEmpty(xUserId)) {
            throw new CustomException(ErrorCode.INVALID_PARAMETER, "사용자 ID가 없습니다.");
        }

        try {
            return Long.valueOf(xUserId);
        } catch (NumberFormatException e) {
            throw new CustomException(ErrorCode.INVALID_PARAMETER, "유효하지 않은 사용자 ID 포맷입니다.");
        }
    }

    private List<Sort.Order> parseSortOrders(String sort, String defaultProp) {
        String[] parts = sort.split(",");
        String prop = parts[0].trim();
        if (prop.isEmpty()) {
            prop = defaultProp;
        }
        Sort.Direction dir = parts.length > 1 && parts[1].equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        return List.of(new Sort.Order(dir, prop));
    }
}
