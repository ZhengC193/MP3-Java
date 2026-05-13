package studiplayer.audio;

import java.util.Map;

import studiplayer.basic.BasicPlayer;
import studiplayer.basic.TagReader;

public class TaggedFile extends SampledFile {
    private String album; // ← test erlaunt nur diese attribut

    // aufgabe 10  
    // Das Feld stopped ist entfernt, wir speichern den Zustand nicht als Attribut.

    @Override
    public void stop() {
        BasicPlayer.stop();
        // Zustand nicht als Attribut gespeichert
    }

    @Override
    public boolean isStopped() {
        // Zustand direkt von BasicPlayer abfragen oder false zurückgeben
        // Hier Beispiel: immer false, da kein Feld
        return false;
    }

    @Override
    public void play() {
        // kein Attribut 'stopped', einfach starten
        BasicPlayer.play(getPathname());
    }

    // Konstruktoren

    public TaggedFile() throws NotPlayableException {
        super("");
        readAndStoreTags();
    }

    public TaggedFile(String pathname) throws NotPlayableException {
        super(pathname);
        readAndStoreTags();
    }

    // pausestatus nicht als Attribut, deshalb Methoden passen

    public void togglePause() {
        BasicPlayer.togglePause();
        // Kein paused-Attribut
    }

    @Override
    public boolean isPaused() {
        // Beispiel: immer false zurückgeben, da kein Attribut
        return false;
    }

    // Aufgabe b: readAndStoreTags mit lokalen Variablen, keine Attribute außer album
    public void readAndStoreTags() throws NotPlayableException {
        try {
            Map<String, Object> tagMap = TagReader.readTags(getPathname());

            // Titel lokal speichern (in geerbtem Feld title)
            if (tagMap.containsKey("title") && tagMap.get("title") != null) {
                title = tagMap.get("title").toString().trim();
            }
            if (title == null || title.isEmpty()) {
                String filename = getFilename();
                int dotIndex = filename.lastIndexOf('.');
                title = (dotIndex != -1) ? filename.substring(0, dotIndex) : filename;
                System.out.println("Fallback für title: " + title);
            }

            // Autor lokal speichern (in geerbtem Feld author)
            if (tagMap.containsKey("author") && tagMap.get("author") != null) {
                author = tagMap.get("author").toString().trim();
            }
            if (author == null) {
                author = "";
            }

            // Album als einziges Attribut speichern
            if (tagMap.containsKey("album") && tagMap.get("album") != null) {
                album = tagMap.get("album").toString().trim();
            }
            if (album == null || album.isEmpty()) {
                album = " "; // Platzhalter mit Leerzeichen
            }

            // Dauer lokal speichern (in geerbtem Feld duration)
            if (tagMap.containsKey("duration") && tagMap.get("duration") != null) {
                duration = (Long) tagMap.get("duration");
            } else {
                duration = 0;
            }

            // Debug-Ausgabe zur Überprüfung
            System.out.println("Tags gelesen für: " + getFilename());
            System.out.println("  title:  '" + title + "'");
            System.out.println("  author: '" + author + "'");
            System.out.println("  album:  '" + album + "'");
            System.out.println("  duration: " + duration);

        } catch (RuntimeException e) {
            throw new NotPlayableException(getPathname(), "Fehler beim Lesen der Tags", e);
        }
    }

    private String extractAuthorFromTitle(String title) {
        System.out.println("Fallback für author aus title: " + title);
        return "Unbekannt"; // temporär!
    }

    // getter methode fürs test im b test
    public String getTitle() {
        return title; // aus AudioFile
    }

    public String getAuthor() {
        return author; // aus AudioFile
    }

    public String getAlbum() {
        return album;
    }

    public String formatPosition() {
        return timeFormatter(BasicPlayer.getPosition()); // abstract benötigt
    }

    public String formatDuration() {
        if (duration <= 0) {
            return "00:00"; // Rückgabe von "00:00" wenn keine gültige Dauer vorliegt
        }
        return timeFormatter(duration); // Format für eine gültige Dauer zurückgeben
    }

    // aufgabe e

    public String toString() {
        return String.format("%s - %s", getTrackInfo(), formatDuration());
    }

    public String getTrackInfo() {
        StringBuilder sb = new StringBuilder();
        if (!getAuthor().isBlank()) sb.append(getAuthor());
        if (!getTitle().isBlank()) {
            if (sb.length() != 0) sb.append(" - ");
            sb.append(getTitle());
        }
        if (!getAlbum().isBlank()) {
            if (sb.length() != 0) sb.append(" - ");
            sb.append(getAlbum());
        }
        return sb.toString();
    }

    // Stub-Methoden

    public void play1() throws NotPlayableException {
        // TODO Auto-generated method stub
    }

    @Override
    public String getFormattedString() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public String getPlayTime() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public int getElapsedSeconds() {
        // TODO Auto-generated method stub
        return 0;
    }

    @Override
    public void play(String string) throws NotPlayableException {
        // TODO Auto-generated method stub
    }

    @Override
    public String getName() {
        // TODO Auto-generated method stub
        return null;
    }

}
