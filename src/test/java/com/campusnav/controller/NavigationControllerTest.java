package com.campusnav.controller;

import com.campusnav.model.RouteResponse;
import com.campusnav.service.NavigationService;
import com.campusnav.service.GraphLoaderService;
import com.campusnav.graph.WeightedCampusGraph;
import com.campusnav.model.CampusNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NavigationController.class)
class NavigationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NavigationService navigationService;

    @MockBean
    private GraphLoaderService graphLoaderService;

    @Test
    void routeEndpoint_returns200() throws Exception {
        RouteResponse response = new RouteResponse();
        response.setPath(List.of());
        response.setTotalDistanceMeters(250.0);
        response.setEstimatedWalkingTimeSeconds(178);
        response.setOptimizationMode("balanced");

        when(navigationService.route("hub", "red_square", "balanced")).thenReturn(response);

        mockMvc.perform(get("/api/v1/route")
                .param("from", "hub")
                .param("to", "red_square")
                .param("mode", "balanced"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.optimizationMode").value("balanced"))
            .andExpect(jsonPath("$.totalDistanceMeters").value(250.0));
    }

    @Test
    void routeEndpoint_defaultsModeToBalanced() throws Exception {
        RouteResponse response = new RouteResponse();
        response.setPath(List.of());
        response.setOptimizationMode("balanced");

        when(navigationService.route("hub", "drumheller", "balanced")).thenReturn(response);

        mockMvc.perform(get("/api/v1/route")
                .param("from", "hub")
                .param("to", "drumheller"))
            .andExpect(status().isOk());
    }

    @Test
    void nodesEndpoint_returns200() throws Exception {
        WeightedCampusGraph mockGraph = new WeightedCampusGraph();
        mockGraph.addNode(new CampusNode("hub", "HUB", 47.6567, -122.3049, true, "BUILDING"));

        when(graphLoaderService.getGraph()).thenReturn(mockGraph);

        mockMvc.perform(get("/api/v1/nodes"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("hub"));
    }

    @Test
    void nodeById_returns200_whenExists() throws Exception {
        WeightedCampusGraph mockGraph = new WeightedCampusGraph();
        mockGraph.addNode(new CampusNode("hub", "HUB", 47.6567, -122.3049, true, "BUILDING"));

        when(graphLoaderService.getGraph()).thenReturn(mockGraph);

        mockMvc.perform(get("/api/v1/nodes/hub"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value("hub"))
            .andExpect(jsonPath("$.name").value("HUB"));
    }

    @Test
    void nodeById_returns404_whenNotExists() throws Exception {
        when(graphLoaderService.getGraph()).thenReturn(new WeightedCampusGraph());

        mockMvc.perform(get("/api/v1/nodes/nonexistent"))
            .andExpect(status().isNotFound());
    }

    @Test
    void graphStats_returns200() throws Exception {
        WeightedCampusGraph mockGraph = new WeightedCampusGraph();
        when(graphLoaderService.getGraph()).thenReturn(mockGraph);

        mockMvc.perform(get("/api/v1/graph/stats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ready"));
    }

    @Test
    void invalidNode_returns400() throws Exception {
        when(navigationService.route("bad_node", "hub", "balanced"))
            .thenThrow(new IllegalArgumentException("Unknown start location: bad_node"));

        mockMvc.perform(get("/api/v1/route")
                .param("from", "bad_node")
                .param("to", "hub"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").exists());
    }
}
