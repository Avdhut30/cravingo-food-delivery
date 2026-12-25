package com.ait.app.serviceImplExtra;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ait.app.entity.User;
import com.ait.app.repository.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	@Autowired
	private UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        var matches = userRepository.findAllByEmailIgnoreCase(email == null ? "" : email.trim());
        // Ambiguous legacy duplicates must not authenticate as an arbitrary account.
        if (matches.size() != 1 || matches.get(0).getRole() == null) {
            throw new UsernameNotFoundException("Account not found or unavailable");
        }
        User user = matches.get(0);

		return org.springframework.security.core.userdetails.User.builder().username(user.getEmail())
				.password(user.getPassword()).roles(user.getRole().getRoleName()).build();
	}
}
