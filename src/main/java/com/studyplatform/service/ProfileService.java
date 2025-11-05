package com.studyplatform.service;

import com.studyplatform.entity.Profile;
import com.studyplatform.entity.User;
import com.studyplatform.exception.EntityNotFoundException;
import com.studyplatform.repository.ProfileRepository;
import com.studyplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    @Transactional
    public Profile createOrUpdateProfile(Long userId, Profile profile) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User with id " + userId + " not found"));
        
        Profile existingProfile = profileRepository.findByUserId(userId).orElse(null);
        
        if (existingProfile != null) {
            existingProfile.setBio(profile.getBio());
            existingProfile.setAvatarUrl(profile.getAvatarUrl());
            return profileRepository.save(existingProfile);
        } else {
            profile.setUser(user);
            return profileRepository.save(profile);
        }
    }

    public Profile getProfileByUserId(Long userId) {
        return profileRepository.findByUserId(userId)
            .orElseThrow(() -> new EntityNotFoundException("Profile for user id " + userId + " not found"));
    }
}

