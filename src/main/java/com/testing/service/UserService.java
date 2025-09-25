package com.testing.service;
import com.testing.repository.UserRepository;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.testing.dto.UserDTO;
import com.testing.entity.User;

@Service
public class UserService {

    private final UserRepository userRepository;

    UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    
	
	public User registerUser(UserDTO userDto) {
		if(userRepository.existsByEmail(userDto.getEmail())) {
			throw new RuntimeException("User with "+userDto.getEmail()+" is already exists");
		}
		User user = new User();
		BeanUtils.copyProperties(userDto, user);
		return userRepository.save(user);
	}
	
	public User getById(Long id) {
		return userRepository.findById(id).orElseThrow(
				()-> new RuntimeException("User not found"));
	}
	
	public List<User> getAllUsers(){
		if(!userRepository.findAll().isEmpty()){
			return userRepository.findAll();
		} else {
			throw new RuntimeException("No user");
		}
	}
	
	public User updateUser(Long id, UserDTO userDto) {
		return userRepository.findById(id).map(
				user-> {
					user.setName(userDto.getName());
					user.setEmail(userDto.getEmail());
					return userRepository.save(user);
					
				}).orElseThrow(()-> new RuntimeException("User not found"));
	}
	
	public void deleteUser(Long id) {
		User user = userRepository.findById(id).orElseThrow(
				()-> new RuntimeException("User not found"));
		userRepository.delete(user);
		
	}

}
