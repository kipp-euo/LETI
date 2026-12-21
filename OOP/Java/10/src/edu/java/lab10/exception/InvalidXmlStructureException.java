package edu.java.lab10.exception;

/**
 * Exception thrown when an XML file is well-formed,
 * but has an unexpected structure (wrong root element).
 */
public class InvalidXmlStructureException extends Exception {
	/**
	 * @param actualRoot   Name of the root element found in the file
	 * @param expectedRoot Name of the root element that was expected
	 */
	public InvalidXmlStructureException(String actualRoot, String expectedRoot) {
		super("Неверная структура XML: корневой элемент <" + actualRoot
				+ ">, ожидался <" + expectedRoot + ">");
	}
}
