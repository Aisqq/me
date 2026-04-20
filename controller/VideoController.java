package com.law.education.controller;

import com.law.education.common.ApiResponse;
import com.law.education.common.PageResult;
import com.law.education.dto.request.VideoProgressRequest;
import com.law.education.dto.request.VideoQueryRequest;
import com.law.education.dto.request.VideoSaveRequest;
import com.law.education.entity.Video;
import com.law.education.entity.VideoProgress;
import com.law.education.service.VideoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/videos")
public class VideoController {

    private final VideoService videoService;

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @PostMapping("/save")
    public ApiResponse<Video> save(@Valid @RequestBody VideoSaveRequest request) {
        return ApiResponse.success(videoService.save(request));
    }

    @GetMapping("/page")
    public ApiResponse<PageResult<Video>> page(VideoQueryRequest queryRequest) {
        return ApiResponse.success(videoService.page(queryRequest));
    }

    @GetMapping("/{id}")
    public ApiResponse<Video> getById(@PathVariable Long id,
                                      @RequestParam(defaultValue = "true") boolean increasePlay) {
        return ApiResponse.success(videoService.getById(id, increasePlay));
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        videoService.delete(id);
        return ApiResponse.success();
    }

    @PreAuthorize("@authz.isCurrentUserOrAdmin(#request.userId)")
    @PostMapping("/progress")
    public ApiResponse<VideoProgress> saveProgress(@Valid @RequestBody VideoProgressRequest request) {
        return ApiResponse.success(videoService.saveProgress(request));
    }

    @PreAuthorize("@authz.isCurrentUserOrAdmin(#userId)")
    @GetMapping("/progress")
    public ApiResponse<VideoProgress> getProgress(@RequestParam Long userId, @RequestParam Long videoId) {
        return ApiResponse.success(videoService.getProgress(userId, videoId));
    }
}
