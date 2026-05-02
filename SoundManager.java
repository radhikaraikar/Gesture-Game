package com.gesturegame;

import javafx.scene.media.AudioClip;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Simple sound manager using JavaFX AudioClip for low-latency SFX.
 * Falls back silently if audio files are missing.
 *
 * Place .wav or .mp3 files in src/main/resources/sounds/
 * Expected files: shoot.wav, explode.wav, special.wav, bomb.wav,
 *                 hit.wav, powerup.wav, wave.wav, gameover.wav
 */
public class SoundManager {

    private static final Map<String, AudioClip> clips = new HashMap<>();
    private static boolean enabled = true;

    static {
        String[] names = {"shoot","explode","special","bomb","hit","powerup","wave","gameover"};
        for (String name : names) {
            try {
                URL url = SoundManager.class.getResource("/sounds/" + name + ".wav");
                if (url != null) clips.put(name, new AudioClip(url.toExternalForm()));
            } catch (Exception e) {
                // Missing audio — silently skip
            }
        }
    }

    public static void play(String name) {
        if (!enabled) return;
        AudioClip clip = clips.get(name);
        if (clip != null) clip.play();
    }

    public static void setEnabled(boolean on) { enabled = on; }
    public static boolean isEnabled()         { return enabled; }
}
