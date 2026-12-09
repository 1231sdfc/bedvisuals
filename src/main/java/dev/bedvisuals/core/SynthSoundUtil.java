package dev.bedvisuals.core;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Pure-Java zero-asset crisp PCM synthesizer for Hit / Kill / Bed Break sounds.
 */
public final class SynthSoundUtil {
    private static final float SAMPLE_RATE = 44100.0F;
    private static final ExecutorService AUDIO_POOL = Executors.newCachedThreadPool(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "BedVisuals-Audio");
            t.setDaemon(true);
            return t;
        }
    });

    private SynthSoundUtil() {
    }

    public static void playPreset(final String preset, final float volume, final float pitchMult) {
        if (volume <= 0.01F) {
            return;
        }
        AUDIO_POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    byte[] pcm = synthesize(preset, Math.max(0.0F, Math.min(1.0F, volume)), Math.max(0.4F, Math.min(2.2F, pitchMult)));
                    AudioFormat fmt = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
                    SourceDataLine line = AudioSystem.getSourceDataLine(fmt);
                    line.open(fmt, pcm.length);
                    line.start();
                    line.write(pcm, 0, pcm.length);
                    line.drain();
                    line.close();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static byte[] synthesize(String preset, float vol, float pitch) {
        String p = preset == null ? "Pop" : preset;
        int durationMs = "BedBreak".equalsIgnoreCase(p) ? 260 : ("Bell".equalsIgnoreCase(p) || "Crystal".equalsIgnoreCase(p) ? 180 : 95);
        int samples = (int) (SAMPLE_RATE * durationMs / 1000.0F);
        byte[] out = new byte[samples * 2];

        for (int i = 0; i < samples; i++) {
            double t = i / (double) SAMPLE_RATE;
            double progress = i / (double) samples;
            double env = Math.exp(-progress * ("Bell".equalsIgnoreCase(p) ? 4.5 : 8.5));
            if (i < 60) {
                env *= (i / 60.0);
            }
            double val;
            if ("Click".equalsIgnoreCase(p)) {
                double f = (1650.0 - 900.0 * progress) * pitch;
                val = Math.sin(2.0 * Math.PI * f * t) * 0.7 + Math.sin(2.0 * Math.PI * f * 2.1 * t) * 0.3;
            } else if ("Bell".equalsIgnoreCase(p)) {
                double f = 1046.5 * pitch;
                val = Math.sin(2.0 * Math.PI * f * t) * 0.65
                    + Math.sin(2.0 * Math.PI * f * 2.0 * t) * 0.25
                    + Math.sin(2.0 * Math.PI * f * 3.01 * t) * 0.1;
            } else if ("Crystal".equalsIgnoreCase(p)) {
                double f = 1318.5 * pitch;
                val = Math.sin(2.0 * Math.PI * f * t) * 0.55
                    + Math.sin(2.0 * Math.PI * (f * 1.5) * t) * 0.35
                    + Math.sin(2.0 * Math.PI * (f * 2.0) * t) * 0.1;
            } else if ("Orb".equalsIgnoreCase(p)) {
                double f = (680.0 + 380.0 * progress) * pitch;
                val = Math.sin(2.0 * Math.PI * f * t);
            } else if ("BedBreak".equalsIgnoreCase(p)) {
                double f1 = (t < 0.12 ? 523.25 : 783.99) * pitch;
                double f2 = (t < 0.12 ? 659.25 : 1046.5) * pitch;
                val = Math.sin(2.0 * Math.PI * f1 * t) * 0.55 + Math.sin(2.0 * Math.PI * f2 * t) * 0.45;
                env = Math.exp(-progress * 3.8);
            } else { // Pop
                double f = (540.0 + 620.0 * Math.exp(-progress * 12.0)) * pitch;
                val = Math.sin(2.0 * Math.PI * f * t);
            }

            short s = (short) Math.max(-32767, Math.min(32767, (int) (val * env * vol * 26000.0)));
            out[i * 2] = (byte) (s & 0xFF);
            out[i * 2 + 1] = (byte) ((s >>> 8) & 0xFF);
        }
        return out;
    }
}
