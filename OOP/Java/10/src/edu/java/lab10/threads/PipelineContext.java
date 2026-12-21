package edu.java.lab10.threads;

import java.io.File;

/**
 * Everything the three threads share.
 *
 * @param source   XML file that thread 1 loads
 * @param monitor  Monitor synchronizing the threads
 * @param table    Access to the table on the screen
 * @param listener Receiver of the progress and error messages
 */
record PipelineContext(File source, PipelineMonitor monitor, TableGateway table, PipelineListener listener) {
}
