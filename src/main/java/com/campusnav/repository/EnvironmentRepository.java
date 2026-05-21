package com.campusnav.repository;

import com.campusnav.model.EnvironmentDataPoint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Reads the 10,000+ environmental data points stored in DynamoDB by the Python ETL pipeline.
 * Each record represents one day's aggregated sensor readings for a path segment.
 */
@Repository
@Profile("aws")
public class EnvironmentRepository {

    private final DynamoDbClient dynamoDB;
    private final String envTable;

    public EnvironmentRepository(DynamoDbClient dynamoDB,
                                  @Value("${aws.dynamodb.table.environment}") String envTable) {
        this.dynamoDB = dynamoDB;
        this.envTable = envTable;
    }

    public List<EnvironmentDataPoint> loadAll() {
        ScanResponse response = dynamoDB.scan(ScanRequest.builder()
            .tableName(envTable)
            .build());

        return response.items().stream()
            .map(this::itemToDataPoint)
            .collect(Collectors.toList());
    }

    public List<EnvironmentDataPoint> loadForEdge(String edgeId) {
        ScanResponse response = dynamoDB.scan(ScanRequest.builder()
            .tableName(envTable)
            .filterExpression("edgeId = :eid")
            .expressionAttributeValues(Map.of(
                ":eid", AttributeValue.builder().s(edgeId).build()
            ))
            .build());

        return response.items().stream()
            .map(this::itemToDataPoint)
            .collect(Collectors.toList());
    }

    private EnvironmentDataPoint itemToDataPoint(Map<String, AttributeValue> item) {
        EnvironmentDataPoint dp = new EnvironmentDataPoint(
            item.get("edgeId").s(),
            item.get("date").s(),
            Double.parseDouble(item.get("avgLighting").n()),
            Double.parseDouble(item.get("avgCrowdDensity").n()),
            Double.parseDouble(item.get("surfaceCondition").n()),
            Double.parseDouble(item.get("securityCoverage").n())
        );
        return dp;
    }
}
