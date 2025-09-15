package com.nuclei.bff.util;

import com.nuclei.bff.mappers.GrpcErrorMapper;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GrpcErrorMapperTest {

    @Test
    void testToHttp_WithInvalidArgument_ShouldReturnBadRequest() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.INVALID_ARGUMENT, "Invalid input");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatus());
        assertEquals("Invalid input", result.getReason());
    }

    @Test
    void testToHttp_WithNotFound_ShouldReturnNotFound() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.NOT_FOUND, "Resource not found");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.NOT_FOUND, result.getStatus());
        assertEquals("Resource not found", result.getReason());
    }

    @Test
    void testToHttp_WithAlreadyExists_ShouldReturnConflict() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.ALREADY_EXISTS, "Resource already exists");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.CONFLICT, result.getStatus());
        assertEquals("Resource already exists", result.getReason());
    }

    @Test
    void testToHttp_WithFailedPrecondition_ShouldReturnPreconditionFailed() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.FAILED_PRECONDITION, "Precondition failed");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.PRECONDITION_FAILED, result.getStatus());
        assertEquals("Precondition failed", result.getReason());
    }

    @Test
    void testToHttp_WithAborted_ShouldReturnConflictWithVersionMismatch() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.ABORTED, "Version mismatch");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.CONFLICT, result.getStatus());
        assertTrue(result.getReason().contains("Version mismatch / aborted"));
    }

    @Test
    void testToHttp_WithPermissionDenied_ShouldReturnForbidden() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.PERMISSION_DENIED, "Access denied");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.FORBIDDEN, result.getStatus());
        assertEquals("Access denied", result.getReason());
    }

    @Test
    void testToHttp_WithUnauthenticated_ShouldReturnUnauthorized() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.UNAUTHENTICATED, "Authentication required");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatus());
        assertEquals("Authentication required", result.getReason());
    }

    @Test
    void testToHttp_WithUnavailable_ShouldReturnServiceUnavailable() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.UNAVAILABLE, "Service unavailable");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, result.getStatus());
        assertEquals("Service unavailable", result.getReason());
    }

    @Test
    void testToHttp_WithDeadlineExceeded_ShouldReturnGatewayTimeout() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.DEADLINE_EXCEEDED, "Request timeout");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.GATEWAY_TIMEOUT, result.getStatus());
        assertEquals("Request timeout", result.getReason());
    }

    @Test
    void testToHttp_WithUnknownCode_ShouldReturnInternalServerError() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.UNKNOWN, "Unknown error");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatus());
        assertEquals("Unknown error", result.getReason());
    }

    @Test
    void testToHttp_WithNullDescription_ShouldUseMessage() {
        // Given
        final Status status = Status.fromCode(Status.Code.INVALID_ARGUMENT);
        final StatusRuntimeException exception = new StatusRuntimeException(status) {
            @Override
            public String getMessage() {
                return "Fallback message";
            }
        };

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatus());
        assertEquals("Fallback message", result.getReason());
    }

    @Test
    void testToHttp_WithNullDescriptionAndMessage_ShouldUseDefault() {
        // Given
        final Status status = Status.fromCode(Status.Code.INVALID_ARGUMENT);
        final StatusRuntimeException exception = new StatusRuntimeException(status) {
            @Override
            public String getMessage() {
                return null;
            }
        };

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatus());
        assertNull(result.getReason());
    }

    @Test
    void testToHttp_WithDataLoss_ShouldReturnInternalServerError() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.DATA_LOSS, "Data loss occurred");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatus());
        assertEquals("Data loss occurred", result.getReason());
    }

    @Test
    void testToHttp_WithResourceExhausted_ShouldReturnInternalServerError() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.RESOURCE_EXHAUSTED, "Resource exhausted");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatus());
        assertEquals("Resource exhausted", result.getReason());
    }

    @Test
    void testToHttp_WithCancelled_ShouldReturnInternalServerError() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.CANCELLED, "Request cancelled");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatus());
        assertEquals("Request cancelled", result.getReason());
    }

    @Test
    void testToHttp_WithUnimplemented_ShouldReturnInternalServerError() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.UNIMPLEMENTED, "Not implemented");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatus());
        assertEquals("Not implemented", result.getReason());
    }

    @Test
    void testToHttp_WithInternal_ShouldReturnInternalServerError() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.INTERNAL, "Internal error");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatus());
        assertEquals("Internal error", result.getReason());
    }

    @Test
    void testToHttp_WithOutOfRange_ShouldReturnInternalServerError() {
        // Given
        final StatusRuntimeException exception = createStatusRuntimeException(Status.Code.OUT_OF_RANGE, "Out of range");

        // When
        final ResponseStatusException result = GrpcErrorMapper.toHttp(exception);

        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatus());
        assertEquals("Out of range", result.getReason());
    }

    // Helper method to create StatusRuntimeException
    private StatusRuntimeException createStatusRuntimeException(final Status.Code code, final String description) {
        final Status status = Status.fromCode(code).withDescription(description);
        return new StatusRuntimeException(status);
    }
}
