package com.campusnav.repository;

import com.campusnav.model.CampusEdge;
import com.campusnav.model.CampusNode;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Repository
@Profile("!aws")
public class LocalNodeRepository implements NodeRepository {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<CampusNode> loadNodes() {
        return loadFromClasspath("data/campus_nodes.json", new TypeReference<>() {});
    }

    @Override
    public List<CampusEdge> loadEdges() {
        return loadFromClasspath("data/campus_edges.json", new TypeReference<>() {});
    }

    private <T> T loadFromClasspath(String path, TypeReference<T> typeRef) {
        try {
            InputStream in = new ClassPathResource(path).getInputStream();
            return objectMapper.readValue(in, typeRef);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load campus data from " + path, e);
        }
    }
}
