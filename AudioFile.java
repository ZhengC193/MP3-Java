package studiplayer.audio;

public abstract class AudioFile {  // Nicht mehr abstract!

    private int length;
    
    
    
    
    
    
    protected String pathname = ""; // ist Titel
    private String filename = ""; // XXXX
    protected  String author = "" ;// author beide zu protected wechseln
    protected String title = ""; // Titel
       protected boolean paused = false;
        //benötigt fürs aufgabe 10
       public abstract void togglePause();
        public boolean isPaused() { return false; }
    
        public boolean isStopped() { return true; }
        public abstract void stop();
        
        
    public AudioFile(int length) {
        this.length = length;
    }

    // Hauptkonstruktor
    public AudioFile(String filePath) throws NotPlayableException {
        pathname = filePath;
        parsePathname(filePath);
        parseFilename(filename);
    }
    
    // Getter Methoden
    public String getPathname() {
        return pathname;
    }

    public String getFilename() {
        return filename;
    }

    public String getAuthor() {
        return author;
    }

    public String getTitle() {
        return title;
    }

    // Parse Pathname
    public void parsePathname(String path) { 
        if (path == null || path.length() == 0) {
            pathname = "";
            filename = "";
            return;
        }
        
        // jetzt erst replaceAll aufrufen
        path = path.replaceAll("^\\d+:\\s*", ""); //sehr wichtig für letzte test vom b 
        

        // Betriebssystemabfrage
        String osName = System.getProperty("os.name").toLowerCase(); // 'getProperty' verwendet

        boolean istWindows = osName.indexOf("win") != -1;
        char trenner = istWindows ? '\\' : '/';

        // Laufwerksbuchstabe unter Linux
        if (!istWindows && path.length() >= 3 && path.charAt(1) == ':'
                && (path.charAt(2) == '/' || path.charAt(2) == '\\')) {
            char lw = path.charAt(0);
            if (lw >= 'a' && lw <= 'z') {
                lw = (char) (lw - 32);
            }
            path = "/" + lw + path.substring(2);
        }

        String passt = "";
        boolean letzteT = false; // letzteT=letztetrenner

        for (int i = 0; i < path.length(); i++) {
            char c = path.charAt(i);
            if (c == '/' || c == '\\') {
                if (!letzteT) {
                    passt += trenner;
                    letzteT = true;
                }
            } else {
                passt += c;
                letzteT = false;
            }
        }

        // Entfernen von Leerzeichen links und rechts
        int start = 0;
        while (start < passt.length() && passt.charAt(start) == ' ') {
            start++;
        }

        int end = passt.length() - 1;
        while (end >= 0 && passt.charAt(end) == ' ') {
            end--;
        }

        String pfad = ""; // entfernt das unnötige davon im Testen
        for (int i = start; i <= end && i < passt.length(); i++) {
            pfad += passt.charAt(i);
        }

        pathname = pfad;

        // Filename extrahieren
        int letzterIndex = -1;
        for (int i = pathname.length() - 1; i >= 0; i--) {
            if (pathname.charAt(i) == trenner) {
                letzterIndex = i;
                break;
            }
        }

        if (letzterIndex != -1) {
            String name = "";
            for (int i = letzterIndex + 1; i < pathname.length(); i++) {
                name += pathname.charAt(i);
            }

            // Fehler im Dateinamen korrigieren
            int fnStart = 0;
            while (fnStart < name.length() && name.charAt(fnStart) == ' ') {
                fnStart++;
            }
            int fnEnd = name.length() - 1;
            while (fnEnd >= 0 && name.charAt(fnEnd) == ' ') {
                fnEnd--;
            }

            filename = "";
            for (int i = fnStart; i <= fnEnd && i < name.length(); i++) {
                filename += name.charAt(i);
            }
        } else {
            filename = pathname;
        }
    }

    // extraktion des Titels und Autors
    public void parseFilename(String fileName) { 
        author = "";
        title = "";

        if (fileName == null)
            return;

        boolean nurLeer = true;
        for (int i = 0; i < fileName.length(); i++) {
            if (fileName.charAt(i) != ' ') {
                nurLeer = false;
                break;
            }
        }
        if (nurLeer)
            return;

        String name = fileName;
        int Index = -1;
        for (int i = name.length() - 1; i >= 0; i--) {
            if (name.charAt(i) == '.') {
                Index = i;
                break;
            }
        }
        if (Index != -1) {
            name = name.substring(0, Index); // Dateiendung entfernen
        }

     //genau " - " dann beides leer
        if (name.equals(" - ")) {
            return;
        }

        //  genau "-" dann Titel ist "-"
        if (name.equals("-")) {
            title = "-";
            return;
        }

        int sIndex = name.indexOf(" - "); // sIndex sollte die teilen
        if (sIndex > 0) {
            String possibleAuthor = name.substring(0, sIndex);
            String possibleTitle = name.substring(sIndex + 3);

            if (entferneSpaces(possibleAuthor).length() > 0 && !possibleAuthor.equals("-")) {
                author = rASpaces(possibleAuthor);
            }

            if (entferneSpaces(possibleTitle).length() > 0) {
                title = rSpaces(rASpaces(possibleTitle));
            }
        } else {
            if (entferneSpaces(name).length() > 0 && !name.equals("-")) {
                title = rASpaces(name);
            } else if (name.equals("-")) {
                title = "-";
            }
        }
    }

    private String rSpaces(String input) { // Entfernt führende Leerzeichen
        int start = 0;
        while (start < input.length() && input.charAt(start) == ' ') {
            start++;
        }
        String result = "";
        for (int i = start; i < input.length(); i++) {
            result += input.charAt(i);
        }
        return result;
    }

    // Entfernt abschließende Leerzeichen
    private String rASpaces(String input) {
        int end = input.length();
        while (end > 0 && input.charAt(end - 1) == ' ') {
            end--;
        }
        String result = "";
        for (int i = 0; i < end; i++) {
            result += input.charAt(i);
        }
        return result;
    }

    // Entfernt alle Leerzeichen damit kein test mehr muckt
    private String entferneSpaces(String input) {
        String ohne = "";
        for (int i = 0; i < input.length(); i++) {
            if (input.charAt(i) != ' ') {
                ohne += input.charAt(i);
            }
        }
        return ohne;
    }

    // toString Methode
    public String toString() {
        if (author.length() == 0) {
            return title;
        }
        return author + " - " + title;
    }

    // ab hier aufgabe VA 07
    public void play(String string) throws NotPlayableException {}

    public abstract String formatDuration();

    public abstract String formatPosition();

    public static void main(String[] args) {}

    public String getAlbum() { return ""; }

    public String getFormattedString() { return ""; }

    public String getName() { return ""; }

    public String getPlayTime() { return ""; }

    public int getElapsedSeconds() { return 0; }
    
    public abstract void play() throws NotPlayableException;
    
    public int getLength() { return length; }
}