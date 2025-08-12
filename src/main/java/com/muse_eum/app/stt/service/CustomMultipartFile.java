package com.muse_eum.app.stt.service;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import lombok.AllArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

public class CustomMultipartFile implements MultipartFile {

    private final byte[] input;
    private final String fieldName;
    private final String originalFilename; //확장자 포함
    private final String contentType;

    public CustomMultipartFile(byte[] input, String fieldName, String originalFilename, String contentType) {
        this.input = input;
        this.fieldName = fieldName != null ? fieldName : "file";
        this.originalFilename =
                (originalFilename != null && !originalFilename.isBlank()) ? originalFilename : "chunk.bin";
        this.contentType = (contentType != null && !contentType.isBlank()) ? contentType : "application/octet-stream";
    }

    /**
     * 받은 바이트를 스니핑해서 확장자/콘텐츠타입을 자동으로 맞춰주는 팩토리. filenameHint에는 "chunk" 같은 기본 파일명(확장자 없이)을 주면 됩니다.
     */
    public static CustomMultipartFile ofBytes(byte[] input, String filenameHint) {
        AudioFmt fmt = AudioFmt.guess(input);

        String base = (filenameHint != null && !filenameHint.isBlank()) ? filenameHint : "chunk";
        String filename = base + (fmt != null ? fmt.ext : ".bin");
        String ct = fmt != null ? fmt.ct : "application/octet-stream";

        return new CustomMultipartFile(input, "file", filename, ct);
    }

    @Override
    public String getName() {
        return fieldName;
    }

    @Override
    public String getOriginalFilename() {
        return originalFilename;
    }

    @Override
    public String getContentType() {
        return contentType;
    }

    @Override
    public boolean isEmpty() {
        return input == null || input.length == 0;
    }

    @Override
    public long getSize() {
        return input.length;
    }

    @Override
    public byte[] getBytes() throws IOException {
        return input;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return new ByteArrayInputStream(input);
    }

    @Override //byte 배열인 input을 dest 파일에 쓰는 작업
    public void transferTo(File dest) throws IOException, IllegalStateException {
        try (FileOutputStream fos = new FileOutputStream(dest)) {
            fos.write(input);
        }
    }

    // ── 간단 포맷 감지기 ─────────────────────────────────────────────
    static final class AudioFmt {
        final String ext;  // ".webm", ".ogg", ".mp3", ".wav", ".mp4"
        final String ct;   // "audio/webm", "audio/ogg", "audio/mpeg", "audio/wav", "audio/mp4"

        AudioFmt(String ext, String ct) {
            this.ext = ext;
            this.ct = ct;
        }

        static AudioFmt guess(byte[] b) {
            if (b == null || b.length < 12) {
                return null;
            }

            // WebM/Matroska (EBML header)
            if (startsWith(b, new byte[]{0x1A, 0x45, (byte) 0xDF, (byte) 0xA3})) {
                return new AudioFmt(".webm", "audio/webm");
            }

            // OGG (OggS)
            if (startsWith(b, ascii("OggS"))) {
                return new AudioFmt(".ogg", "audio/ogg");
            }

            // WAV (RIFF....WAVE)
            if (startsWith(b, ascii("RIFF")) && indexOf(b, ascii("WAVE"), 8, 16) >= 0) {
                return new AudioFmt(".wav", "audio/wav");
            }

            // MP3 (ID3...) or MPEG frame sync 0xFFEx
            if (startsWith(b, ascii("ID3")) || ((b[0] & 0xFF) == 0xFF && (b[1] & 0xE0) == 0xE0)) {
                return new AudioFmt(".mp3", "audio/mpeg");
            }

            // MP4 (ftyp within first 32 bytes)
            if (indexOf(b, ascii("ftyp"), 4, 28) >= 0) {
                return new AudioFmt(".mp4", "audio/mp4");
            }

            return null;
        }

        private static boolean startsWith(byte[] b, byte[] p) {
            if (b.length < p.length) {
                return false;
            }
            for (int i = 0; i < p.length; i++) {
                if (b[i] != p[i]) {
                    return false;
                }
            }
            return true;
        }

        private static int indexOf(byte[] b, byte[] pat, int from, int maxSpan) {
            int start = Math.max(0, from);
            int end = Math.min(b.length - pat.length, start + Math.max(0, maxSpan));
            for (int i = start; i <= end; i++) {
                int j = 0;
                for (; j < pat.length; j++) {
                    if (b[i + j] != pat[j]) {
                        break;
                    }
                }
                if (j == pat.length) {
                    return i;
                }
            }
            return -1;
        }

        private static byte[] ascii(String s) {
            return s.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        }
    }
}
