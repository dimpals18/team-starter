
package com.teamstarter.backend.security;

import com.teamstarter.backend.entity.Staff;
import com.teamstarter.backend.repository.StaffRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class StaffDetailsService implements UserDetailsService {

    private final StaffRepository staffRepository;

    public StaffDetailsService(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Staff staff = staffRepository.findByEmail(email)
                .orElseThrow(() ->
                    new UsernameNotFoundException("Staff not found"));

        return User.withUsername(staff.getEmail())
                .password(staff.getPasswordHash())
                .roles(staff.getRole())
                .build();
    }
}
