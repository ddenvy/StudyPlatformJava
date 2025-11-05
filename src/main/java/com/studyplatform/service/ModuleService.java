package com.studyplatform.service;

import com.studyplatform.entity.Module;
import com.studyplatform.exception.EntityNotFoundException;
import com.studyplatform.repository.ModuleRepository;
import com.studyplatform.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public Module createModule(Long courseId, Module module) {
        if (!courseRepository.existsById(courseId)) {
            throw new EntityNotFoundException("Course with id " + courseId + " not found");
        }
        module.setCourse(courseRepository.getReferenceById(courseId));
        return moduleRepository.save(module);
    }

    @Transactional
    public Module updateModule(Long id, Module updatedModule) {
        Module module = getModuleById(id);
        if (updatedModule.getTitle() != null) {
            module.setTitle(updatedModule.getTitle());
        }
        if (updatedModule.getDescription() != null) {
            module.setDescription(updatedModule.getDescription());
        }
        if (updatedModule.getOrderIndex() != null) {
            module.setOrderIndex(updatedModule.getOrderIndex());
        }
        return moduleRepository.save(module);
    }

    public Module getModuleById(Long id) {
        return moduleRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Module with id " + id + " not found"));
    }

    public List<Module> getModulesByCourseId(Long courseId) {
        return moduleRepository.findByCourseIdWithLessons(courseId);
    }

    @Transactional
    public void deleteModule(Long id) {
        if (!moduleRepository.existsById(id)) {
            throw new EntityNotFoundException("Module with id " + id + " not found");
        }
        moduleRepository.deleteById(id);
    }
}

