package com.smartcity.scheduler.graph.dagsp;

import java.util.*;
import com.smartcity.scheduler.util.Metrics;

/**
 * Implements the Single-Source Shortest/Longest Path algorithms
 * on a Directed Acyclic Graph (DAG), specifically the Condensation Graph.
 * The efficiency relies on the topological order of the graph's nodes (components).
 */
public class DagSP {

    /** The representation of infinite distance for shortest path calculations. */
    public static final long INF = Long.MAX_VALUE / 4;

    /**
     * Calculates the shortest path distances from a source component on the DAG.
     * Complexity: O(V' + E'), where V' is the number of components and E' is the number of edges in the Condensation DAG.
     * * @param sourceComp The starting component index.
     * @param dag The adjacency list of the Condensation DAG.
     * @param topoOrder The topological order of the components.
     * @param metrics The Metrics object to record relaxations (E').
     * @return An array of shortest distances from the source to every other component.
     */
    public static long[] shortestFrom(int sourceComp, List<List<long[]>> dag, List<Integer> topoOrder, Metrics metrics) {
        int n = dag.size();
        long[] dist = new long[n];
        Arrays.fill(dist, INF);
        dist[sourceComp] = 0;

        for (int u : topoOrder) {
            if (dist[u] == INF) continue;
            for (long[] e : dag.get(u)) {
                metrics.dagspRelaxations++;
                int v = (int) e[0];
                long w = e[1];
                if (dist[v] > dist[u] + w) dist[v] = dist[u] + w;
            }
        }
        return dist;
    }

    /**
     * Calculates the longest path distances (Critical Path) from a source component on the DAG.
     * Complexity: O(V' + E').
     * * @param sourceComp The starting component index.
     * @param dag The adjacency list of the Condensation DAG.
     * @param topoOrder The topological order of the components.
     * @param metrics The Metrics object to record relaxations (E').
     * @return An array of longest distances from the source to every other component.
     */
    public static long[] longestFrom(int sourceComp, List<List<long[]>> dag, List<Integer> topoOrder, Metrics metrics) {
        int n = dag.size();
        long[] dist = new long[n];
        // Using a large negative value to avoid overflow issues with Long.MIN_VALUE
        Arrays.fill(dist, Long.MIN_VALUE / 4);
        dist[sourceComp] = 0;

        for (int u : topoOrder) {
            if (dist[u] <= Long.MIN_VALUE / 8) continue;
            for (long[] e : dag.get(u)) {
                metrics.dagspRelaxations++;
                int v = (int) e[0];
                long w = e[1];
                if (dist[v] < dist[u] + w) dist[v] = dist[u] + w;
            }
        }
        return dist;
    }

    /**
     * Reconstructs the longest path (Critical Path) from the source to a target component.
     * * @param sourceComp The starting component index.
     * @param targetComp The ending component index.
     * @param dag The Condensation DAG.
     * @param topoOrder The topological order (needed for calculation, though parent array is built during the pass).
     * @return A list of component IDs representing the path, or an empty list if not reachable.
     */
    public static List<Integer> reconstructLongestPath(int sourceComp, int targetComp, List<List<long[]>> dag, List<Integer> topoOrder) {
        int n = dag.size();
        long[] dist = new long[n];
        Arrays.fill(dist, Long.MIN_VALUE / 4);
        int[] parent = new int[n];
        Arrays.fill(parent, -1);

        dist[sourceComp] = 0;

        for (int u : topoOrder) {
            if (dist[u] <= Long.MIN_VALUE / 8) continue;

            for (long[] e : dag.get(u)) {
                int v = (int) e[0];
                long w = e[1];

                if (dist[v] < dist[u] + w) {
                    dist[v] = dist[u] + w;
                    parent[v] = u;
                }
            }
        }

        if (dist[targetComp] <= Long.MIN_VALUE / 8) return Collections.emptyList();

        List<Integer> path = new ArrayList<>();
        int cur = targetComp;
        while (cur != -1) {
            path.add(cur);
            if (cur == sourceComp) break;
            cur = parent[cur];
        }

        Collections.reverse(path);
        return path;
    }

    /**
     * Reconstructs the shortest path from the source to a target component.
     * * @param sourceComp The starting component index.
     * @param targetComp The ending component index.
     * @param dag The Condensation DAG.
     * @param topoOrder The topological order.
     * @return A list of component IDs representing the path, or an empty list if not reachable.
     */
    public static List<Integer> reconstructShortestPath(int sourceComp, int targetComp, List<List<long[]>> dag, List<Integer> topoOrder) {
        int n = dag.size();
        long[] dist = new long[n];
        Arrays.fill(dist, INF);
        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        dist[sourceComp] = 0;

        for (int u : topoOrder) {
            if (dist[u] == INF) continue;
            for (long[] e : dag.get(u)) {
                int v = (int) e[0];
                long w = e[1];
                if (dist[v] > dist[u] + w) {
                    dist[v] = dist[u] + w;
                    parent[v] = u;
                }
            }
        }
        if (dist[targetComp] == INF) return Collections.emptyList();

        List<Integer> path = new ArrayList<>();
        int cur = targetComp;
        while (cur != -1) {
            path.add(cur);
            if (cur == sourceComp) break;
            cur = parent[cur];
        }
        Collections.reverse(path);
        return path;
    }
}