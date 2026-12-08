package org.bsl.meetingroom.exception;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.bsl.meetingroom.dto.Dtos.ApiError;
import static org.junit.jupiter.api.Assertions.*;
class GlobalExceptionHandlerLanguageTest {
    @Test void responseKeepsBothLanguagesAndStatus() {
        var handler = new GlobalExceptionHandler();
        var request = new MockHttpServletRequest();
        request.addHeader("Accept-Language", "vi-VN");
        var response = handler.handleApp(AppException.badRequest("INVALID_TIME", "Start time must be before end time."), request);
        ApiError body = response.getBody();
        assertNotNull(body);
        assertEquals(400, response.getStatusCode().value());
        assertEquals("INVALID_TIME", body.code());
        assertEquals("Start time must be before end time.", body.messageEn());
        assertNotEquals(body.messageEn(), body.messageVi());
        assertEquals(body.messageVi(), body.message());
        var english = new MockHttpServletRequest();
        english.addHeader("Accept-Language", "en");
        var en = handler.handleApp(AppException.badRequest("INVALID_TIME", body.messageEn()), english).getBody();
        assertNotNull(en);
        assertEquals(body.messageEn(), en.message());
        assertEquals(body.messageVi(), en.messageVi());
    }
}
