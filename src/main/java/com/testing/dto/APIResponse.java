package com.testing.dto;

import org.springframework.http.HttpStatus;

public class APIResponse<T> {
	
	private boolean success;
	
	private HttpStatus status;
	
	private String message;
	
	private T data;

	
	public APIResponse(){
		
	}
	
	public APIResponse(boolean success, HttpStatus status, String message, T data) {
		this.success = success;
		this.status = status;
		this.message = message;
		this.data = data;
	}
	
	public static <T> APIResponse<T> success(HttpStatus status, String message, T data) {
	    return new APIResponse<>(true, status, message, data);
	}

	public static <T> APIResponse<T> error(HttpStatus status, String message) {
	    return new APIResponse<>(false, status, message, null);
	}

	
	

	public boolean isSuccess() {
		return success;
	}

	public void setSuccess(boolean success) {
		this.success = success;
	}

	public HttpStatus getStatus() {
		return status;
	}

	public void setStatus(HttpStatus status) {
		this.status = status;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}
	
	

}
