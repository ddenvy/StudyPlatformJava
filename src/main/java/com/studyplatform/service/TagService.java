package com.studyplatform.service;

import com.studyplatform.entity.Tag;
import com.studyplatform.exception.EntityNotFoundException;
import com.studyplatform.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TagService {

    private final TagRepository tagRepository;

    @Transactional
    public Tag createTag(Tag tag) {
        if (tagRepository.existsByName(tag.getName())) {
            throw new IllegalArgumentException("Tag with name " + tag.getName() + " already exists");
        }
        return tagRepository.save(tag);
    }

    @Transactional
    public Tag updateTag(Long id, Tag updatedTag) {
        Tag tag = getTagById(id);
        if (!tag.getName().equals(updatedTag.getName()) && 
            tagRepository.existsByName(updatedTag.getName())) {
            throw new IllegalArgumentException("Tag with name " + updatedTag.getName() + " already exists");
        }
        tag.setName(updatedTag.getName());
        return tagRepository.save(tag);
    }

    public Tag getTagById(Long id) {
        return tagRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Tag with id " + id + " not found"));
    }

    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

    @Transactional
    public void deleteTag(Long id) {
        if (!tagRepository.existsById(id)) {
            throw new EntityNotFoundException("Tag with id " + id + " not found");
        }
        tagRepository.deleteById(id);
    }
}

