package Func;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.function.LongConsumer;

/**
 * Helper used by the AnalyzerFacade: hides how a text file is read
 * (opening the reader, looping over lines, counting bytes, closing it).
 */
public final class FileLoader {

	// utility class: no instances
	private FileLoader () { }


	/**
	 * Reads the whole file (UTF-8).
	 *
	 * @param onBytesRead called after every line with the number of bytes read so far in this file
	 */
	public static StringBuilder read ( File file , LongConsumer onBytesRead ) throws IOException {

		StringBuilder content = new StringBuilder() ;
		long bytesRead = 0 ;

		// try-with-resources: the reader is always closed, even when an error happens
		try ( BufferedReader reader = new BufferedReader(
				new InputStreamReader( new FileInputStream( file ) , StandardCharsets.UTF_8 ) ) ) {

			String line ;
			while ( ( line = reader.readLine() ) != null ) {

				content.append( line ).append( '\n' ) ;

				bytesRead += line.getBytes( StandardCharsets.UTF_8 ).length + 1 ;
				onBytesRead.accept( bytesRead ) ;
			}
		}

		return content ;
	}


	/** Same thing when no progress is needed. */
	public static StringBuilder read ( File file ) throws IOException {
		return read( file , bytes -> { } ) ;
	}

}
