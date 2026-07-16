package com.portfolio.module.message;

import com.portfolio.module.message.dto.MessageDto;
import com.portfolio.shared.response.ApiResponse;
import com.portfolio.shared.response.ResponseHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@Validated
@Tag(name = "Messages Admin", description = "Quản lý inbox tin nhắn — cần Bearer JWT ADMIN")
public class MessageAdminController {

    private final MessageService messageService;

    @Operation(summary = "Danh sách tin nhắn (lọc theo folder và/hoặc type)")
    @GetMapping
    public ResponseEntity<ApiResponse<List<MessageDto.MessageResponse>>> listMessages(
            @RequestParam(value = "folder", required = false) String folder,
            @RequestParam(value = "type", required = false) Integer type) {
        return ResponseEntity.ok(ResponseHelper.success(messageService.listMessages(folder, type)));
    }

    @Operation(summary = "Chi tiết tin nhắn")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MessageDto.MessageResponse>> getMessage(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseHelper.success(messageService.getMessage(id)));
    }

    @Operation(summary = "Đánh dấu đã đọc / chưa đọc")
    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<MessageDto.MessageResponse>> patchRead(
            @PathVariable UUID id,
            @Valid @RequestBody MessageDto.ReadRequest request) {
        MessageDto.MessageResponse response = Boolean.TRUE.equals(request.isRead())
            ? messageService.markRead(id)
            : messageService.markUnread(id);
        return ResponseEntity.ok(ResponseHelper.success(response));
    }

    @Operation(summary = "Gắn / bỏ gắn sao")
    @PatchMapping("/{id}/star")
    public ResponseEntity<ApiResponse<MessageDto.MessageResponse>> patchStar(
            @PathVariable UUID id,
            @Valid @RequestBody MessageDto.StarRequest request) {
        return ResponseEntity.ok(ResponseHelper.success(
            messageService.updateStar(id, request.isStarred())));
    }

    @Operation(summary = "Lưu trữ tin nhắn")
    @PatchMapping("/{id}/archive")
    public ResponseEntity<ApiResponse<MessageDto.MessageResponse>> archive(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseHelper.success(messageService.archive(id)));
    }

    @Operation(summary = "Khôi phục tin nhắn về inbox")
    @PatchMapping("/{id}/restore")
    public ResponseEntity<ApiResponse<MessageDto.MessageResponse>> restore(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseHelper.success(messageService.restore(id)));
    }

    @Operation(summary = "Xóa tin nhắn (chuyển vào thùng rác)")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<MessageDto.MessageResponse>> delete(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseHelper.success(messageService.moveToTrash(id)));
    }
}
