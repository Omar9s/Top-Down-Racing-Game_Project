import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.FloatControl;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.net.URL;
import java.util.Random;

/**
 * Manages all game sound effects (engine loops with smooth speed-based volume,
 * reverse alarm, tire-drift brake & oil slip, Forza-style boost & obstacle thump, horn).
 * Loads .wav files from src/sounds/ if present, otherwise synthesizes clean PCM audio.
 */
public class SoundManager {

    private static final float SAMPLE_RATE = 44100f;

    private final Clip carEngineClip;
    private final Clip bikeEngineClip;
    private final Clip truckEngineClip;
    private final Clip truckReverseClip;
    private final Clip brakeClip;
    private final Clip boostClip;
    private final Clip oilSlipClip;
    private final Clip obstacleClip;
    private final Clip hornClip;

    private double carVol = 0.0;
    private double bikeVol = 0.0;
    private double truckVol = 0.0;

    public SoundManager() {
        carEngineClip = loadOrSynthesize("car_engine.wav", createCarEngine());
        bikeEngineClip = loadOrSynthesize("bike_engine.wav", createBikeEngine());
        truckEngineClip = loadOrSynthesize("truck_engine.wav", createTruckEngine());
        truckReverseClip = loadOrSynthesize("reverse_beep.wav", createReverseBeep());
        brakeClip = loadOrSynthesize("brake.wav", createDriftSkid(0.50, 1020, 1480, false));
        boostClip = loadOrSynthesize("boost.wav", createForzaBoost());
        oilSlipClip = loadOrSynthesize("oil_slip.wav", createDriftSkid(0.85, 820, 1240, true));
        obstacleClip = loadOrSynthesize("obstacle.wav", createForzaObstacleHit());
        hornClip = loadOrSynthesize("horn.wav", createHornSound());
    }

    public void updateEngineSounds(double dt, double carSpeedRatio, double bikeSpeedRatio,
                                   double truckSpeedRatio, boolean truckReversing) {
        carVol = updateSmoothedEngine(carEngineClip, carVol, carSpeedRatio, dt);
        bikeVol = updateSmoothedEngine(bikeEngineClip, bikeVol, bikeSpeedRatio, dt);
        truckVol = updateSmoothedEngine(truckEngineClip, truckVol, truckSpeedRatio, dt);
        setLoopPlaying(truckReverseClip, truckReversing);
    }

    private double updateSmoothedEngine(Clip clip, double currentVol, double speedRatio, double dt) {
        double clamped = Math.max(0.0, Math.min(1.0, speedRatio));
        // Steeper curve so acceleration feels dramatic and maxSpeed sits at full volume
        double targetVol = clamped > 0 ? Math.pow(clamped, 1.45) : 0.0;
        double rate = (targetVol >= currentVol) ? 10.0 : 5.5;
        double nextVol = currentVol + (targetVol - currentVol) * Math.min(1.0, dt * rate);

        if (nextVol > 0.015) {
            setClipVolume(clip, nextVol);
            setLoopPlaying(clip, true);
        } else {
            nextVol = 0.0;
            setLoopPlaying(clip, false);
        }
        return nextVol;
    }

    public void playBrake() {
        playOnceIfReady(brakeClip);
    }

    public void playBoost() {
        playOnce(boostClip);
    }

    public void playOilSlip() {
        playOnce(oilSlipClip);
    }

    public void playObstacleHit() {
        playOnce(obstacleClip);
    }

    public void startHorn() {
        setClipVolume(hornClip, 0.75);
        setLoopPlaying(hornClip, true);
    }

    public void stopHorn() {
        setLoopPlaying(hornClip, false);
    }

    public void stopAll() {
        carVol = 0.0;
        bikeVol = 0.0;
        truckVol = 0.0;
        stopClip(carEngineClip);
        stopClip(bikeEngineClip);
        stopClip(truckEngineClip);
        stopClip(truckReverseClip);
        stopClip(brakeClip);
        stopClip(boostClip);
        stopClip(oilSlipClip);
        stopClip(obstacleClip);
        stopClip(hornClip);
    }

    private void setClipVolume(Clip clip, double volumeRatio) {
        if (clip == null || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        double clamped = Math.max(0.0, Math.min(1.0, volumeRatio));
        // Maps 0..1 smoothly from -32 dB (quiet crawl) up to 0 dB (maxSpeed roar)
        double linear = 0.025 + 0.975 * clamped;
        float dB = (float) (20.0 * Math.log10(linear));
        dB = Math.max(gain.getMinimum(), Math.min(Math.min(0.0f, gain.getMaximum()), dB));
        gain.setValue(dB);
    }

    private void setLoopPlaying(Clip clip, boolean shouldPlay) {
        if (clip == null) {
            return;
        }
        if (shouldPlay) {
            if (!clip.isRunning()) {
                clip.setFramePosition(0);
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            }
        } else if (clip.isRunning()) {
            clip.stop();
        }
    }

    private void playOnce(Clip clip) {
        if (clip == null) {
            return;
        }
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    private void playOnceIfReady(Clip clip) {
        if (clip == null || clip.isRunning()) {
            return;
        }
        clip.setFramePosition(0);
        clip.start();
    }

    private void stopClip(Clip clip) {
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    private Clip loadOrSynthesize(String fileName, byte[] fallbackPcm) {
        Clip fromFile = tryLoadWav(fileName);
        if (fromFile != null) {
            return fromFile;
        }
        return createClipFromPcm(fallbackPcm);
    }

    private Clip tryLoadWav(String fileName) {
        try {
            URL url = SoundManager.class.getResource("/sounds/" + fileName);
            if (url != null) {
                try (AudioInputStream ais = AudioSystem.getAudioInputStream(url)) {
                    Clip clip = AudioSystem.getClip();
                    clip.open(ais);
                    return clip;
                }
            }
            String[] dirs = {"sounds/", "src/sounds/", "../sounds/"};
            for (String dir : dirs) {
                File f = new File(dir + fileName);
                if (f.exists()) {
                    try (AudioInputStream ais = AudioSystem.getAudioInputStream(f)) {
                        Clip clip = AudioSystem.getClip();
                        clip.open(ais);
                        return clip;
                    }
                }
            }
        } catch (Exception ignored) {
            // Fall back to synthesized audio if external file fails to load
        }
        return null;
    }

    private Clip createClipFromPcm(byte[] pcm) {
        try {
            AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(Clip.class, format);
            if (!AudioSystem.isLineSupported(info)) {
                return null;
            }
            Clip clip = (Clip) AudioSystem.getLine(info);
            try (AudioInputStream ais = new AudioInputStream(
                    new ByteArrayInputStream(pcm), format, pcm.length / 2)) {
                clip.open(ais);
            }
            return clip;
        } catch (Exception e) {
            return null;
        }
    }

    // ---------- Synthesized Sound Generators (16-bit signed little-endian PCM) ----------

    private byte[] createCarEngine() {
        int samples = (int) SAMPLE_RATE * 2; // 2.0s seamless loop
        double[] buf = new double[samples];
        Random rng = new Random(101);
        double air = 0;
        for (int i = 0; i < samples; i++) {
            double t = i / SAMPLE_RATE;
            double raw = rng.nextDouble() * 2 - 1;
            air = 0.92 * air + 0.08 * raw;
            double wave = 0.55 * Math.sin(2 * Math.PI * 72 * t)
                    + 0.35 * Math.sin(2 * Math.PI * 144 * t)
                    + 0.18 * Math.sin(2 * Math.PI * 216 * t)
                    + 0.08 * Math.sin(2 * Math.PI * 288 * t);
            double pulse = 0.86 + 0.14 * Math.sin(2 * Math.PI * 24 * t);
            double engine = Math.tanh(1.4 * wave * pulse) + 0.35 * air;
            buf[i] = 0.24 * engine;
        }
        return toPcm16(buf);
    }

    private byte[] createBikeEngine() {
        int samples = (int) SAMPLE_RATE * 2; // 2.0s seamless loop
        double[] buf = new double[samples];
        Random rng = new Random(202);
        double air = 0;
        for (int i = 0; i < samples; i++) {
            double t = i / SAMPLE_RATE;
            double raw = rng.nextDouble() * 2 - 1;
            air = 0.88 * air + 0.12 * raw;
            double wave = 0.55 * Math.sin(2 * Math.PI * 128 * t)
                    + 0.32 * Math.sin(2 * Math.PI * 256 * t)
                    + 0.14 * Math.sin(2 * Math.PI * 384 * t);
            double pulse = 0.84 + 0.16 * Math.sin(2 * Math.PI * 32 * t);
            double engine = Math.tanh(1.3 * wave * pulse) + 0.28 * air;
            buf[i] = 0.20 * engine;
        }
        return toPcm16(buf);
    }

    private byte[] createTruckEngine() {
        int samples = (int) SAMPLE_RATE * 2; // 2.0s seamless loop (fallback if WAV missing)
        double[] buf = new double[samples];
        Random rng = new Random(303);
        double rumbleAir = 0;
        for (int i = 0; i < samples; i++) {
            double t = i / SAMPLE_RATE;
            double raw = rng.nextDouble() * 2 - 1;
            rumbleAir = 0.95 * rumbleAir + 0.05 * raw;
            double wave = 0.65 * Math.sin(2 * Math.PI * 48 * t)
                    + 0.35 * Math.sin(2 * Math.PI * 96 * t)
                    + 0.16 * Math.sin(2 * Math.PI * 144 * t);
            double chug = 0.78 + 0.22 * Math.sin(2 * Math.PI * 12 * t);
            buf[i] = 0.28 * (Math.tanh(1.5 * wave * chug) + 0.40 * rumbleAir);
        }
        return toPcm16(buf);
    }

    private byte[] createReverseBeep() {
        int samples = (int) (SAMPLE_RATE * 0.85); // 0.30s soft chime + 0.55s silence
        int beepEnd = (int) (SAMPLE_RATE * 0.30);
        int fade = (int) (SAMPLE_RATE * 0.02);
        double[] buf = new double[samples];
        for (int i = 0; i < beepEnd; i++) {
            double t = i / SAMPLE_RATE;
            double env = 1.0;
            if (i < fade) {
                env = 0.5 - 0.5 * Math.cos(Math.PI * i / fade);
            } else if (i > beepEnd - fade) {
                env = 0.5 - 0.5 * Math.cos(Math.PI * (beepEnd - i) / fade);
            }
            double tone = 0.85 * Math.sin(2 * Math.PI * 880 * t)
                    + 0.15 * Math.sin(2 * Math.PI * 1760 * t);
            buf[i] = 0.18 * env * tone;
        }
        return toPcm16(buf);
    }

    /**
     * Synthesizes a realistic asphalt tire-drift skid sound using dual resonant bandpass filters.
     */
    private byte[] createDriftSkid(double durationSec, double freq1, double freq2, boolean wetOil) {
        int samples = (int) (SAMPLE_RATE * durationSec);
        double[] buf = new double[samples];
        Random rng = new Random(wetOil ? 505 : 404);

        double lpNoise = 0;
        double bp1y1 = 0, bp1y2 = 0, bp1x1 = 0, bp1x2 = 0;
        double bp2y1 = 0, bp2y2 = 0, bp2x1 = 0, bp2x2 = 0;

        for (int i = 0; i < samples; i++) {
            double t = i / SAMPLE_RATE;
            double p = i / (double) samples;

            // Smooth attack and natural tire-release decay
            double attack = Math.min(1.0, p / 0.08);
            double release = Math.pow(1.0 - p, 0.75);
            double env = attack * release;

            double white = rng.nextDouble() * 2 - 1;
            lpNoise = 0.75 * lpNoise + 0.25 * white;

            // Slight pitch shift during drift
            double f1 = freq1 * (wetOil ? (1.0 - 0.16 * p + 0.04 * Math.sin(2 * Math.PI * 9 * t)) : (1.0 - 0.08 * p));
            double f2 = freq2 * (wetOil ? (1.0 - 0.18 * p) : (1.0 - 0.06 * p));

            double s1 = stepBandpass(white, f1, 9.0, bp1x1, bp1x2, bp1y1, bp1y2);
            bp1x2 = bp1x1; bp1x1 = white; bp1y2 = bp1y1; bp1y1 = s1;

            double s2 = stepBandpass(white, f2, 11.0, bp2x1, bp2x2, bp2y1, bp2y2);
            bp2x2 = bp2x1; bp2x1 = white; bp2y2 = bp2y1; bp2y1 = s2;

            // Subtle asphalt scrub texture + rubber squeal
            double scrub = 0.30 * lpNoise * (0.7 + 0.3 * Math.sin(2 * Math.PI * 28 * t));
            double splash = wetOil && p < 0.12 ? 0.40 * white * (1.0 - p / 0.12) : 0.0;

            buf[i] = 0.30 * env * Math.tanh(1.6 * (s1 + 0.7 * s2) + scrub) + 0.15 * splash;
        }
        return toPcm16(buf);
    }

    private double stepBandpass(double x, double freq, double q,
                                double x1, double x2, double y1, double y2) {
        double w0 = 2.0 * Math.PI * freq / SAMPLE_RATE;
        double alpha = Math.sin(w0) / (2.0 * q);
        double b0 = alpha;
        double b2 = -alpha;
        double a0 = 1.0 + alpha;
        double a1 = -2.0 * Math.cos(w0);
        double a2 = 1.0 - alpha;
        return (b0 * x + b2 * x2 - a1 * y1 - a2 * y2) / a0;
    }

    /**
     * Forza Horizon-style smooth turbo whoosh + warm futuristic nitro shimmer.
     */
    private byte[] createForzaBoost() {
        int samples = (int) (SAMPLE_RATE * 0.75);
        double[] buf = new double[samples];
        Random rng = new Random(606);
        double bpY1 = 0, bpY2 = 0, bpX1 = 0, bpX2 = 0;
        double phase = 0;

        for (int i = 0; i < samples; i++) {
            double t = i / SAMPLE_RATE;
            double p = i / (double) samples;
            double env = Math.min(1.0, p / 0.06) * Math.pow(1.0 - p, 1.3);

            // Air turbo intake sweep (350 Hz -> 2000 Hz)
            double white = rng.nextDouble() * 2 - 1;
            double airFreq = 350 + 1650 * Math.pow(p, 0.7);
            double whoosh = stepBandpass(white, airFreq, 2.5, bpX1, bpX2, bpY1, bpY2);
            bpX2 = bpX1; bpX1 = white; bpY2 = bpY1; bpY1 = whoosh;

            // Silky warm power chord shimmer (A3 + E4 + A4)
            double pitch = 220 + 110 * Math.min(1.0, p * 2.5);
            phase += 2 * Math.PI * pitch / SAMPLE_RATE;
            double pad = 0.55 * Math.sin(phase)
                    + 0.30 * Math.sin(phase * 1.5)
                    + 0.15 * Math.sin(2 * Math.PI * 660 * t);

            buf[i] = 0.28 * env * (0.65 * whoosh + 0.55 * pad);
        }
        return toPcm16(buf);
    }

    /**
     * Soft, punchy Forza-style arcade barrier/cone thud (no harsh metallic crash).
     */
    private byte[] createForzaObstacleHit() {
        int samples = (int) (SAMPLE_RATE * 0.28);
        double[] buf = new double[samples];
        Random rng = new Random(707);
        double lp = 0;
        double phase = 0;

        for (int i = 0; i < samples; i++) {
            double p = i / (double) samples;
            double punchEnv = Math.min(1.0, p / 0.015) * Math.exp(-9.0 * p);
            double thudFreq = 135 - 88 * Math.pow(p, 0.5);
            phase += 2 * Math.PI * thudFreq / SAMPLE_RATE;

            double white = rng.nextDouble() * 2 - 1;
            lp = 0.85 * lp + 0.15 * white;
            double noiseEnv = Math.exp(-16.0 * p);

            buf[i] = 0.34 * (0.80 * punchEnv * Math.sin(phase) + 0.45 * noiseEnv * lp);
        }
        return toPcm16(buf);
    }

    private byte[] createHornSound() {
        int samples = (int) SAMPLE_RATE; // 1.0s seamless dual-tone European car horn
        double[] buf = new double[samples];
        for (int i = 0; i < samples; i++) {
            double t = i / SAMPLE_RATE;
            double tone1 = Math.sin(2 * Math.PI * 392 * t) + 0.30 * Math.sin(2 * Math.PI * 784 * t);
            double tone2 = Math.sin(2 * Math.PI * 494 * t) + 0.30 * Math.sin(2 * Math.PI * 988 * t);
            buf[i] = 0.18 * Math.tanh(0.8 * (tone1 + tone2));
        }
        return toPcm16(buf);
    }

    private byte[] toPcm16(double[] samples) {
        byte[] pcm = new byte[samples.length * 2];
        for (int i = 0; i < samples.length; i++) {
            double clamped = Math.max(-1.0, Math.min(1.0, samples[i]));
            short val = (short) (clamped * 32767);
            pcm[i * 2] = (byte) (val & 0xFF);
            pcm[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
        }
        return pcm;
    }
}
