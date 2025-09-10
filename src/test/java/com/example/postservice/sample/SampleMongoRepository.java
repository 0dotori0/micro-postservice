package com.example.postservice.sample;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.postservice.base.AbstractMongoRepositoryTest;
import java.util.Map;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;

public class SampleMongoRepository extends AbstractMongoRepositoryTest {

    @BeforeEach
    @Override
    protected void setUp() {
//        Map<String, Class<?>> collections = Map.of("/mongounit/data_log_test.xml", DataLog.class,
//                "/mongounit/user_log_test.xml", UserLog.class);
//        this.registerCollections(collections);

    }

    @Test
    public void test() {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.lookup("data_log", "_id", "user_id", "dataLogs"),
                Aggregation.project("name", "email", "age", "dataLogs"),
                Aggregation.match(Criteria.where("_id").exists(true)),
                Aggregation.sort(Sort.Direction.DESC, "name")
        );

//        AggregationResults<Document> resultList = mongoTemplate.aggregate(aggregation, "user_log", Document.class);
//        assertThat(resultList).isNotNull();


    }
}
