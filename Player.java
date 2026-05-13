package studiplayer.ui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import studiplayer.audio.AudioFile;
import studiplayer.audio.NotPlayableException;
import studiplayer.audio.PlayList;
import studiplayer.audio.SortCriterion;

import java.net.URL;

public class Player extends Application {

    // Konstanten für Standardwerte
    public static final String DEFAULT_PLAYLIST = "playlists/DefaultPlayList.m3u";
    private static final String PLAYLIST_DIRECTORY = "playlists";  // Standardverzeichnis für Playlisten
    private static final String INITIAL_PLAY_TIME_LABEL = "00:00"; // Startzeit-Anzeige
    private static final String NO_CURRENT_SONG = " - ";           // Platzhalter für keinen aktuellen Song

    // Wiedergabeliste und Testmodus-Flag
    private PlayList playList = new PlayList();       // Kernkomponente für Audiofiles
    private boolean useCertPlayList = false;          // Flag für Testmodus (Zertifizierungstests)

    // Player-Zustände für interne Steuerung
    private enum PlayerState { STOPPED, PLAYING, PAUSED }
    private PlayerState playerState = PlayerState.STOPPED;  // Startzustand

    // UI-Komponenten
    private Button playButton;
    private Button pauseButton;
    private Button stopButton;
    private Button nextButton;
    private Label playListLabel;
    private Label playTimeLabel;
    private Label currentSongLabel;
    private ChoiceBox<SortCriterion> sortChoiceBox;  // Auswahl für Sortierkriterien
    private TextField searchTextField;               // Suchfeld für Filter
    private Button filterButton;
    private SongTable songTable;                     // Tabellenkomponente für Songs

    // Thread-Handling
    private PlayerThread playerThread = null;        // Thread für Audio-Wiedergabe
    
    // Steuerungsflags für Thread-Synchronisation
    private volatile boolean paused = false;          // Pausenzustand
    private volatile boolean stopped = true;           // Stop-Zustand

    public Player() {
        // Standardkonstruktor
    }

    public void start(Stage stage) throws Exception {
        stage.setTitle("APA Player");  // Fenstertitel

        // Playlist laden - entweder Testmodus oder Benutzerauswahl
        if (useCertPlayList) {
            // Testmodus: Standardplaylist laden
            loadPlayList(DEFAULT_PLAYLIST);
        } else {
            try {
                // Dialog zur Playlist-Auswahl
                FileChooser chooser = new FileChooser();
                chooser.setInitialDirectory(new java.io.File(PLAYLIST_DIRECTORY));
                chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("M3U Playlists", "*.m3u"));
                java.io.File selected = chooser.showOpenDialog(stage);
                if (selected != null) {
                    loadPlayList(selected.getPath());  // Benutzerauswahl
                } else {
                    loadPlayList(DEFAULT_PLAYLIST);    // Fallback
                }
            } catch (Exception e) {
                loadPlayList(DEFAULT_PLAYLIST);        // Fehlerfall
            }
        }

        // Hauptlayout (BorderPane: top, center, bottom)
        BorderPane borderPane = new BorderPane();

        // Songtabelle initialisieren und zentrieren
        songTable = new SongTable(playList);
        borderPane.setCenter(songTable);

        // Event-Handler für Song-Auswahl in Tabelle
        songTable.setOnMouseClicked(event -> {
            AudioFile selected = songTable.getSelectedSong();
            if (selected != null && selected != playList.getCurrentSong()) {
                playList.setCurrentSong(selected);  // Neuen aktuellen Song setzen
                
                // Bei laufender Wiedergabe neu starten
                if (playerThread != null) {
                    terminateThreads(false);
                    paused = false;
                    stopped = false;
                    startThreads(false);
                }
                
                // UI aktualisieren
                Platform.runLater(() -> {
                    updateSongInfo();
                    updateButtonStates();
                });
            }
        });

        // Filterbereich (oben im Layout)
        HBox filterForm = new HBox(10);
        filterForm.setPadding(new Insets(10));
        sortChoiceBox = new ChoiceBox<>();
        sortChoiceBox.getItems().addAll(SortCriterion.values());  // Alle Sortierkriterien einfügen
        searchTextField = new TextField();
        filterButton = new Button("Filtern");
        filterForm.getChildren().addAll(
            new Label("Sortierung:"), sortChoiceBox,
            new Label("Suche:"), searchTextField,
            filterButton
        );
        TitledPane filterPane = new TitledPane("Filter", filterForm);
        filterPane.setCollapsible(false);  // Immer sichtbar
        borderPane.setTop(filterPane);

        // Info- und Buttonbereich (unten)
        VBox bottomVBox = new VBox(10);
        bottomVBox.setPadding(new Insets(10));
        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(10);
        infoGrid.setVgap(5);
        
        // Labels für Player-Informationen
        playListLabel = new Label(NO_CURRENT_SONG);
        playTimeLabel = new Label(INITIAL_PLAY_TIME_LABEL);
        currentSongLabel = new Label(NO_CURRENT_SONG);
        
        // Layout für Info-Labels
        infoGrid.add(new Label("Playliste:"), 0, 0);
        infoGrid.add(playListLabel, 1, 0);
        infoGrid.add(new Label("Laufzeit:"), 0, 1);
        infoGrid.add(playTimeLabel, 1, 1);
        infoGrid.add(new Label("Aktueller Song:"), 0, 2);
        infoGrid.add(currentSongLabel, 1, 2);
        
        // Button-Bar
        HBox buttonBox = new HBox(10);
        playButton = createButton("play.jpg");
        pauseButton = createButton("pause.jpg");
        stopButton = createButton("stop.jpg");
        nextButton = createButton("next.jpg");
        buttonBox.getChildren().addAll(playButton, pauseButton, stopButton, nextButton);
        
        // Zusammenbau der unteren Komponenten
        bottomVBox.getChildren().addAll(infoGrid, buttonBox);
        borderPane.setBottom(bottomVBox);

        // Szene erstellen und anzeigen
        Scene scene = new Scene(borderPane, 600, 400);
        stage.setScene(scene);
        stage.show();

        // ===== EVENT-HANDLER =====
        
        // Filter-Button: Wendet Suchfilter und Sortierung an
        filterButton.setOnAction(event -> {
            String search = searchTextField.getText().trim().toLowerCase();
            playList.setFilter(search);  // Filter setzen
            
            SortCriterion selected = sortChoiceBox.getValue();
            if (selected != null) {
                playList.setSortCriterion(selected);  // Sortierung anwenden
            }
            songTable.refreshSongs();  // Tabelle aktualisieren
        });

        // Play-Button: Startet Wiedergabe
        playButton.setOnAction(event -> {
            paused = false;
            stopped = false;
            playerState = PlayerState.PLAYING;
            
            // Thread starten oder fortsetzen
            if (playerThread == null || !playerThread.isAlive()) {
                playerThread = new PlayerThread();
                playerThread.start();
            } else {
                synchronized (playerThread) {
                    playerThread.notifyAll();  // Thread aufwecken
                }
            }
            updateButtonStates();
        });

        // Pause-Button: Toggelt Pausen-Zustand
        pauseButton.setOnAction(event -> {
            paused = !paused;  // Zustand umkehren
            
            if (paused) {
                playerState = PlayerState.PAUSED;
                // Thread benachrichtigen
                if (playerThread != null) {
                    synchronized (playerThread) {
                        playerThread.notifyAll();
                    }
                }
            } else {
                playerState = PlayerState.PLAYING;
                stopped = false;
                // Thread fortsetzen
                if (playerThread != null && playerThread.isAlive()) {
                    synchronized (playerThread) {
                        playerThread.notifyAll();
                    }
                }
            }
            updateButtonStates();
        });

        // Stop-Button: Stoppt Wiedergabe
        stopButton.setOnAction(event -> {
            paused = false;
            stopped = true;
            playerState = PlayerState.STOPPED;
            terminateThreads(false);  // Thread beenden
            playTimeLabel.setText(INITIAL_PLAY_TIME_LABEL);  // Zeit zurücksetzen
            updateButtonStates();
        });

        // Next-Button: Springt zum nächsten Song
        nextButton.setOnAction(event -> {
            if (playList.hasNext()) {
                terminateThreads(false);  // Aktuelle Wiedergabe stoppen
                playList.nextSong();      // Nächster Song
                paused = false;
                stopped = false;
                playerState = PlayerState.PLAYING;
                startThreads(false);      // Neue Wiedergabe starten
                
                // UI aktualisieren
                Platform.runLater(() -> {
                    updateButtonStates();
                    songTable.selectSong(playList.getCurrentSong());  // Auswahl in Tabelle
                    updateSongInfo();
                });
            }
        });

        // Initiale UI-Aktualisierung
        playList.setSearch("");
        if (!playList.isEmpty() && playList.currentAudioFile() == null) {
            playList.setCurrentSong(playList.getList().get(0));  // Ersten Song auswählen
        }
        playListLabel.setText(DEFAULT_PLAYLIST);
        updateSongInfo();
        updateButtonStates();
    }

    public static void main(String[] args) {
        launch(args);  // JavaFX starten
    }

    // ===== HILFSMETHODEN =====

    // Erstellt grafische Buttons mit Icons
    public Button createButton(String iconfile) {
        try {
            // Icon aus Ressourcen laden
            URL url = getClass().getResource("/icons/" + iconfile);
            Image icon = new Image(url.toString());
            ImageView iv = new ImageView(icon);
            iv.setFitWidth(20);
            iv.setFitHeight(20);
            
            // Button konfigurieren
            Button button = new Button("", iv);
            button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            button.setStyle("-fx-background-color: #fff;");
            return button;
        } catch (Exception e) {
            System.out.println("Bild nicht gefunden: icons/" + iconfile);
            return new Button(iconfile);  // Fallback: Textbutton
        }
    }

    // Startet Wiedergabe-Threads
    private void startThreads(boolean onlyTimer) {
        if (!onlyTimer) {
            if (playerThread == null || !playerThread.isAlive()) {
                // Neuen Thread starten
                playerThread = new PlayerThread();
                playerThread.start();
            } else {
                // Schlafenden Thread aufwecken
                synchronized (playerThread) {
                    playerThread.notifyAll();
                }
            }
        }
    }

    // Beendet Wiedergabe-Threads
    private void terminateThreads(boolean onlyTimer) {
        paused = false;
        stopped = true;
        
        // UI zurücksetzen
        Platform.runLater(() -> {
            playTimeLabel.setText(INITIAL_PLAY_TIME_LABEL);
            updateButtonStates();
        });
        
        if (!onlyTimer && playerThread != null) {
            playerThread.terminate();  // Thread stoppen
            try {
                playerThread.join();   // Auf Beendigung warten
            } catch (InterruptedException ignored) {}
            playerThread = null;
        }
    }

    // Aktualisiert Button-Zustände basierend auf Playerstatus
    private void updateButtonStates() {
        boolean hasCurrent = !playList.isEmpty() && playList.getCurrentSong() != null;
        
        // Logik für Button-Aktivierung:
        boolean enablePlay = hasCurrent && (playerState == PlayerState.STOPPED);
        boolean enablePause = hasCurrent && (playerState == PlayerState.PLAYING || playerState == PlayerState.PAUSED);
        boolean enableStop  = hasCurrent && (playerState == PlayerState.PLAYING || playerState == PlayerState.PAUSED);
        boolean enableNext  = hasCurrent;
        
        // Buttons aktivieren/deaktivieren
        playButton.setDisable(!enablePlay);
        pauseButton.setDisable(!enablePause);
        stopButton.setDisable(!enableStop);
        nextButton.setDisable(!enableNext);
    }

    // Aktualisiert Song-Informationen im UI
    private void updateSongInfo() {
        AudioFile current = playList.getCurrentSong();
        if (current != null) {
            currentSongLabel.setText(current.toString());  // Song-Details anzeigen
        } else {
            currentSongLabel.setText(NO_CURRENT_SONG);    // Platzhalter
            playTimeLabel.setText(INITIAL_PLAY_TIME_LABEL);
        }
    }

    // ===== INNERE THREAD-KLASSE FÜR WIEDERGABE =====
    private class PlayerThread extends Thread {
        private volatile boolean stopped = false;  // Thread-sichere Stop-Flag
        private AudioFile currentAudioFile;        // Aktuell wiedergegebene Datei

        // Beendet den Thread sauber
        public void terminate() {
            stopped = true;
            if (currentAudioFile != null) {
                currentAudioFile.stop();  // Audio stoppen
            }
            interrupt();  // Thread unterbrechen
        }

        public void run() {
            // Hauptloop für Wiedergabe
            while (!stopped) {
                // Bei Pause: Thread warten lassen
                synchronized (this) {
                    while (Player.this.paused) {
                        try {
                            wait();  // Pause-Modus
                        } catch (InterruptedException e) {
                            if (stopped) return;
                        }
                    }
                }

                currentAudioFile = playList.getCurrentSong();
                if (currentAudioFile == null) break;  // Kein Song verfügbar

                //  aktualisieren aktualisiert den auswahl und info der ui
                Platform.runLater(() -> {
                    songTable.selectSong(currentAudioFile);
                    updateSongInfo();
                    updateButtonStates();
                });

                try {
                    long startTime = System.currentTimeMillis();
                    int totalElapsed = 0;  // Gesamtspielzeit (inkl. Pausen)

                    // Zeitdisplay zurücksetzen
                    Platform.runLater(() -> playTimeLabel.setText(INITIAL_PLAY_TIME_LABEL));
                    
                    // Audiofile abspielen
                    currentAudioFile.play();

                    // Playback-Schleife
                    while (!stopped && !Player.this.stopped) {
                        if (Player.this.paused) {
                            // Pausenzeit berechnen
                            totalElapsed += (int) ((System.currentTimeMillis() - startTime) / 1000);
                            
                            // Auf Aufhebung der Pause warten
                            synchronized (this) {
                                while (Player.this.paused && !stopped) {
                                    wait();
                                }
                            }
                            startTime = System.currentTimeMillis();  // Neuer Start
                        } else {
                            // Aktuelle Spielzeit berechnen
                            int currentElapsed = (int) ((System.currentTimeMillis() - startTime) / 1000);
                            int displayTime = totalElapsed + currentElapsed;
                            
                            // Zeit im UI aktualisieren
                            Platform.runLater(() -> playTimeLabel.setText(formatTime(displayTime)));
                            
                            Thread.sleep(200);  // laut 11 powerpoint im moodle, wartet es dann 200ms also 2s
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Playback error: " + e.getMessage());
                } finally {
                    // Sicherstellen, dass Audio gestoppt wird
                    if (currentAudioFile != null) {
                        currentAudioFile.stop();
                    }
                }

                // Thread sollte stoppen?????
                
                if (stopped || Player.this.stopped) break;

                // Nächsten Song abspielen fak
                if (playList.hasNext()) {
                    playList.nextSong();
                } else {
                    Player.this.stopped = true;  // Playlist-Ende
                    break;
                }
            }

            // Nach Beenden UI zurücksetzen
            Player.this.stopped = true;
            Platform.runLater(() -> {
                playTimeLabel.setText(INITIAL_PLAY_TIME_LABEL);
                updateButtonStates();
            });
        }
    }    
    
    // Lädt Playlist
    public void loadPlayList(String pathname) {
        String toLoad = (pathname == null || pathname.isBlank()) ? DEFAULT_PLAYLIST : pathname;
        playList.loadFromM3U(toLoad);  // Playlist parsen
        
        // Filter zurücksetzen
        playList.setSearch("");
        
        // Aktuellen Song initialisieren 
        if (!playList.isEmpty() && playList.currentAudioFile() == null) {
            playList.setCurrentSong(playList.getList().get(0));
        }
        
        // Player- zurücksetzen
        stopped = false;
        paused = false;
        
        
        //aktualisiert die ui
        Platform.runLater(() -> {
            if (playListLabel != null) {
                playListLabel.setText(toLoad);  //  zeigt den pfad an
            }
            if (songTable != null) {
                songTable.refreshSongs();  // Tabelle neu laden
            }
            updateButtonStates();  // die buttons updaten
        });
    }
    
    // Setter für Test
    public void setUseCertPlayList(boolean value) {
        this.useCertPlayList = value;
    }
    
    
    //ändert die sekunden in minuten und sekunden um
    
    private String formatTime(int seconds) {
        int min = seconds / 60;
        int sec = seconds % 60;
        return String.format("%02d:%02d", min, sec);  
    }
}