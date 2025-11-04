package com.base.backend.domain.user.service.Impl;

import com.base.backend.domain.user.repository.UserRepository;
import com.base.backend.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public boolean existsUser(Long id) {
        return userRepository.existsById(id);
    }
}