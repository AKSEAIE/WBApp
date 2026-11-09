package com.example.tbd.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

class ImageSanitizerTest {

    private final ImageSanitizer sanitizer = new ImageSanitizer();

    /**
     * Builds a real JPEG and splices an EXIF APP1 segment in straight after the SOI marker, which
     * is exactly where a camera puts it. Using a genuine marker rather than a stub matters: the
     * test is only worth anything if what it strips is what a phone would actually attach.
     */
    private byte[] jpegWithExif(int width, int height) throws Exception {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.RED);
        g.fillRect(0, 0, width, height);
        g.dispose();

        ByteArrayOutputStream plain = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", plain);
        byte[] bytes = plain.toByteArray();

        byte[] payload = "Exif\u0000\u0000GPSLatitude=25.2048;GPSLongitude=55.2708".getBytes(StandardCharsets.US_ASCII);
        int segmentLength = payload.length + 2;

        ByteArrayOutputStream withExif = new ByteArrayOutputStream();
        withExif.write(bytes, 0, 2);                       // SOI
        withExif.write(0xFF);
        withExif.write(0xE1);                              // APP1
        withExif.write((segmentLength >> 8) & 0xFF);
        withExif.write(segmentLength & 0xFF);
        withExif.write(payload);
        withExif.write(bytes, 2, bytes.length - 2);        // the rest of the image

        return withExif.toByteArray();
    }

    private static boolean containsAscii(byte[] haystack, String needle){
        byte[] n = needle.getBytes(StandardCharsets.US_ASCII);
        outer:
        for(int i = 0; i <= haystack.length - n.length; i++){
            for(int j = 0; j < n.length; j++){
                if(haystack[i + j] != n[j]){ continue outer; }
            }
            return true;
        }
        return false;
    }

    @Test
    void stripsExifFromAnUploadedPhoto() throws Exception {
        byte[] original = jpegWithExif(800, 600);
        assertThat(containsAscii(original, "GPSLatitude")).isTrue();   // the test is testing something

        byte[] cleaned = this.sanitizer.sanitize(
                new MockMultipartFile("files", "sofa.jpg", "image/jpeg", original));

        assertThat(containsAscii(cleaned, "GPSLatitude")).isFalse();
        assertThat(containsAscii(cleaned, "GPSLongitude")).isFalse();
        assertThat(containsAscii(cleaned, "Exif")).isFalse();
    }

    @Test
    void stillProducesAReadableImage() throws Exception {
        byte[] cleaned = this.sanitizer.sanitize(
                new MockMultipartFile("files", "sofa.jpg", "image/jpeg", jpegWithExif(800, 600)));

        BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(cleaned));
        assertThat(decoded).isNotNull();
        assertThat(decoded.getWidth()).isEqualTo(800);
        assertThat(decoded.getHeight()).isEqualTo(600);
    }

    @Test
    void capsTheLongEdgeSoAPhonePhotoIsNotServedAtFullSize() throws Exception {
        byte[] cleaned = this.sanitizer.sanitize(
                new MockMultipartFile("files", "huge.jpg", "image/jpeg", jpegWithExif(4000, 3000)));

        BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(cleaned));
        assertThat(decoded.getWidth()).isEqualTo(2000);
        assertThat(decoded.getHeight()).isEqualTo(1500);   // aspect ratio kept
    }

    @Test
    void rejectsSomethingThatIsNotAnImageAtAll() {
        assertThatThrownBy(() -> this.sanitizer.sanitize(
                new MockMultipartFile("files", "payload.jpg", "image/jpeg", "MZ not a picture".getBytes())))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Could not read that image");
    }
}
