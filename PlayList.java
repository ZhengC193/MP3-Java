package studiplayer.audio;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files; // ohne TextFileIO
import java.nio.file.Paths; // ohne TextFileIO
import java.util.ArrayList;
import java.util.AbstractMap;
import java.util.Comparator;
import java.util.List;
import java.util.Iterator;
import java.util.Map;
import java.util.stream.Collectors;

public class PlayList implements Iterable<AudioFile> {
    private String filename;
    // Initialisiere Iterator mit Priming auf erstes Element

    // Teilaufgabe a) Speichern der AudioFiles in einer Liste, fehler korriegieren
    // nächstes mal
    private List<AudioFile> list = new ArrayList<>();

    // Ansichtsliste: gefiltert und sortiert
    private List<AudioFile> view = new ArrayList<>();

    // Index für das aktuell abgespielte Lied in der view (Loop)
    private int currentIndex = -1; // -1 = keine Auswahl

    private String search;
    private SortCriterion sortCriterion;

    public PlayList() {
        this.search = "";
        this.sortCriterion = SortCriterion.DEFAULT;
        updateView();
    }

    public PlayList(String path) {
        this();
        loadFromM3U(path);
    }

    public boolean loadFromM3U(String pathname) {
        this.filename = pathname; // wichtig für getName()
        list.clear();
        currentIndex = -1;

        List<String> lines;
        try {
            lines = Files.readAllLines(Paths.get(pathname));
        } catch (IOException e) {
            throw new RuntimeException("Konnte M3U-Datei nicht lesen: " + pathname, e);
        }

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            try {
                AudioFile file = AudioFileFactory.createAudioFile(line);
                list.add(file);
            } catch (NotPlayableException e) {
                // überspringen
            }
        }

        updateView();
        return !view.isEmpty();
    }

    public void add(AudioFile file) {
        list.add(file);
        updateView();
    }

    public void remove(AudioFile file) {
        list.remove(file);
        updateView();
    }

    public int size() {
        return list.size();
    }

    public void saveAsM3U(String pathname) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(pathname))) {
            writer.write("# PlayList Export");
            writer.newLine();
            writer.newLine();
            for (AudioFile file : list) {
                writer.write(file.getPathname());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Fehler beim Schreiben der M3U-Datei: " + e.getMessage());
        }
    }

    public List<AudioFile> getList() { // für Tests
        return list;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
        updateView();  // WICHTIG: View muss aktualisiert werden
        if (!view.isEmpty()) {
            currentIndex = 0;  // nach Filter neu starten
        } else {
            currentIndex = -1;
        }
    }

    public SortCriterion getSortCriterion() {
        return sortCriterion;
    }

    public void setSortCriterion(SortCriterion sortCriterion) {
        this.sortCriterion = sortCriterion;
        updateView();  // WICHTIG: View muss aktualisiert werden
        if (!view.isEmpty()) {
            currentIndex = 0;  // nach Sortierung neu starten
        } else {
            currentIndex = -1;
        }
    }

    // Aktualisiert view durch Filter & Sort, behält currentIndex für den aktuellen Song bei
    private void updateView() {
        // Merke aktuellen Song vor Update
        AudioFile current = currentAudioFile();

        // Pair AudioFile with its original index for stable sorting
        List<Map.Entry<AudioFile, Integer>> paired = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            paired.add(new AbstractMap.SimpleEntry<>(list.get(i), i));
        }

        // Filter: nun wird auch das Album berücksichtigt
        paired = paired.stream()
            .filter(e -> {
                AudioFile af = e.getKey();
                return af != null && (search == null || search.isEmpty()
                    || (af.getTitle() != null && af.getTitle().toLowerCase().contains(search.toLowerCase()))
                    || (af.getAuthor() != null && af.getAuthor().toLowerCase().contains(search.toLowerCase()))
                    || (af.getAlbum() != null && af.getAlbum().toLowerCase().contains(search.toLowerCase())));
            })
            .collect(Collectors.toList());

        // Debug-Ausgabe Sortierkriterium
        System.out.println("Sortiere nach: " + sortCriterion);

        // Determine comparator based on sortCriterion
        Comparator<Map.Entry<AudioFile, Integer>> comp;
        switch (sortCriterion) {
            case DURATION:
                System.out.println("Sortiere nach Dauer");
                comp = Comparator.comparingLong(e -> {
                    AudioFile af = e.getKey();
                    if (af instanceof SampledFile) {
                        return ((SampledFile) af).getDuration();
                    }
                    return Long.MAX_VALUE; // Nicht-SampledFiles ans Ende sortieren
                });
                break;

            case AUTHOR:
                System.out.println("Sortiere nach Autor mit Fallback auf Titel");
                // Hier: case-sensitive natural order, nulls werden vorangestellt
                comp = Comparator.comparing(
                        (Map.Entry<AudioFile, Integer> e) -> e.getKey().getAuthor(),
                        Comparator.nullsFirst(Comparator.naturalOrder())
                );
                break;

            case TITLE:
                System.out.println("Sortiere nach Titel");
                // Hier: case-sensitive natural order, nulls werden ans Ende gesetzt
                comp = Comparator.comparing(
                        (Map.Entry<AudioFile, Integer> e) -> e.getKey().getTitle(),
                        Comparator.nullsLast(Comparator.naturalOrder())
                );
                break;

            case ALBUM:
                System.out.println("Sortiere nach Album");
                comp = Comparator.comparing(
                        (Map.Entry<AudioFile, Integer> e) -> e.getKey().getAlbum(),
                        Comparator.nullsLast(Comparator.naturalOrder())
                );
                break;

            default:
                System.out.println("Sortiere nach Originalreihenfolge");
                comp = Comparator.comparingInt(Map.Entry::getValue);
                break;
        }

        // Vor Sortierung debuggen
        System.out.println("Vor Sortierung:");
        for (var e : paired) {
            System.out.println("Autor: '" + e.getKey().getAuthor() + "', Titel: '" + e.getKey().getTitle() + "'");
        }

        // Stable sort: primary by criterion, secondary by original index
        paired.sort(comp.thenComparing(Map.Entry::getValue));

        // Nach Sortierung debuggen
        System.out.println("Nach Sortierung:");
        for (var e : paired) {
            System.out.println("Autor: '" + e.getKey().getAuthor() + "', Titel: '" + e.getKey().getTitle() + "'");
        }

        // Build view from paired list
        view = paired.stream()
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());

        // Wiederherstellen der aktuellen Position
        if (current != null && view.contains(current)) {
            currentIndex = view.indexOf(current);
        } else if (!view.isEmpty()) {
            // Wenn kein aktives Lied, setze auf erstes Element
            currentIndex = 0;
        } else {
            currentIndex = -1;
        }
    }

    // currentAudioFile() Methode für das aktuell abgespielte Lied
    public AudioFile currentAudioFile() {
        if (currentIndex >= 0 && currentIndex < view.size()) {
            return view.get(currentIndex);
        }
        return null;
    }

    // nextSong() jetzt mit Loop in view
    public void nextSong() {
        if (view.isEmpty()) {
            currentIndex = -1;
            return;
        }
        if (currentIndex < 0 || currentIndex >= view.size()) {
            currentIndex = 0;
        } else {
            currentIndex = (currentIndex + 1) % view.size();
        }
    }

    private List<AudioFile> getView() {
        return view;
    }

    private String currentAudioFileInfo() {
        if (currentIndex >= 0 && currentIndex < view.size()) {
            AudioFile af = view.get(currentIndex);
            return af.getAuthor() + " - " + af.getTitle() + " - " + af.getAlbum() + " - " + formatDuration(af);
        }
        return "kein Song";
    }

    private String formatDuration(AudioFile af) {
        long dur = 0;
        if (af instanceof SampledFile) dur = ((SampledFile) af).getDuration();
        long seconds = dur / 1_000_000_000L; // je nach Einheit anpassen!
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    public void advance() {
        nextSong(); // entspricht dem Weiterspringen zum nächsten Lied (mit Loop)
    }

    public AudioFile getCurrentSong() {
        return currentAudioFile();
    }

    public void setCurrentSong(AudioFile song) {
        if (song == null) return;
        int idx = view.indexOf(song);
        if (idx >= 0) currentIndex = idx;
    }

    public AudioFile jumpToAudioFile(AudioFile song) { // für Tests
        setCurrentSong(song);
        return currentAudioFile();
    }

    public boolean hasNext() {
        return !view.isEmpty();
    }

    public String getName() {
        return filename != null ? filename : "PlayList";
    }

    public int getCount() {
        return list.size();
    }

    public AudioFile get(int i) {
        return list.get(i);
    }

    public boolean isEmpty() {
        return list.isEmpty(); // Stelle sicher, dass list nicht null ist
    }

    public void clear() {
        list.clear();
        updateView();
    }

    public Iterator<AudioFile> iterator() {
        return view.iterator();
    }

    public void setFilter(String search2) {
        // TODO Auto-generated method stub
        setSearch(search2);
    }
}
