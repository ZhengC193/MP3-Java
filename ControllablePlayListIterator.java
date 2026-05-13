package studiplayer.audio;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class ControllablePlayListIterator implements Iterator<AudioFile> {
    private final List<AudioFile> list;
    private int current; 
    
    
    
    
    
    
    // Konstruktor für Test C
    public ControllablePlayListIterator(List<AudioFile> inputList) {
        this.list = new ArrayList<>(inputList);
        this.current = 0;
    }

    // Konstruktor für Teilaufgabe F
    public ControllablePlayListIterator(List<AudioFile> inputList, String search, SortCriterion sortCriterion) {
        this.list = new ArrayList<>();
        String searchLower = (search == null) ? "" : search.toLowerCase();

        // Filterung
        for (AudioFile file : inputList) {
            String title = file.getTitle() != null ? file.getTitle().toLowerCase() : "";
            String author = file.getAuthor() != null ? file.getAuthor().toLowerCase() : "";
            String album = (file instanceof TaggedFile && ((TaggedFile) file).getAlbum() != null) 
                ? ((TaggedFile) file).getAlbum().toLowerCase() : "";

            if (searchLower.isEmpty() ||
                title.contains(searchLower) ||
                author.contains(searchLower) ||
                album.contains(searchLower)) {
                list.add(file);
            }
        }
        
        // debugging für nummer 10
        System.out.println("DEBUG: getCurrent() -> " + getCurrent());
        System.out.println("DEBUG: hasCurrent() -> " + hasCurrent());
        // Sortierung mit Fallback
        if (sortCriterion != null && sortCriterion != SortCriterion.DEFAULT) {
        	Comparator<AudioFile> comparator;
        	switch (sortCriterion) {
        	    case AUTHOR:
        	        comparator = new AuthorComparator();
        	        break;
        	    case ALBUM:
        	        comparator = new AlbumComparator();
        	        break;
        	    case TITLE:
        	        comparator = new TitleComparator();
        	        break;
        	    case DURATION:
        	        comparator = new DurationComparator();
        	        break;
        	    default:
        	        comparator = null; // oder throw new IllegalArgumentException
        	

            };
            
            if (comparator != null) {
                list.sort(comparator.thenComparing(new TitleComparator()));
            }

            // Debug-Ausgabe
            System.out.println("PlayList nach Filter und Sortierung:");
            for (AudioFile f : list) {
                System.out.println(" - " + f.getTitle() + " | " + f.getAuthor() + " | " + 
                    (f instanceof TaggedFile ? ((TaggedFile) f).getAlbum() : ""));
            }
        }

        current = 0;
    }

    public boolean hasNext() {
        return current < list.size();
    }

    // Gibt den nächsten Eintrag zurück und erhöht current
    public AudioFile next() {
         if (!hasNext()) {
            throw new java.util.NoSuchElementException("No more elements in iterator");
        }
        return list.get(current++);
    }

    // Sollte test g fixen, weil es jetzt den aktuellen zurückgibt
    public AudioFile current() {
        if (list.isEmpty()) {
            return null;
        }
        if (current == 0) {
            // Noch kein next() aufgerufen, daher erstes Element zurückgeben
            return list.get(0);
        } else if (current <= list.size()) {
            // Aktuelles Element ist das vorherige von current, da current der Index fürs nächste Element ist
            return list.get(current - 1);
        } else {
            // Falls current größer als list.size() (eigentlich sollte nicht passieren)
            return list.get(list.size() - 1);
        }
    }

    // springt auf genau dieses File
    public void jumpTo(AudioFile audioFile) {
        int index = list.indexOf(audioFile);
        if (index >= 0) {
            current = index + 1; // current zeigt auf nächstes Element, daher +1
        }
    }

    public AudioFile jumpToAudioFile(AudioFile audioFile) {
        int index = list.indexOf(audioFile);
        if (index >= 0) {
            current = index + 1;  
            return audioFile;     // übergebenes AudioFile zurückgeben
        }
        return null;              // falls nicht in Liste, null zurückgeben
    }

    // aufgabe 10 
    public AudioFile getCurrent() {
        if (hasCurrent()) {
            return list.get(current - 1);
        }
        return null;
    }


    public boolean hasCurrent() {
        return current > 0 && current <= list.size();
    }


    public void reset() {
        current = 0;
        
    }




}
