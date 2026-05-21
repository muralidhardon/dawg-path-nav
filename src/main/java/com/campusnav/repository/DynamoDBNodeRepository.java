package com.campusnav.repository;

import com.campusnav.model.CampusEdge;
import com.campusnav.model.CampusNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
@Profile("aws")
public class DynamoDBNodeRepository implements NodeRepository {

    private final DynamoDbClient dynamoDB;
    private final String nodesTable;
    private final String edgesTable;

    public DynamoDBNodeRepository(DynamoDbClient dynamoDB,
                                   @Value("${aws.dynamodb.table.nodes}") String nodesTable,
                                   @Value("${aws.dynamodb.table.edges}") String edgesTable) {
        this.dynamoDB = dynamoDB;
        this.nodesTable = nodesTable;
        this.edgesTable = edgesTable;
    }

    @Override
    public List<CampusNode> loadNodes() {
        ScanResponse response = dynamoDB.scan(ScanRequest.builder()
            .tableName(nodesTable)
            .build());

        return response.items().stream()
            .map(this::itemToNode)
            .collect(Collectors.toList());
    }

    @Override
    public List<CampusEdge> loadEdges() {
        ScanResponse response = dynamoDB.scan(ScanRequest.builder()
            .tableName(edgesTable)
            .build());

        return response.items().stream()
            .map(this::itemToEdge)
            .collect(Collectors.toList());
    }

    private CampusNode itemToNode(Map<String, AttributeValue> item) {
        return new CampusNode(
            item.get("id").s(),
            item.get("name").s(),
            Double.parseDouble(item.get("latitude").n()),
            Double.parseDouble(item.get("longitude").n()),
            Boolean.parseBoolean(item.getOrDefault("accessible",
                AttributeValue.builder().bool(false).build()).bool().toString()),
            item.getOrDefault("type", AttributeValue.builder().s("BUILDING").build()).s()
        );
    }

    private CampusEdge itemToEdge(Map<String, AttributeValue> item) {
        return new CampusEdge(
            item.get("fromId").s(),
            item.get("toId").s(),
            Double.parseDouble(item.get("distanceMeters").n()),
            Double.parseDouble(item.get("safetyScore").n()),
            Double.parseDouble(item.get("accessibilityScore").n())
        );
    }
}
