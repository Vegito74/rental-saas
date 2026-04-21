package com.winterhold.rental_saas.service;

import com.winterhold.rental_saas.enums.UserStatus;
import com.winterhold.rental_saas.enums.system.SystemUserStatus;
import com.winterhold.rental_saas.exception.AppException;
import com.winterhold.rental_saas.exception.ErrorCode;
import com.winterhold.rental_saas.model.SystemUser;
import com.winterhold.rental_saas.repository.SystemUserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("systemUserDetailsService")
@RequiredArgsConstructor
public class SystemUserDetailsService implements UserDetailsService {

    private final SystemUserRepository systemUserRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email)
        throws UsernameNotFoundException{
        SystemUser systemUser = systemUserRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        if (systemUser.getStatus() == SystemUserStatus.LOCKED){
            throw new AppException(ErrorCode.ACCOUNT_LOCKED);
        }
        if (systemUser.getStatus() == SystemUserStatus.INACTIVE){
            throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
        }
        return org.springframework.security.core.userdetails.User
                .withUsername(systemUser.getEmail())
                .password(systemUser.getPasswordHash())
                .authorities(List.of(
                        new SimpleGrantedAuthority("ROLE_" + systemUser.getRole().name())))
                .build();
    }
}
