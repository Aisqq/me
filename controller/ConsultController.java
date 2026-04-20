package com.law.education.controller;

import com.law.education.common.ApiResponse;
import com.law.education.common.PageResult;
import com.law.education.dto.request.ConsultAssignRequest;
import com.law.education.dto.request.ConsultReplyRequest;
import com.law.education.dto.request.ConsultTicketQueryRequest;
import com.law.education.dto.request.ConsultTicketSaveRequest;
import com.law.education.entity.ConsultTicket;
import com.law.education.service.ConsultService;
import com.law.education.vo.ConsultTicketDetailVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/consult")
public class ConsultController {

    private final ConsultService consultService;

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/ticket")
    public ApiResponse<ConsultTicket> createTicket(@Valid @RequestBody ConsultTicketSaveRequest request) {
        return ApiResponse.success(consultService.createTicket(request));
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN') or (#queryRequest.userId != null and @authz.isCurrentUser(#queryRequest.userId))")
    @GetMapping("/page")
    public ApiResponse<PageResult<ConsultTicket>> page(ConsultTicketQueryRequest queryRequest) {
        return ApiResponse.success(consultService.page(queryRequest));
    }

    @PreAuthorize("@authz.canAccessConsultTicket(#id)")
    @GetMapping("/{id}")
    public ApiResponse<ConsultTicketDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(consultService.detail(id));
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @PostMapping("/assign")
    public ApiResponse<Void> assign(@Valid @RequestBody ConsultAssignRequest request) {
        consultService.assign(request);
        return ApiResponse.success();
    }

    @PreAuthorize("@authz.canReplyConsult(#request.ticketId, #request.senderType, #request.senderId)")
    @PostMapping("/reply")
    public ApiResponse<Void> reply(@Valid @RequestBody ConsultReplyRequest request) {
        consultService.reply(request);
        return ApiResponse.success();
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        consultService.updateStatus(id, status);
        return ApiResponse.success();
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats() {
        return ApiResponse.success(consultService.stats());
    }
}
