package com.testing;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testing.dto.UserDTO;
import com.testing.entity.User;
import com.testing.service.UserService;

@WebMvcTest
public class UserControllerTest{
	
	@Autowired
	private MockMvc mockMvc;
	
	@MockitoBean
	private UserService userService;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	@Test
	void testCreateUser() throws Exception {
		
		UserDTO userDto = new UserDTO("ak","ak@gmail.com");
		User user = new User(1L,"ak","ak@gmail.com");
		
		when(userService.registerUser(any(UserDTO.class))).thenReturn(user);
		
		String json = objectMapper.writeValueAsString(userDto);
		
		mockMvc.perform(post("/api/v1/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json)
				)
		.andExpect(status().isCreated())
		.andExpect(jsonPath("$.message").value("User created successfully"))
		.andExpect(jsonPath("$.data.name").value("ak"))
		.andExpect(jsonPath("$.data.email").value("ak@gmail.com"));
		
	}
	
	@Test
	void testCreateUserError() throws Exception{
		UserDTO userDto = new UserDTO("ak","ak@gmail.com");
		
		when(userService.registerUser(any(UserDTO.class)))
		.thenThrow(new RuntimeException("User with "+userDto.getEmail()+" is already exists"));
		
		String json = objectMapper.writeValueAsString(userDto);
		
		mockMvc.perform(post("/api/v1/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json)
				)
		.andExpect(status().isConflict())
		.andExpect(jsonPath("$.message").value("User with "+userDto.getEmail()+" is already exists"));
		
	}
	
	@Test
	void testGetUserById() throws Exception {
		User user = new User(1L,"mugilan","mugilan@gmail.com");
		
		when(userService.getById(1L)).thenReturn(user);
		
		mockMvc.perform(get("/api/v1/users/1"))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.message").value("User found"))
		.andExpect(jsonPath("$.data.name").value("mugilan"))
		.andExpect(jsonPath("$.data.email").value("mugilan@gmail.com"));
		
	}
	
	@Test
	void testGetUserNotFound() throws Exception {
		when(userService.getById(2L)).thenThrow(new RuntimeException("User not found"));
		
		mockMvc.perform(get("/api/v1/users/2"))
		.andExpect(status().isNotFound())
		.andExpect(jsonPath("$.message").value("User not found"));
	}
	
	@Test
	void testGetAllUser() throws Exception {
		List<User> users = Arrays.asList(
				new User(1L,"mugilan","mugilan@gmail.com"),
				new User(2l,"surya","surya@gmail.com")
				);
		when(userService.getAllUsers()).thenReturn(users);
		 
		 mockMvc.perform(get("/api/v1/users"))
		 .andExpect(status().isOk())
		 .andExpect(jsonPath("$.message").value("Users fetched successfully"))
		 .andExpect(jsonPath("$.data[0].name").value("mugilan"))
		 .andExpect(jsonPath("$.data[1].name").value("surya"));
		 
	}
	
	@Test
	void testGetAllUsersIfEmpty() throws Exception {
		when(userService.getAllUsers()).thenThrow(new RuntimeException("No user"));
		
		mockMvc.perform(get("/api/v1/users"))
		.andExpect(status().isNotFound())
		.andExpect(jsonPath("$.message").value("No user"));
		
	}
	
	@Test
	void testUpdateUserFound() throws Exception{
		UserDTO userDto = new UserDTO("vijay","vijay@gmail.com");
		User updated = new User(1L,"vijay","vijay@gmail.com");
		
		when(userService.updateUser(eq(1L),any(UserDTO.class))).thenReturn(updated);
		
		String json = objectMapper.writeValueAsString(userDto);
		
		mockMvc.perform(put("/api/v1/users/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json)
				)
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.message").value("User updated successfully"))
		.andExpect(jsonPath("$.data.name").value("vijay"))
		.andExpect(jsonPath("$.data.email").value("vijay@gmail.com"));
		
	}
	
	@Test
	void testUpdateUserNotFound() throws Exception{
		UserDTO userDto = new UserDTO("vijay","vijay@gmail.com");
		
		when(userService.updateUser(eq(2L),any(UserDTO.class)))
		.thenThrow(new RuntimeException("User not found"));
		
		String json = objectMapper.writeValueAsString(userDto);
		
		mockMvc.perform(put("/api/v1/users/2")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json)
				)
		.andExpect(status().isNotFound())
		.andExpect(jsonPath("$.message").value("User not found"));
	}
	
	
	@Test
	void DeleteUserFound() throws Exception{
		doNothing().when(userService).deleteUser(eq(3L));
	
		
		mockMvc.perform(delete("/api/v1/users/3"))
		.andExpect(status().isNoContent())
		.andExpect(jsonPath("$.message").value("User deleted successfully"));
	}
	
	@Test
	void DeleteUserNotFound() throws Exception{
		doThrow(new RuntimeException("User not found"))
		.when(userService).deleteUser(eq(4l));
		
		mockMvc.perform(delete("/api/v1/users/4"))
		.andExpect(status().isNotFound())
		.andExpect(jsonPath("$.message").value("User not found"));
	}
}