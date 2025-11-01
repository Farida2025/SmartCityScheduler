package com.smartcity.scheduler.graph.topo;

import java.util.*;
import com.smartcity.scheduler.util.Metrics;

/**
 * A utility class responsible for creating the Condensation Graph (a Directed Acyclic Graph)
 * from the original graph's Strongly Connected Components (SCCs), and finding the
 * topological order of these components using Kahn's algorithm.
 */
public class Condensation {

    /**
     * Builds the Condensation Graph (DAG) where nodes are the SCCs of the original graph.
     * Edges between components are assigned the minimum weight of all original edges
     * connecting nodes between those two components.
     * * @param compsCount The number of components (nodes in the DAG).
     * @param edgesList List of original graph edges.
     * @param compId Array mapping original node ID to its Component ID.
     * @param edgeWeights Array of weights for the original edges.
     * @return The adjacency list of the Condensation DAG.
     */
    public static List<List<long[]>> buildCondensation(int compsCount, List<int[]> edgesList, int[] compId, long[] edgeWeights) {
        // We use Map to efficiently find the minimum weight between two components
        List<Map<Integer, Long>> tmpMaps = new ArrayList<>();
        for (int i = 0; i < compsCount; i++) tmpMaps.add(new HashMap<>());

        for (int i = 0; i < edgesList.size(); i++) {
            int u = edgesList.get(i)[0];
            int v = edgesList.get(i)[1];
            long w = edgeWeights[i];
            int cu = compId[u], cv = compId[v];

            // A condensation edge exists only if it connects different components
            if (cu != cv) {
                Map<Integer, Long> map = tmpMaps.get(cu);
                // Take the minimum weight edge between the components
                map.put(cv, Math.min(map.getOrDefault(cv, Long.MAX_VALUE), w));
            }
        }

        // Convert Map to List<long[]> for the final adjacency list structure
        List<List<long[]>> adj = new ArrayList<>();
        for (int i = 0; i < compsCount; i++) {
            List<long[]> list = new ArrayList<>();
            for (Map.Entry<Integer, Long> e : tmpMaps.get(i).entrySet()) {
                list.add(new long[]{e.getKey(), e.getValue()});
            }
            adj.add(list);
        }
        return adj;
    }

    /**
     * Finds the topological order of the components (DAG nodes) using Kahn's algorithm.
     * This method is instrumented to measure complexity metrics (V' and E').
     * * @param dag The adjacency list of the Condensation DAG.
     * @param metrics The Metrics object to record queue operations (V' + E').
     * @return A list of component IDs in topological order.
     */
    public static List<Integer> kahnTopo(List<List<long[]>> dag, Metrics metrics) {
        int n = dag.size();
        int[] inDegree = new int[n];

        // 1. Calculate in-degrees and COUNT E'
        for (List<long[]> neighbors : dag) {
            for (long[] edge : neighbors) {
                inDegree[(int) edge[0]]++;
                metrics.topoQueueOperations++;
            }
        }

        Queue<Integer> q = new LinkedList<>();

        // 2. Initialize queue and COUNT V'
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) {
                q.add(i);
                metrics.topoQueueOperations++;
            }
        }

        List<Integer> topoOrder = new ArrayList<>();

        // 3. Process queue and COUNT V' + E'
        while (!q.isEmpty()) {
            int u = q.poll();
            metrics.topoQueueOperations++;
            topoOrder.add(u);

            for (long[] edge : dag.get(u)) {
                int v = (int) edge[0];
                inDegree[v]--;

                if (inDegree[v] == 0) {
                    q.add(v);
                    metrics.topoQueueOperations++;
                }
            }
        }

        return topoOrder;
    }
}