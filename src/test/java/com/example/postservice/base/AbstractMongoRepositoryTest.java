package com.example.postservice.base;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@DataMongoTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE) // 실제 DB 구성 사용 가능
@TestPropertySource(value = {"classpath:/config/mongodb.properties"}, properties = {"spring.cloud.config.enabled=false",
        "logging.level.com.example.postservice=DEBUG", "de.flapdoodle.mongodb.embedded.version=4.4.0"})
@ActiveProfiles("test")
public abstract class AbstractMongoRepositoryTest {

    @Autowired
    protected MongoTemplate mongoTemplate;

    @MockitoBean
    private KafkaTemplate kafkaTemplate;

    List<String> paths = new ArrayList<>();

    abstract protected void setUp();

    protected void registerCollections(Map<String, Class<?>> collections) {
        collections.forEach((key, value) -> {
            try {
                XmlMapper xmlMapper = this.getXmlMapper();
                File file = new ClassPathResource(key).getFile();
                JsonNode root = xmlMapper.readTree(file);

                List<Object> dataList = new ArrayList<>();
                for (JsonNode node : root.get("record")) {
                    dataList.add(xmlMapper.treeToValue(node, value));
                }

                mongoTemplate.dropCollection(value);
                mongoTemplate.insert(dataList, value);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

//    protected void registerFilePaths(List<String> filePaths) {
//        this.paths = filePaths;
//    }

//    protected void registerCollections(List<String> documnetList) {
//        collections.forEach((key, value) -> {
//            try {
//                XmlMapper xmlMapper = this.getXmlMapper();
//                File file = new ClassPathResource(key).getFile();
//                JsonNode root = xmlMapper.readTree(file);
//
//                List<Object> dataList = new ArrayList<>();
//                for (JsonNode node : root.get("record")) {
//                    dataList.add(xmlMapper.treeToValue(node, value));
//                }
//
//                mongoTemplate.dropCollection(value);
//                mongoTemplate.insert(dataList, value);
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
//        });
//    }

    private XmlMapper getXmlMapper() {
        XmlMapper xmlMapper = new XmlMapper();
        xmlMapper.registerModule(new JavaTimeModule());
        xmlMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        xmlMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        return xmlMapper;
    }
}
