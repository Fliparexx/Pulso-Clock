package com.pulso.despertador;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

final class VoiceCapture {
    private static final int RATE = 16_000;
    private static final int LIMIT = 15 * RATE;
    private volatile boolean recording = true;
    private volatile boolean discarded;

    void start(Consumer<byte[]> done) {
        int minimum = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT);
        if (minimum <= 0) throw new IllegalStateException("Micrófono no disponible.");
        AudioRecord input = new AudioRecord(MediaRecorder.AudioSource.MIC, RATE,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(8192, minimum * 2));
        try {
            if (input.getState() != AudioRecord.STATE_INITIALIZED) {
                throw new IllegalStateException("Micrófono no disponible.");
            }
            input.startRecording();
            if (input.getRecordingState() != AudioRecord.RECORDSTATE_RECORDING) {
                throw new IllegalStateException("No se inició la grabación.");
            }
        } catch (RuntimeException failed) {
            input.release();
            throw failed;
        }
        new Thread(() -> record(input, done), "pulso-microphone").start();
    }

    void stop(boolean discard) {
        discarded = discard;
        recording = false;
    }

    private void record(AudioRecord input, Consumer<byte[]> done) {
        var bytes = new ByteArrayOutputStream();
        ByteBuffer chunk = ByteBuffer.allocateDirect(3200);
        byte[] copy = new byte[chunk.capacity()];
        try {
            while (recording && bytes.size() < LIMIT * 2) {
                chunk.clear();
                int length = input.read(chunk, Math.min(copy.length, LIMIT * 2 - bytes.size()),
                    AudioRecord.READ_BLOCKING);
                if (length <= 0) break;
                chunk.position(0);
                chunk.get(copy, 0, length);
                bytes.write(copy, 0, length);
            }
        } finally {
            try { input.stop(); } catch (IllegalStateException ignored) {}
            input.release();
        }
        if (!discarded) done.accept(bytes.size() >= RATE ? wave(bytes.toByteArray()) : null);
    }

    static byte[] wave(byte[] pcm) {
        ByteBuffer output = ByteBuffer.allocate(44 + pcm.length).order(ByteOrder.LITTLE_ENDIAN);
        output.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36 + pcm.length);
        output.put("WAVEfmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16);
        output.putShort((short) 1).putShort((short) 1).putInt(RATE).putInt(RATE * 2);
        output.putShort((short) 2).putShort((short) 16);
        output.put("data".getBytes(StandardCharsets.US_ASCII)).putInt(pcm.length);
        return output.put(pcm).array();
    }
}
