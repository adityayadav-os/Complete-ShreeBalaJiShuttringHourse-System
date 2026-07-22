package com.adi.ShreeBalaJiSettringHouseApp.security;

import com.adi.ShreeBalaJiSettringHouseApp.entity.CustomerEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.UserEntity;
import com.adi.ShreeBalaJiSettringHouseApp.repository.CustomerRepo;
import com.adi.ShreeBalaJiSettringHouseApp.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private CustomerRepo customerRepo;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Admin / Staff accounts live in UserRepo
        Optional<UserEntity> userOpt = userRepo.findByEmail(email);
        if (userOpt.isPresent()) {
            UserEntity user = userOpt.get();
            return new org.springframework.security.core.userdetails.User(
                    user.getEmail(),
                    user.getPassword(),
                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
            );
        }

        // Customer accounts live in CustomerRepo (same record admin manages via CRUD)
        CustomerEntity customer = customerRepo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("No account found with email: " + email));

        if (customer.getPassword() == null) {
            throw new UsernameNotFoundException("This customer record has no login access set up");
        }

        return new org.springframework.security.core.userdetails.User(
                customer.getEmail(),
                customer.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
        );
    }
}
