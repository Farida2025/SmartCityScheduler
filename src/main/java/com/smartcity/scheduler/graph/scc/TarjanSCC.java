package com.smartcity.scheduler.graph.scc;

import com.smartcity.scheduler.util.Metrics;

import java.util.*;

/**
 * Implements Tarjan's algorithm for finding Strongly Connected Components (SCCs)
 * in a directed graph. The implementation is instrumented to measure complexity metrics (V and E).
 */
public class TarjanSCC {
    private final List<List<Integer>> g;
    private final int n;

    private int time = 0;
    private final int[] disc;
    private final int[] low;
    private final boolean[] inStack;
    private final Deque<Integer> stack;
    private final List<List<Integer>> components;

    /**
     * Constructs the TarjanSCC finder for a graph with n nodes.
     * @param n The number of nodes in the graph.
     */
    public TarjanSCC(int n) {
        this.n = n;
        g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        disc = new int[n];
        Arrays.fill(disc, -1);
        low = new int[n];
        inStack = new boolean[n];
        stack = new ArrayDeque<>();
        components = new ArrayList<>();
    }

    /**
     * Adds a directed edge from node u to node v.
     * @param u The starting node.
     * @param v The ending node.
     */
    public void addEdge(int u, int v) {
        g.get(u).add(v);
    }

    /**
     * Executes Tarjan's algorithm to find all SCCs.
     * @param metrics The Metrics object to record V and E counts.
     * @return A list of lists, where each inner list represents an SCC.
     */
    public List<List<Integer>> run(Metrics metrics) {
        for (int i = 0; i < n; i++) {
            if (disc[i] == -1) {
                dfs(i, metrics);
            }
        }
        return components;
    }

    /**
     * The Depth First Search (DFS) component of Tarjan's algorithm,
     * instrumented to count node visits and edge traversals.
     */
    private void dfs(int u, Metrics metrics) {
        metrics.sccDfsVisits++;

        disc[u] = low[u] = time++;
        stack.push(u);
        inStack[u] = true;

        for (int v : g.get(u)) {
            metrics.sccEdgesTraversed++;

            if (disc[v] == -1) {
                dfs(v, metrics);
                low[u] = Math.min(low[u], low[v]);
            } else if (inStack[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }

        if (low[u] == disc[u]) {
            List<Integer> comp = new ArrayList<>();
            while (true) {
                int v = stack.pop();
                inStack[v] = false;
                comp.add(v);
                if (v == u) break;
            }
            components.add(comp);
        }
    }

    /**
     * Creates a mapping array where index is the original node ID and the value
     * is the Component ID (index in the 'comps' list).
     * @param n The total number of nodes.
     * @param comps The list of all found SCCs.
     * @return An array mapping node ID to Component ID.
     */
    public static int[] componentIdMapping(int n, List<List<Integer>> comps) {
        int[] id = new int[n];
        Arrays.fill(id, -1);
        for (int i = 0; i < comps.size(); i++) {
            for (int v : comps.get(i)) id[v] = i;
        }
        return id;
    }
}