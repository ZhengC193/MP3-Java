//aufgabe Va 08 neue folder gibt, fehler aus "audio."
package studiplayer.audio;

import java.io.File;

public class AudioFileFactory {

	// die methode muss throws notplayable exception bekommen, im aufgabe VA09 b)
	public static AudioFile createAudioFile(String path) throws NotPlayableException {
		
	    if (path == null || path.trim().isEmpty()) {
	        throw new NotPlayableException(path, "Pfad ist leer");
	    }

	    String lower = path.toLowerCase();
	    if (lower.endsWith(".wav")) {
	        return new WavFile(path);
	    } else if (lower.endsWith(".mp3") || lower.endsWith(".ogg")) {
	        return new TaggedFile(path);
	    } else {
	        throw new NotPlayableException(path, "Unbekannter Dateityp: " + path);
	    }
	}
} 