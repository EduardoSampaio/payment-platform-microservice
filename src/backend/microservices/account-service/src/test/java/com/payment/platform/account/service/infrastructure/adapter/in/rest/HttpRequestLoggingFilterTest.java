package com.payment.platform.account.service.infrastructure.adapter.in.rest;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HttpRequestLoggingFilterTest {

    private final HttpRequestLoggingFilter filter = new HttpRequestLoggingFilter();

    @Test
    void logsRequestAndPreservesResponseStatus() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET",
                "/api/v1/accounts/" + UUID.randomUUID());
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) ->
                ((MockHttpServletResponse) servletResponse).setStatus(404));

        assertEquals(404, response.getStatus());
    }

    @Test
    void setsServerErrorAndRethrowsWhenRequestProcessingFails() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/accounts");
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThrows(ServletException.class, () -> filter.doFilter(request, response,
                (servletRequest, servletResponse) -> {
                    throw new ServletException("test failure");
                }));

        assertEquals(500, response.getStatus());
    }
}
