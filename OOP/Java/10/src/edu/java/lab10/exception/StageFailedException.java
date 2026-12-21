package edu.java.lab10.exception;

/**
 * Exception thrown by a worker thread when its stage of the report pipeline
 * cannot be completed. The title and the message are shown to the user.
 */
public class StageFailedException extends Exception {
	private final String title;

	/**
	 * @param title   Title of the error dialog
	 * @param message Text of the error
	 */
	public StageFailedException(String title, String message) {
		super(message);
		this.title = title;
	}

	/**
	 * @return Title of the error dialog
	 */
	public String getTitle() {
		return title;
	}
}
