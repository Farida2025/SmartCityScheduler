package com.smartcity.scheduler;

import com.smartcity.scheduler.graph.scc.TarjanSCC;
import com.smartcity.scheduler.util.Metrics;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Basic tests for graph construction and simple SCC functionality
 * using the TarjanSCC class for verification.
 */
public class SimpleGraphTest {

    /**
     * Tests basic graph construction and a simple case with no cycles.
     */
    @Test
    void testSimpleDAGConstruction() {
        int n = 5;
        TarjanSCC graph = new TarjanSCC(n);

        // Add edges: 0 -> 1, 1 -> 2, 3 -> 4
        graph.addEdge(0, 1);
        graph.addEdge(1, 2);
        graph.addEdge(3, 4);

        // In a DAG, every node is its own SCC
        Metrics metrics = new Metrics();
        List<List<Integer>> sccs = graph.run(metrics);

        // 1. Check if the correct number of SCCs is found (V=5, E=3. Each node is an SCC).
        assertEquals(n, sccs.size(), "A simple DAG should result in N components (one for each node).");

        // 2. Check metrics (V and E counts)
        assertEquals(n, metrics.sccDfsVisits, "DFS must visit every node.");
        assertEquals(3, metrics.sccEdgesTraversed, "DFS must traverse exactly 3 edges.");
    }

    /**
     * Tests a graph with a clear cycle (Strongly Connected Component).
     */
    @Test
    void testSingleSCCCycle() {
        int n = 3;
        TarjanSCC graph = new TarjanSCC(n);

        // Add cycle: 0 -> 1 -> 2 -> 0
        graph.addEdge(0, 1);
        graph.addEdge(1, 2);
        graph.addEdge(2, 0);

        Metrics metrics = new Metrics();
        List<List<Integer>> sccs = graph.run(metrics);

        // 1. Check if only one SCC is found
        assertEquals(1, sccs.size(), "A single cycle of 3 nodes should result in 1 SCC.");

        // 2. Check if the SCC contains all nodes
        assertEquals(n, sccs.get(0).size(), "The single SCC must contain all 3 nodes.");

        // 3. Check metrics
        assertEquals(n, metrics.sccDfsVisits, "DFS must visit all nodes.");
        assertEquals(3, metrics.sccEdgesTraversed, "DFS must traverse all 3 edges.");
    }
}