package edu.java.lab8.exception;

/**
 * Exception thrown when the user doesn't specify a name for a search.
 */
public class EmptySearchNameException extends Exception {
	public EmptySearchNameException() {
		super("Error: No name specified for a search");
	}
}
