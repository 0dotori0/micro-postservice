package com.example.postservice.base;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import com.example.microcore.constants.AuthConstants;
import com.example.microcore.constants.BaseConstants;
import com.example.postservice.filter.XSSFilter;
import com.example.postservice.jwt.JwtAuthenticationFilter;
import com.example.postservice.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.filter.CharacterEncodingFilter;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(value = {"classpath:/config/jdbc.properties"}, properties = {"spring.cloud.config.enabled=false",
        "logging.level.com.example.postservice=DEBUG", "de.flapdoodle.mongodb.embedded.version=4.4.0"})
@EmbeddedKafka(partitions = 1, topics = {"message-topic", "log-topic"})
@ActiveProfiles("test")
public abstract class AbstractControllerTest extends AbstractDbUnitSupport {

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserDetailsService userDetailsService;
    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    protected void setup(WebApplicationContext context) {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilter(new CharacterEncodingFilter(StandardCharsets.UTF_8.name(), true))
                .addFilter(new XSSFilter())
                .addFilter(new JwtAuthenticationFilter(jwtUtil, userDetailsService, objectMapper))
                .alwaysDo(print())
                .build();
    }

    protected MockHttpServletRequestBuilder get(String url) {
        return MockMvcRequestBuilders.get(url)
                .header(AuthConstants.HEADER_AUTHORIZATION, this.getAccessToken())
                .header(AuthConstants.HEADER_X_FORWARDED_FOR, this.getRemoteIp())
                .header(AuthConstants.HEADER_USER_AGENT, this.getUserAgent());
    }

    protected MockHttpServletRequestBuilder postWithoutToken(String url) {
        return MockMvcRequestBuilders.post(url)
                .header(AuthConstants.HEADER_X_FORWARDED_FOR, this.getRemoteIp())
                .header(AuthConstants.HEADER_USER_AGENT, this.getUserAgent())
                .accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE);
    }

    protected MockHttpServletRequestBuilder post(String url) {
        return MockMvcRequestBuilders.post(url)
                .header(AuthConstants.HEADER_AUTHORIZATION, getAccessToken())
                .header(AuthConstants.HEADER_X_FORWARDED_FOR, this.getRemoteIp())
                .header(AuthConstants.HEADER_USER_AGENT, this.getUserAgent())
                .accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE);
    }

    protected MockHttpServletRequestBuilder put(String url) {
        return MockMvcRequestBuilders.put(url)
                .header(AuthConstants.HEADER_AUTHORIZATION, getAccessToken())
                .header(AuthConstants.HEADER_X_FORWARDED_FOR, this.getRemoteIp())
                .header(AuthConstants.HEADER_USER_AGENT, this.getUserAgent())
                .accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE);
    }

    private String getAccessToken() {
        try {
            return String.format("%s%s", AuthConstants.BEARER_PREFIX, BaseConstants.TEST_TOKEN);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String getUserAgent() {
        return "Mozilla/5.0 &#40;Macintosh; Intel Mac OS X 10_15_7&#41; AppleWebKit/537.36 &#40;KHTML, like Gecko&#41; Chrome/138.0.0.0 Safari/537.36";
    }

    private String getRemoteIp() {
        return "127.0.0.1";
    }
}
