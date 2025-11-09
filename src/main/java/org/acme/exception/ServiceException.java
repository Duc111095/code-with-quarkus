package org.acme.exception;

public class ServiceException extends RuntimeException{

	private static final long serialVersionUID = 1L;

	public ServiceException(String message) {
		super(message);
	}
	
	public ServiceException(String format, Object...objects) {
		super(String.format(format, objects));
	}
}
