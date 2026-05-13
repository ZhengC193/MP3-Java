package studiplayer.audio;

import java.util.Comparator;

public class AuthorComparator implements Comparator<AudioFile> {
   
	public int compare(AudioFile o1, AudioFile o2) {
	    String a1 = o1.getAuthor();
	    String a2 = o2.getAuthor();
	    System.out.println("Comparing '" + o1.getAuthor() + "' with '" + o2.getAuthor() + "'");

	    boolean empty1 = (a1 == null || a1.trim().isEmpty());
	    boolean empty2 = (a2 == null || a2.trim().isEmpty());

	    if (empty1 && !empty2) {
	        return -1;  // o1 kommt vor o2
	    }
	    if (!empty1 && empty2) {
	        return 1;   // o2 kommt vor o1
	    }
	    if (empty1 && empty2) {
	        // Beide leer, dann nach Titel sortieren
	        String t1 = o1.getTitle();
	        String t2 = o2.getTitle();
	        return (t1 == null ? "" : t1).compareToIgnoreCase(t2 == null ? "" : t2);
	    }

	    // Sonst normale Autoren-Sortierung (case-insensitive)
	    return a1.compareToIgnoreCase(a2);

	}
}
