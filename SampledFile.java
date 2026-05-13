package studiplayer.audio;

import studiplayer.basic.BasicPlayer;

public abstract class SampledFile extends AudioFile {

    protected long duration;
    protected boolean isPlaying;

    public SampledFile(String pathname) throws NotPlayableException {
        super(pathname);
        duration = 0;
        isPlaying = false;
    }

    public void play() throws NotPlayableException {
        try {
            BasicPlayer.play(getPathname());
            isPlaying = true;
            // Simuliere 5 Sekunden Wiedergabe
            long startTime = System.currentTimeMillis();
            while ((System.currentTimeMillis() - startTime) < 5000) {
                Thread.sleep(200);
            }
        } catch (InterruptedException e) {
            isPlaying = false;
        } catch (RuntimeException e) {
            throw new NotPlayableException(getPathname(), "Fehler beim Abspielen", e);
        }
    }

    public void togglePause() {
        BasicPlayer.togglePause();
        // Pausenstatus nicht in isPlaying abbilden, isPlaying bleibt true wenn pausiert
    }

    public void stop() {
        BasicPlayer.stop();
        isPlaying = false;
    }

    public String formatDuration() {
        return timeFormatter(duration);
    }

    public String getFormattedPosition() {
        long currentPos = BasicPlayer.getPosition();
        return timeFormatter(currentPos);
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public long getDuration() {
        return duration;
    }

    public boolean isPlaying() {
        return isPlaying;
    }

    public static String timeFormatter(long timeInMicroseconds) {
        if (timeInMicroseconds < 0) {
            throw new RuntimeException("Time value underflows format");
        }

        long totalSeconds = timeInMicroseconds / 1_000_000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        if (minutes >= 100) {
            throw new RuntimeException("Time value overflows format");
        }

        return String.format("%02d:%02d", minutes, seconds);
    }

    // Abstrakte play1-Methode kannst du entfernen, wenn nicht benötigt
    //public abstract void play1() throws NotPlayableException;

}
