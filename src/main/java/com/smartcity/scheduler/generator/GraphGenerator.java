package com.smartcity.scheduler.generator;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
/**
 * A utility class responsible for generating the 9 required JSON datasets
 * with varying sizes (Small, Medium, Large) and structures (Sparse DAG, Dense Cyclic, Mixed).
 */
public class GraphGenerator {

    private static final Random RND = new Random();
    private static final long MAX_WEIGHT = 10;
    private static final Path DATA_DIR = Paths.get("data");


    public static List<GeneratedEdge> generate(int n, int targetEdgeCount, boolean forceDAG, boolean forceSCC) {
        Set<String> edgeSet = new HashSet<>();
        List<GeneratedEdge> edges = new ArrayList<>();

        if (n <= 1) return edges;

        if (forceSCC && !forceDAG && n >= 3) {
            int cycleSize = Math.min(n, 4);
            for (int i = 0; i < cycleSize; i++) {
                int u = i;
                int v = (i + 1) % cycleSize;
                edges.add(new GeneratedEdge(u, v, RND.nextLong(MAX_WEIGHT) + 1));
                edgeSet.add(u + "-" + v);
            }
        }

        while (edges.size() < targetEdgeCount) {
            int u = RND.nextInt(n);
            int v = RND.nextInt(n);

            if (u == v) continue;

            if (forceDAG && u >= v) continue;

            String edgeKey = u + "-" + v;
            if (edgeSet.contains(edgeKey)) continue;

            edges.add(new GeneratedEdge(u, v, RND.nextLong(MAX_WEIGHT) + 1));
            edgeSet.add(edgeKey);
        }

        return edges;
    }

    public static void saveGraph(String filename, int n, List<GeneratedEdge> edges, String description) throws IOException {
        Integer source = RND.nextInt(n);
        GeneratedTasksJson graph = new GeneratedTasksJson(n, edges, source);

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Path path = DATA_DIR.resolve(filename);

        try (FileWriter writer = new FileWriter(path.toFile())) {
            gson.toJson(graph, writer);
            System.out.printf("Generated: %s (n=%d, m=%d). Desc: %s%n", filename, n, edges.size(), description);
        }
    }

    public static void main(String[] args) throws IOException {
        if (!DATA_DIR.toFile().exists()) {
            DATA_DIR.toFile().mkdirs();
        }

        System.out.println("--- Generating 9 Required Datasets ---");

        int n_small = 8;
        saveGraph("small_1_sparse_dag.json", n_small, generate(n_small, 8, true, false), "Sparse DAG (Linear)");

        saveGraph("small_2_dense_cyclic.json", n_small, generate(n_small, 20, false, true), "Dense Cyclic (One large SCC)");

        List<GeneratedEdge> edges_s3 = generate(n_small, 5, false, true);
        edges_s3.add(new GeneratedEdge(4, 5, 1));
        edges_s3.add(new GeneratedEdge(6, 7, 1));
        saveGraph("small_3_mixed_2scc.json", n_small, edges_s3, "Mixed (Multiple small SCCs/DAG parts)");

        int n_medium = 15;

        saveGraph("medium_4_sparse_dag.json", n_medium, generate(n_medium, 25, true, false), "Sparse DAG");

        saveGraph("medium_5_dense_cyclic.json", n_medium, generate(n_medium, 100, false, true), "Dense Cyclic (Testing Tarjan on dense graph)");

        saveGraph("medium_6_mixed_balanced.json", n_medium, generate(n_medium, 40, false, true), "Mixed Structure (Balanced Density)");


        int n_large = 40;

        saveGraph("large_7_sparse_dag.json", n_large, generate(n_large, 80, true, false), "Large Sparse DAG (Linear Test)");

        saveGraph("large_8_dense_cyclic.json", n_large, generate(n_large, 500, false, true), "Large Dense Cyclic (High Edge Count)");

        saveGraph("large_9_mixed_test.json", n_large, generate(n_large, 200, false, true), "Large Mixed (Complex scheduling)");

        System.out.println("\nTotal 9 datasets generated in /data/ folder. Requirement fulfilled!");
    }
}