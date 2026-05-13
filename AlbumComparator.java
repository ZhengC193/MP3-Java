package studiplayer.audio;

import java.util.Comparator;

public class AlbumComparator implements Comparator<AudioFile> {

  
    public int compare(AudioFile af1, AudioFile af2) {
    	//beide MÜSSEN taggedfiles haben, dami sie einen album besitzen

    	boolean isTF1 = af1 instanceof TaggedFile;
        boolean isTF2 = af2 instanceof TaggedFile;

        if (isTF1 && isTF2) {
            String album1 = ((TaggedFile) af1).getAlbum();
            String album2 = ((TaggedFile) af2).getAlbum();
            //  null-sicher
            if (album1 == null) album1 = "";
            if (album2 == null) album2 = "";
            return album1.compareToIgnoreCase(album2);
        }

        //  weenn nur af1 ein TaggedFile ist, ist es größer
        if (isTF1 && !isTF2) return 1;

        // Wenn nur af2 ein TaggedFile ist, ist es größer
        if (!isTF1 && isTF2) return -1;

        // Wenn beide keine TaggedFiles sind, sind sie "gleich"
        return 0;
    }
}
