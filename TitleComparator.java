package studiplayer.audio;


import java.util.Comparator;

public class TitleComparator implements Comparator<AudioFile> {
    public int compare(AudioFile o1, AudioFile o2) {
        if (o1 == null || o2 == null) {
            throw new RuntimeException("Null comparison not allowed");
        }
         
        String title1 = o1.getTitle() != null ? o1.getTitle() : "";
        String title2 = o2.getTitle() != null ? o2.getTitle() : "";
        
        // zurück für leere Titel
        if (title1.isEmpty() && !title2.isEmpty()) return -1;
        if (!title1.isEmpty() && title2.isEmpty()) return 1;
        if (title1.isEmpty() && title2.isEmpty()) return 0;
        
        // vgl
        return title1.compareTo(title2);
    }
} 