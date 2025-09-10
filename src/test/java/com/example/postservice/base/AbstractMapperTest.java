package com.example.postservice.base;

import com.example.postservice.config.JasyptConfig;
import com.example.postservice.config.TransactionConfig;
import org.junit.jupiter.api.BeforeEach;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@MybatisTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE) // 실제 DB 구성 사용 가능
@TestPropertySource(value = {"classpath:/config/jdbc.properties"}, properties = {"spring.cloud.config.enabled=false",
        "logging.level.com.example.postservice=DEBUG", "de.flapdoodle.mongodb.embedded.version=4.4.0"})
@Import({JasyptConfig.class, TransactionConfig.class})
@ActiveProfiles("test")
public abstract class AbstractMapperTest extends AbstractDbUnitSupport {

    @MockitoBean
    private MongoTemplate mongoTemplate;  // 이 테스트 클래스에만 적용됨

    @MockitoBean
    private KafkaTemplate kafkaTemplate;

    @BeforeEach
    public void setUp() {
        System.setProperty("junit.test", "true"); // Junit UserDetail 정보를 가져오기 위한 설정
    }
}