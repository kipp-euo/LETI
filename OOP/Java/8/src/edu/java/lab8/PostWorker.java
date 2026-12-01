package edu.java.lab8;

import javax.swing.SwingUtilities;
import edu.java.lab8.ui.MainWindow;

/**
 * Entry point of the Post Office Worker application.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
public class PostWorker {
	/**
	 * Shows the main window on the event dispatch thread.
	 *
	 * @param args Command line arguments (not used)
	 */
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new MainWindow().show());
	}
}
