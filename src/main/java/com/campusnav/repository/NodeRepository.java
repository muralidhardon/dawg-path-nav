package com.campusnav.repository;

import com.campusnav.model.CampusEdge;
import com.campusnav.model.CampusNode;

import java.util.List;

public interface NodeRepository {
    List<CampusNode> loadNodes();
    List<CampusEdge> loadEdges();
}
