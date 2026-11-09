package com.example.tbd.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import com.example.tbd.models.ObjectImage;
import com.example.tbd.models.PostObject;
import com.example.tbd.models.User;
import com.example.tbd.repositories.ObjectImageDAO;

@ExtendWith(MockitoExtension.class)
class ObjectImageServiceTest {

    @Mock
    private ObjectImageDAO oImageDAO;
    @Mock
    private ObjectService objectService;
    @Mock
    private S3Service s3Service;
    @Mock
    private ImageSanitizer imageSanitizer;

    private ObjectImageService objectImageService;

    private User owner;
    private PostObject postObject;

    @BeforeEach
    void setUp() {
        objectImageService = new ObjectImageService(oImageDAO, objectService, s3Service, imageSanitizer);
        lenient().when(imageSanitizer.sanitize(any())).thenReturn(new byte[]{1, 2, 3});

        owner = new User();
        ReflectionTestUtils.setField(owner, "userId", 1L);

        postObject = new PostObject();
        postObject.setUser(owner);

        lenient().when(s3Service.getExtension(anyString())).thenAnswer(invocation -> {
            String filename = invocation.getArgument(0);
            int index = filename.lastIndexOf(".");
            return index == -1 ? "" : filename.substring(index);
        });
    }

    private MultipartFile validImage(String filename) {
        return new MockMultipartFile("files", filename, "image/png", new byte[]{1, 2, 3});
    }

    @Test
    void addObject_rejectsEmptyFileList() {
        assertThatThrownBy(() -> objectImageService.addObject(1L, Collections.emptyList(), 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("No images");
    }

    @Test
    void addObject_rejectsMoreThanTenFiles() {
        List<MultipartFile> files = Collections.nCopies(11, validImage("photo.png"));

        assertThatThrownBy(() -> objectImageService.addObject(1L, files, 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Cannot upload more than");
    }

    @Test
    void addObject_rejectsOversizedFile() {
        byte[] tooBig = new byte[6 * 1024 * 1024];
        MultipartFile bigFile = new MockMultipartFile("files", "big.png", "image/png", tooBig);

        assertThatThrownBy(() -> objectImageService.addObject(1L, List.of(bigFile), 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("maximum allowed size");
    }

    @Test
    void addObject_rejectsDisallowedContentType() {
        MultipartFile exe = new MockMultipartFile("files", "malware.exe", "application/octet-stream", new byte[]{1});

        assertThatThrownBy(() -> objectImageService.addObject(1L, List.of(exe), 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Unsupported image type");
    }

    @Test
    void addObject_rejectsMismatchedExtension() {
        MultipartFile spoofed = new MockMultipartFile("files", "malware.exe", "image/png", new byte[]{1});

        assertThatThrownBy(() -> objectImageService.addObject(1L, List.of(spoofed), 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Unsupported image file extension");
    }

    @Test
    void addObject_rejectsNonOwner() {
        when(objectService.findById(1L)).thenReturn(postObject);

        assertThatThrownBy(() -> objectImageService.addObject(1L, List.of(validImage("photo.png")), 999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Not authorized");
    }

    @Test
    void addObject_savesImagesForOwnerAndContinuesDisplayOrder() throws Exception {
        when(objectService.findById(1L)).thenReturn(postObject);
        when(oImageDAO.findImageByObjectId(1L)).thenReturn(List.of(new ObjectImage(), new ObjectImage()));
        when(s3Service.addObject(anyLong(), any())).thenReturn("listing/1/key.png");

        String result = objectImageService.addObject(1L, List.of(validImage("photo.png")), 1L);

        assertThat(result).contains("successfully");
        verify(oImageDAO).saveAll(argThatSavedDisplayOrderIs(3));
    }

    private List<ObjectImage> argThatSavedDisplayOrderIs(int expectedDisplayOrder) {
        return org.mockito.ArgumentMatchers.argThat(images ->
                images.size() == 1 && images.get(0).getDisplayOrder() == expectedDisplayOrder);
    }
}
