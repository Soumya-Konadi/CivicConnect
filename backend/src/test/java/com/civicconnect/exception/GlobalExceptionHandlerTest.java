package com.civicconnect.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class GlobalExceptionHandlerTest {
    @Test
    void unsupportedContentTypeReturnsClearClientError() {
        var response=new GlobalExceptionHandler().unsupportedMediaType(mock(HttpMediaTypeNotSupportedException.class));

        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(),response.getStatusCode().value());
        assertEquals("Unsupported content type",Objects.requireNonNull(response.getBody()).get("error"));
    }
}
