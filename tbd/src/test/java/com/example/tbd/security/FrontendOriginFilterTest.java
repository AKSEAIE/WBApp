package com.example.tbd.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class FrontendOriginFilterTest {

    private final FrontendOriginFilter filter = new FrontendOriginFilter();

    private MockHttpServletRequest requestFor(String uri, String origin){
        MockHttpServletRequest request = new MockHttpServletRequest("GET", uri);
        request.setRequestURI(uri);
        if(origin != null){
            request.setParameter("origin", origin);
        }
        return request;
    }

    private MockHttpServletRequest runFilter(String uri, String origin) throws Exception {
        MockHttpServletRequest request = requestFor(uri, origin);
        this.filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());
        return request;
    }

    private Object storedOrigin(MockHttpServletRequest request){
        return request.getSession(false) == null
                ? null
                : request.getSession(false).getAttribute(FrontendOriginFilter.ORIGIN_SESSION_KEY);
    }

    @Test
    void remembersTheOriginThatStartedTheLogin() throws Exception {
        MockHttpServletRequest request =
                runFilter("/oauth2/authorization/google", "http://localhost:5174");

        assertThat(storedOrigin(request)).isEqualTo("http://localhost:5174");
    }

    @Test
    void createsNoSessionWhenTheLoginDidNotSayWhereItCameFrom() throws Exception {
        MockHttpServletRequest request = runFilter("/oauth2/authorization/google", null);

        assertThat(request.getSession(false)).isNull();
    }

    @Test
    void ignoresAnOriginParameterOutsideTheAuthorizationFlow() throws Exception {
        // Otherwise any request carrying ?origin= could steer a later login's redirect.
        MockHttpServletRequest request = runFilter("/conversations", "http://localhost:5174");

        assertThat(storedOrigin(request)).isNull();
    }
}
