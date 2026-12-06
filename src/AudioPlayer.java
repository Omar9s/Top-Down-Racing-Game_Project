import javafx.scene.input.KeyCode; // represents a keyboard button (like 1, 2, 3, or 0)
import javafx.scene.media.Media; // holds the audio file itself (the song)
import javafx.scene.media.MediaPlayer; // the player that plays, loops, and stops the song

import java.io.File; // used to find the song file on the computer if needed
import java.net.URL; // used to store the path/address of the song file

/**
 * Simple music player for the game.
 * Press 1, 2, or 3 to play a song, and press 0 to turn the music off.
 */
public class AudioPlayer {

    // List of all song file names inside src/audio/ we can add another songs
    private static final String[] TRACKS = {
        "song1.mp3", // song for button 1
        "song2.mp3", // song for button 2
        "song3.mp3"  // song for button 3
    };

    // Keeps track of the song playing right now, so we can stop it before starting a new one
    private MediaPlayer currentPlayer;

    /**
     * Runs whenever any key is pressed and checks if it is 1, 2, 3, or 0.
     */
    public void handleKey(KeyCode code) {
        if (code == null) {
            return; // if no key was detected, do nothing
        }
        switch (code) {
            case DIGIT1:  // top row "1" key
            case NUMPAD1: // numpad "1" key
                play(1);  // play song 1
                break;
            case DIGIT2:  // top row "2" key
            case NUMPAD2: // numpad "2" key
                play(2);  // play song 2
                break;
            case DIGIT3:  // top row "3" key
            case NUMPAD3: // numpad "3" key
                play(3);  // play song 3
                break;
            case DIGIT0:  // top row "0" key
            case NUMPAD0: // numpad "0" key
                stop();   // stop the music
                break;
            default:
                break;    // ignore all other keys (like W, A, S, D, arrows) so driving still works normally
        }
    }

    /**
     * Plays the chosen song number (1, 2, or 3) in a loop.
     */
    public void play(int trackNumber) {
        // Make sure the number is valid (between 1 and the number of songs we have)
        if (trackNumber < 1 || trackNumber > TRACKS.length) {
            return;
        }

        // Arrays start counting at 0, so song 1 is at index 0, song 2 at index 1, and so on
        String fileName = TRACKS[trackNumber - 1];

        // Find the full path to the song file
        String mediaUrl = resolveMediaUrl(fileName);
        if (mediaUrl == null) {
            System.out.println("WARNING: audio not found: " + fileName); // tell us if the file is missing
            return;
        }

        // Stop any song that is already playing so two songs never play on top of each other
        stop();

        try {
            Media media = new Media(mediaUrl); // load the mp3 file
            currentPlayer = new MediaPlayer(media); // create a player for this song
            currentPlayer.setCycleCount(MediaPlayer.INDEFINITE); // repeat the song forever until stopped
            currentPlayer.play(); // start playing the song!
        } catch (Exception e) {
            // If something goes wrong loading the file, print a message instead of crashing the game
            System.out.println("WARNING: could not play audio: " + fileName + " (" + e.getMessage() + ")");
            currentPlayer = null;
        }
    }

    /**
     * Stops the current song and frees its memory.
     */
    public void stop() {
        if (currentPlayer != null) { // only stop if a song is actually loaded
            currentPlayer.stop();    // stop the sound
            currentPlayer.dispose(); // free computer memory used by the old song
            currentPlayer = null;    // remember that nothing is playing now
        }
    }

    /**
     * Looks for the song file inside /audio/ in the app, or in the project folders on disk.
     */
    private static String resolveMediaUrl(String name) {
        // First, try loading from inside the compiled app (src/audio/ -> /audio/)
        URL url = AudioPlayer.class.getResource("/audio/" + name);
        if (url != null) {
            return url.toExternalForm(); // convert the URL to text that Media understands
        }

        // If not found there, check common project folders on disk
        String[] dirs = {"audio/", "src/audio/", "../audio/"};
        for (String dir : dirs) {
            File file = new File(dir + name);
            if (file.exists()) {
                return file.toURI().toString(); // convert file path to text that Media understands
            }
        }
        return null; // file was not found anywhere
    }
}
