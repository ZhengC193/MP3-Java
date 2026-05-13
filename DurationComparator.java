package studiplayer.audio;


import java.util.Comparator;

public class DurationComparator implements Comparator<AudioFile> {

    public int compare(AudioFile a1, AudioFile a2) {
        long d1 = getDuration(a1);
        long d2 = getDuration(a2);

        // Dateien mit kein Duration-Wert sollen zuerst kommen
        if (d1 <= 0 && d2 > 0) return -1;
        if (d2 <= 0 && d1 > 0) return 1;

        return Long.compare(d1, d2);
    }

    private long getDuration(AudioFile file) {
        try {
            if (file instanceof SampledFile) {
                return ((SampledFile) file).getDuration();
            }
        } catch (Exception e) {
            // 0 zurück geben beim fehlern
        }
        return 0;
    }
}
