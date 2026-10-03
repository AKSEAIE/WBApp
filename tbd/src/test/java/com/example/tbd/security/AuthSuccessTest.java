package com.example.tbd.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import com.example.tbd.services.AuthenticationService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthSuccessTest {

    private static final String CONFIGURED = "http://localhost:5173,http://localhost:5174";

    @Mock
    private AuthenticationService authenticationService;
    @Mock
    private Authentication authentication;
    @Mock
    private OidcUser oidcUser;

    private AuthSuccess authSuccess;

    @BeforeEach
    void setUp(){
        when(this.authentication.getPrincipal()).thenReturn(this.oidcUser);
        when(this.authenticationService.oAuthUserCreation(this.oidcUser)).thenReturn("a.b.c");
        this.authSuccess = new AuthSuccess(this.authenticationService, new FrontendOrigins(CONFIGURED));
    }

    private String redirectAfterLoginFrom(String storedOrigin) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if(storedOrigin != null){
            request.getSession(true).setAttribute(FrontendOriginFilter.ORIGIN_SESSION_KEY, storedOrigin);
        }
        MockHttpServletResponse response = new MockHttpServletResponse();
        this.authSuccess.onAuthenticationSuccess(request, response, this.authentication);
        return response.getRedirectedUrl();
    }

    @Test
    void sendsTheUserBackToTheInstanceThatStartedTheLogin() throws Exception {
        assertThat(redirectAfterLoginFrom("http://localhost:5174"))
                .isEqualTo("http://localhost:5174/auth/callback?token=a.b.c");
    }

    @Test
    void fallsBackToTheFirstConfiguredOriginWhenTheLoginDidNotSayWhereItCameFrom() throws Exception {
        assertThat(redirectAfterLoginFrom(null))
                .isEqualTo("http://localhost:5173/auth/callback?token=a.b.c");
    }

    @Test
    void refusesToHandTheTokenToAnOriginThatIsNotConfigured() throws Exception {
        // The callback carries a working JWT, so an unvetted origin here is a token handover.
        assertThat(redirectAfterLoginFrom("https://evil.example.com"))
                .isEqualTo("http://localhost:5173/auth/callback?token=a.b.c");
    }

    @Test
    void ignoresATrailingSlashRatherThanTreatingItAsADifferentOrigin() throws Exception {
        assertThat(redirectAfterLoginFrom("http://localhost:5174/"))
                .isEqualTo("http://localhost:5174/auth/callback?token=a.b.c");
    }

    @Test
    void clearsTheStoredOriginSoItCannotLeakIntoALaterLogin() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession(true).setAttribute(FrontendOriginFilter.ORIGIN_SESSION_KEY, "http://localhost:5174");

        this.authSuccess.onAuthenticationSuccess(request, new MockHttpServletResponse(), this.authentication);

        assertThat(request.getSession(false).getAttribute(FrontendOriginFilter.ORIGIN_SESSION_KEY)).isNull();
    }
}
