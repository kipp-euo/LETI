package edu.java.lab10.ui;

import java.awt.FileDialog;
import java.awt.Frame;

/**
 * Standard file chooser used by the window.
 *
 * @author Beznogov A.V.
 * @version 6.0
 */
final class FileDialogs {
	private FileDialogs() {
	}

	/**
	 * Shows a file chooser dialog and returns the full name of the chosen file.
	 *
	 * @param owner Window that owns the dialog
	 * @param title Title of the dialog window
	 * @param mode  FileDialog.LOAD or FileDialog.SAVE
	 * @return Full file name, or null if the user cancelled the dialog
	 */
	static String choose(Frame owner, String title, int mode) {
		FileDialog dialog = new FileDialog(owner, title, mode);
		dialog.setFile("*.xml");
		dialog.setVisible(true); // Ask the user for a file
		if (dialog.getFile() == null) {
			return null; // The user pressed "cancel"
		}
		return dialog.getDirectory() + dialog.getFile();
	}
}
