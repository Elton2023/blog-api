package com.bloggero.exceptions;

/** A client error with a message that is safe to show to the caller (HTTP 400). */
public class ApiException extends RuntimeException {
	public ApiException(String message) {
		super(message);
	}
}
