package com.testing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;


import com.testing.entity.User;
import com.testing.repository.UserRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest {
	
	@Autowired
	private UserRepository userRepository;
	
	@Test
	void testSaveUser() {
		User user = new User(null,"mugilan","mugilan@gmail.com");
		
		User saved = userRepository.save(user);
		Optional<User> fetched = userRepository.findById(saved.getId());
		
		assertThat(fetched).isPresent();
		assertEquals("mugilan", fetched.get().getName());
		assertEquals("mugilan@gmail.com",fetched.get().getEmail());
	}


}
