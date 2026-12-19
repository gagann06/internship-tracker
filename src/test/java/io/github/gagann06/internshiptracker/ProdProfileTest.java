package io.github.gagann06.internshiptracker;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** The prod profile starts with its required settings supplied, hides the API documentation and insists on https. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "MAIL_HOST=smtp.example.com",
        "MAIL_USERNAME=user",
        "MAIL_PASSWORD=password",
        "MAIL_FROM=reminders@example.com",
        "APP_BASE_URL=https://tracker.example.com"})
@ActiveProfiles("prod")
@AutoConfigureMockMvc
class ProdProfileTest {

    @Autowired
    MockMvcTester mvc;

    @Test
    void apiDocumentationIsSwitchedOff() {
        assertThat(mvc.get().uri("https://localhost/v3/api-docs")).hasStatus(HttpStatus.NOT_FOUND);
        assertThat(mvc.get().uri("https://localhost/swagger-ui/index.html")).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void healthStillWorks() {
        assertThat(mvc.get().uri("https://localhost/actuator/health")).hasStatusOk();
    }

    @Test
    void theApiStillNeedsAToken() {
        assertThat(mvc.get().uri("https://localhost/api/applications")).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void plainHttpIsRedirectedToHttps() {
        assertThat(mvc.get().uri("/"))
                .hasStatus(HttpStatus.FOUND)
                .hasRedirectedUrl("https://localhost/");
    }
}
