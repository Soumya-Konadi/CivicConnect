package com.civicconnect.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class ImageStorageServiceTest {
    @TempDir Path tempDir;

    @Test
    void localProviderStoresImageAndReturnsExistingUrlShape() throws Exception {
        ImageStorageService storage=new ImageStorageService("local",tempDir.toString(),"","auto","","","",900);
        MockMultipartFile file=new MockMultipartFile("image","test.png","image/png",new byte[]{1,2,3});

        String path=storage.store(file,"complaint-test.png");

        assertEquals("/uploads/complaint-test.png",path);
        assertArrayEquals(new byte[]{1,2,3},Files.readAllBytes(tempDir.resolve("complaint-test.png")));
        assertEquals(path,storage.deliveryUrl(path));
    }

    @Test
    void r2ProviderRequiresCredentialsAndBucketConfiguration() {
        assertThrows(IllegalStateException.class,()->new ImageStorageService(
            "r2","", "https://account.r2.cloudflarestorage.com","auto","bucket","","",900
        ));
    }
}
