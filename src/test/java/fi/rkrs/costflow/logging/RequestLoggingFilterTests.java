package fi.rkrs.costflow.logging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.servlet.ServletException;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RequestLoggingFilterTests {

    private final RequestLoggingFilter filter = new RequestLoggingFilter();

    @Test
    void invokesFilterChainForApiRequests() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/expenses");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<Boolean> chainInvoked = new AtomicReference<>(false);

        filter.doFilter(request, response, (servletRequest, servletResponse) ->
                chainInvoked.set(true));

        assertThat(chainInvoked.get()).isTrue();
    }

    @Test
    void skipsExcludedPaths() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/actuator/health");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<Boolean> chainInvoked = new AtomicReference<>(false);

        filter.doFilter(request, response, (servletRequest, servletResponse) ->
                chainInvoked.set(true));

        assertThat(chainInvoked.get()).isTrue();
    }

    @Test
    void rethrowsWhenRequestFails() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/expenses");
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThatThrownBy(() -> filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            throw new ServletException("boom");
        })).isInstanceOf(ServletException.class);
    }
}
