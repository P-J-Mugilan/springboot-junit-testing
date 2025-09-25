package com.testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.testing.dto.UserDTO;
import com.testing.entity.User;
import com.testing.repository.UserRepository;
import com.testing.service.UserService;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
	
	@Mock
	private UserRepository userRepository;
	
	@InjectMocks
	private UserService userService;

	
	@Test
	void testRegisterUser() {
		UserDTO userDto = new UserDTO("mugilan","mugilan@gmail.com");
		User user = new User(1l, "mugilan","mugilan@gmail.com");
		
		when(userRepository.save(any(User.class)))
		.thenReturn(user);
		
		User result = userService.registerUser(userDto);
		
		assertEquals(user.getName(), result.getName());
		assertEquals(user.getEmail(), result.getEmail());
		
		verify(userRepository,times(1)).save(any(User.class));
	}
	
	@Test
	void testRegisterUser_EmailWithUser_AlreadyExists() {
		UserDTO userDto = new UserDTO("mugilan","mugilan@gmail.com");
		
		when(userRepository.existsByEmail(userDto.getEmail())).thenReturn(true);
		
		RuntimeException exception = assertThrows(RuntimeException.class,
				()->{
					userService.registerUser(userDto);
				});
		
		assertEquals("User with "+userDto.getEmail()+" is already exists",
		exception.getMessage());
		
		verify(userRepository,never()).save(any(User.class));
	}
	
	@Test
	void testgetUserByIdFound() {
		User user = new User(1L,"mugilan","mugilan@gmail.com");
		
		when(userRepository.findById(eq(1L))).thenReturn(Optional.of(user));
		
		User result = userService.getById(1L);
		
		assertEquals(user.getName(), result.getName());
		assertEquals(user.getEmail(), result.getEmail());
		
		verify(userRepository,times(1)).findById(1L);
		
		
	}
	
	@Test
	void testgetUserByIdNotFound(){
		
		when(userRepository.findById(2L)).thenReturn(Optional.empty());
		
		RuntimeException exception = assertThrows(RuntimeException.class, 
				()->{
					userService.getById(2L);
				});
		
		assertEquals("User not found",exception.getMessage());
		verify(userRepository,times(1)).findById(2L);
	}
	
	@Test
	void getAllUsersIfPresent() {
		
		List<User> users = Arrays.asList(
				new User(1l,"mugilan","mugilan@gmail.com"),
				new User(2l,"surya","surya@gmail.com"),
				new User(3l,"vijay","vijay@gmail.com")
				);
		when(userRepository.findAll()).thenReturn(users);
		
		List<User> allUsers = userService.getAllUsers();
		
		assertEquals(users.get(0).getName(), allUsers.get(0).getName());
		assertEquals(users.get(1).getName(), allUsers.get(1).getName());
		assertEquals(users,allUsers);
		verify(userRepository,times(2)).findAll();
		
	}
	
	@Test
	void getAllUsersIfNoUser() {
		when(userRepository.findAll()).thenReturn(Collections.emptyList());
		
		RuntimeException exception = assertThrows(RuntimeException.class,
				()->{
					userService.getAllUsers();
				});
		
		assertEquals("No user", exception.getMessage());
		verify(userRepository,times(1)).findAll();
	}
	
	@Test
	void testUpdateUserFound() {
		
		UserDTO userDto = new UserDTO("ak","ak@gmail.com");
		User user = new User(2l,"ak","ak@gmail.com");
		
		when(userRepository.findById(2l)).thenReturn(Optional.of(user));
		when(userRepository.save(any(User.class))).thenReturn(user);
		
		User result = userService.updateUser(2L, userDto);
		assertEquals(userDto.getName(), result.getName());
		assertEquals(userDto.getEmail(), result.getEmail());
		
		verify(userRepository,times(1)).findById(2l);
		verify(userRepository,times(1)).save(any(User.class));
	}
	
	@Test
	void testUpdateUserNotFound() {
		
		when(userRepository.findById(3L)).thenReturn(Optional.empty());
		
		RuntimeException exception = assertThrows(RuntimeException.class,
				()->{
					userService.getById(3L);
				});
		
		assertEquals("User not found", exception.getMessage());
		verify(userRepository,times(1)).findById(3L);
		verify(userRepository,never()).save(any(User.class));
	}
	
	@Test
	void testDeleteUser() {
		User user = new User(1L,"ak","ak@gmail.com");
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));
		doNothing().when(userRepository).delete(user);
		
		userService.deleteUser(1L);
		
		verify(userRepository,times(1)).findById(1L);
		verify(userRepository,times(1)).delete(any(User.class));
		
	}
	@Test
	void testDeleteUserNotFound() {
		when(userRepository.findById(2L)).thenReturn(Optional.empty());
		
		RuntimeException e = assertThrows(RuntimeException.class,
				()->{
					userService.deleteUser(2L);
				});
		
		assertEquals("User not found", e.getMessage());
		verify(userRepository,times(1)).findById(2L);
		verify(userRepository,never()).delete(any(User.class));
		
		
	}

}
