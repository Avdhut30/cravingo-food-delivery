package com.ait.app.exception;

import org.springframework.http.HttpStatus;

public class DeliveryFeeException extends  RuntimeException{

	private String message;
	private HttpStatus httpStatus;
	private Double distance;
	private Double maxRadius;
	public DeliveryFeeException(String message, HttpStatus status, double distance, double maxRadius) {
		this(message,status);this.distance=distance;this.maxRadius=maxRadius;
	}
	public Double getDistance() { return distance; }
	public Double getMaxRadius() { return maxRadius; }

	public DeliveryFeeException(String message, HttpStatus httpStatus) {
		this.message = message;
		this.httpStatus = httpStatus;
	}

	public String getMessage() {
		return message;
	}

	public HttpStatus getHttpStatus() {
		return httpStatus;
	}

}
