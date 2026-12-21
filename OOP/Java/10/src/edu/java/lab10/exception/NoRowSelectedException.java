package edu.java.lab10.exception;

/**
 * Exception thrown when the user doesn't select a row
 * before attempting to delete one.
 */
public class NoRowSelectedException extends Exception {
	public NoRowSelectedException() {
		super("Error: No row selected for deletion");
	}
}
