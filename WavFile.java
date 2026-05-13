package studiplayer.audio;

import studiplayer.basic.WavParamReader;

public class WavFile extends SampledFile {

    public WavFile(String pathname) throws NotPlayableException {
        super(pathname);
        readAndSetDurationFromFile();
    }

    public void readAndSetDurationFromFile() throws NotPlayableException {
        try {
            WavParamReader.readParams(getPathname());
            float frameRate = WavParamReader.getFrameRate();
            long numberOfFrames = WavParamReader.getNumberOfFrames();
            setDuration(computeDuration(numberOfFrames, frameRate));
        } catch (RuntimeException e) {
            throw new NotPlayableException(getPathname(), "Fehler beim Lesen der WAV-Datei", e);
        }
    }

    @Override
    public String toString() {
        String result = "";

        if (getAuthor() != null && !getAuthor().isEmpty()) {
            result += getAuthor() + " - ";
        }

        result += getTitle();

        String formattedDuration = formatDuration();
        result += " - " + formattedDuration;

        return result;
    }

    //für player
    public void play() throws NotPlayableException {
        // Simuliere Playback-Dauer von z. B. 5 Sekunden
        try {
            // Speichere den Startzeitpunkt (dies sollte in einem Feld gespeichert werden)
            long start = System.currentTimeMillis();
            // Simuliere, dass der Song 5 Sekunden lang "spielt"
            while ((System.currentTimeMillis() - start) < 5000) {
                Thread.sleep(200);  // pausiere kurz
            }
        } catch (InterruptedException e) {
            // Falls unterbrochen
        }
    }

    @Override
    public void togglePause() {
        super.togglePause();
    }

    @Override
    public void stop() {
        super.stop();
    }

    public static long computeDuration(long numberOfFrames, float frameRate) {
        return (long) ((numberOfFrames / frameRate) * 1_000_000); // Mikrosekunden
    }


	@Override
	public boolean isPaused() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean isStopped() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void play(String string) throws NotPlayableException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String formatPosition() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getFormattedString() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getName() {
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

}
