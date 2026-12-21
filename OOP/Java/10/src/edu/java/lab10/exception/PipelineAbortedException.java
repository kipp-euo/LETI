package edu.java.lab10.exception;

/**
 * Exception thrown to a worker thread that waits for a stage which will never
 * be reached, because another thread of the pipeline has failed.
 */
public class PipelineAbortedException extends Exception {
	/**
	 * @param reason Why the pipeline was stopped
	 */
	public PipelineAbortedException(String reason) {
		super(reason);
	}
}
