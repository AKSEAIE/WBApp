package com.example.tbd.services;

import java.awt.Dimension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import net.coobird.thumbnailator.Thumbnails;

/**
 * Strips metadata off an upload before it reaches the CDN.
 *
 * A phone photo of a sofa in someone's living room carries the GPS coordinates of that living
 * room, and the image on a public CDN is readable by anyone with the URL. Re-encoding drops every
 * EXIF, IPTC and XMP block, because the output is built from pixels rather than copied bytes.
 *
 * The orientation tag has to be honoured before it is discarded, or portrait photos come out
 * rotated: the pixels were never upright, the tag was doing the work.
 *
 * Capping the long edge is a side benefit that pays for the re-encode - a 12MP phone photo is far
 * more than a listing thumbnail needs, and it is bandwidth every viewer pays for.
 */
@Component
public class ImageSanitizer {

    private static final int MAX_EDGE_PIXELS = 2000;
    private static final double JPEG_QUALITY = 0.85;

    public static final String OUTPUT_CONTENT_TYPE = "image/jpeg";
    public static final String OUTPUT_EXTENSION = ".jpg";

    /**
     * Everything becomes a JPEG. Transparency is irrelevant for listing photos, and one output
     * format means one code path rather than a per-format matrix of what does and does not carry
     * metadata.
     */
    public byte[] sanitize(MultipartFile file){
        try {
            // Thumbnailator's size() fits to the box in both directions, so a small photo would be
            // scaled UP to the cap. Bounding the target by the source keeps this a ceiling:
            // anything already smaller is re-encoded at its own size.
            Dimension source = readDimensions(file);
            int targetWidth = Math.min(source.width, MAX_EDGE_PIXELS);
            int targetHeight = Math.min(source.height, MAX_EDGE_PIXELS);

            ByteArrayOutputStream out = new ByteArrayOutputStream();

            try(InputStream in = file.getInputStream()){
                Thumbnails.of(in)
                        .size(targetWidth, targetHeight)
                        .keepAspectRatio(true)
                        .outputQuality(JPEG_QUALITY)
                        .outputFormat("jpg")
                        .toOutputStream(out);
            }

            byte[] cleaned = out.toByteArray();
            if(cleaned.length == 0){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Could not read that image: " + file.getOriginalFilename());
            }
            return cleaned;
        }
        catch(IOException | IllegalArgumentException e){
            // A file that claims to be an image but will not decode lands here, which is also the
            // cheapest content-type check there is: the bytes either render or they do not.
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Could not read that image: " + file.getOriginalFilename());
        }
    }

    /** Header-only read, so a large upload is not decoded twice just to learn its size. */
    private Dimension readDimensions(MultipartFile file) throws IOException {
        try(ImageInputStream in = ImageIO.createImageInputStream(file.getInputStream())){
            Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
            if(!readers.hasNext()){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Could not read that image: " + file.getOriginalFilename());
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(in);
                return new Dimension(reader.getWidth(0), reader.getHeight(0));
            }
            finally {
                reader.dispose();
            }
        }
    }
}
