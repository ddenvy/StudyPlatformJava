package com.studyplatform.controller;

import com.studyplatform.dto.ModuleDTO;
import com.studyplatform.entity.Module;
import com.studyplatform.service.ModuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ModuleController {

    private final ModuleService moduleService;

    @PostMapping("/courses/{courseId}/modules")
    public ResponseEntity<ModuleDTO> createModule(@PathVariable Long courseId, @RequestBody Module module) {
        Module created = moduleService.createModule(courseId, module);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDTO(created));
    }

    @GetMapping("/courses/{courseId}/modules")
    public ResponseEntity<List<ModuleDTO>> getModulesByCourse(@PathVariable Long courseId) {
        List<ModuleDTO> modules = moduleService.getModulesByCourseId(courseId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(modules);
    }

    @PutMapping("/modules/{id}")
    public ResponseEntity<ModuleDTO> updateModule(@PathVariable Long id, @RequestBody Module module) {
        Module updated = moduleService.updateModule(id, module);
        return ResponseEntity.ok(mapToDTO(updated));
    }

    @DeleteMapping("/modules/{id}")
    public ResponseEntity<Void> deleteModule(@PathVariable Long id) {
        moduleService.deleteModule(id);
        return ResponseEntity.noContent().build();
    }

    private ModuleDTO mapToDTO(Module module) {
        return ModuleDTO.builder()
            .id(module.getId())
            .courseId(module.getCourse() != null ? module.getCourse().getId() : null)
            .title(module.getTitle())
            .orderIndex(module.getOrderIndex())
            .description(module.getDescription())
            .build();
    }
}

