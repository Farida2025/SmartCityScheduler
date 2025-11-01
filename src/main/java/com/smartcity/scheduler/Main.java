package com.smartcity.scheduler;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.smartcity.scheduler.graph.scc.TarjanSCC;
import com.smartcity.scheduler.graph.topo.Condensation;
import com.smartcity.scheduler.graph.dagsp.DagSP;
import com.smartcity.scheduler.model.TasksJson;
import com.smartcity.scheduler.util.Metrics;

import java.io.FileReader;
import java.io.Reader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The main execution class for the Smart City Scheduler project.
 * This class orchestrates the entire process: reading the graph, finding SCCs,
 * building the Condensation DAG, determining the Topological Order,
 * calculating Critical (Longest) and Shortest Paths, and collecting all performance metrics.
 */
public class Main {

    /**
     * The entry point of the application. Executes the complete scheduling pipeline
     * and reports the results and performance metrics.
     * * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // --- 1. Initialize Metrics and Start Total Timer ---
        Metrics metrics = new Metrics();
        long totalStart = System.nanoTime();

        // Declare tasks and dag outside try block for scope access
        TasksJson tasks = null;
        List<List<long[]>> dag = Collections.emptyList();

        try {
            // Note: Change "tasks.json" to the name of one of the 9 generated files for testing
            Path dataPath = Path.of("data/tasks.json");
            Gson gson = new GsonBuilder().create();

            try (Reader r = new FileReader(dataPath.toFile())) {
                tasks = gson.fromJson(r, TasksJson.class);
            }

            System.out.println("Directed: " + tasks.directed);
            System.out.println("Nodes (V): " + tasks.n);
            System.out.println("Edges count (E): " + tasks.edges.size());
            System.out.println("Source: " + tasks.source);
            System.out.println("Weight model: " + tasks.weight_model);

            // --- Tarjan SCC Initialization ---
            TarjanSCC tarjan = new TarjanSCC(tasks.n);
            List<int[]> edgesList = new ArrayList<>();
            long[] edgeWeights = new long[tasks.edges.size()];
            for (int i = 0; i < tasks.edges.size(); i++) {
                TasksJson.Edge e = tasks.edges.get(i);
                tarjan.addEdge(e.u, e.v);
                edgesList.add(new int[]{e.u, e.v});
                edgeWeights[i] = e.w;
            }

            // --- Tarjan SCC Run (with metrics) ---
            List<List<Integer>> comps = tarjan.run(metrics);
            System.out.println("\nSCCs found: " + comps.size());
            for (int i = 0; i < comps.size(); i++) {
                System.out.println("Component " + i + " (size=" + comps.get(i).size() + "): " + comps.get(i));
            }

            // mapping node -> compId
            int[] compId = TarjanSCC.componentIdMapping(tasks.n, comps);

            // --- Build Condensation DAG ---
            dag = Condensation.buildCondensation(comps.size(), edgesList, compId, edgeWeights);
            System.out.println("\nCondensation DAG (components adjacency, V': " + dag.size() + "):");
            for (int i = 0; i < dag.size(); i++) {
                System.out.print(i + " -> ");
                for (long[] e : dag.get(i)) System.out.print("[" + (int)e[0] + ",w=" + e[1] + "] ");
                System.out.println();
            }

            // --- Topological Order of components (with metrics) ---
            List<Integer> topo = Condensation.kahnTopo(dag, metrics);
            System.out.println("\nTopological order of components: " + topo);

            // --- Derived Order of Original Tasks ---
            List<Integer> finalTaskOrder = new ArrayList<>();
            for (int compIdVal : topo) {
                List<Integer> tasksInComponent = comps.get(compIdVal);
                finalTaskOrder.addAll(tasksInComponent);
            }

            System.out.println("\n*** Derived Order of Original Tasks ***");
            System.out.println(finalTaskOrder);
            System.out.println("\nOrder Grouped by Component:");
            for (int compIdVal : topo) {
                System.out.println("Comp " + compIdVal + ": " + comps.get(compIdVal));
            }

            // find source component
            int sourceNode = tasks.source != null ? tasks.source : -1;
            int sourceComp = (sourceNode >= 0) ? compId[sourceNode] : 0;
            System.out.println("\nSource node " + sourceNode + " is in component " + sourceComp);

            // --- Shortest and Longest on Condensation DAG (with metrics) ---
            // Reset relaxations counter before run
            metrics.dagspRelaxations = 0;
            long[] shortest = DagSP.shortestFrom(sourceComp, dag, topo, metrics);
            long[] longest = DagSP.longestFrom(sourceComp, dag, topo, metrics);

            System.out.println("\nShortest distances from component " + sourceComp + ":");
            for (int i = 0; i < shortest.length; i++) {
                System.out.println("comp " + i + " -> " + (shortest[i] >= DagSP.INF/2 ? "INF" : shortest[i]));
            }

            System.out.println("\nLongest distances from component " + sourceComp + ":");
            for (int i = 0; i < longest.length; i++) {
                System.out.println("comp " + i + " -> " + (longest[i] <= DagSP.INF/2 * -1 ? "N/A" : longest[i]));
            }

            // --- Critical Path (Longest Path) Analysis ---
            long maxLen = Long.MIN_VALUE;
            int criticalTargetComp = -1;
            for (int i = 0; i < longest.length; i++) {
                if (longest[i] > maxLen) {
                    maxLen = longest[i];
                    criticalTargetComp = i;
                }
            }

            System.out.println("\n*** Critical Path Analysis ***");
            if (criticalTargetComp != -1 && maxLen > Long.MIN_VALUE / 8) {
                List<Integer> criticalPath = DagSP.reconstructLongestPath(sourceComp, criticalTargetComp, dag, topo);

                System.out.println("Critical Path Length (Max Duration): " + maxLen);
                System.out.println("Critical Path Ends at Component: " + criticalTargetComp);
                System.out.println("Critical Path (Components Sequence): " + criticalPath);

                System.out.print("Critical Path (Original Tasks): [");
                boolean first = true;
                for (int compIdVal : criticalPath) {
                    if (!first) System.out.print(", ");
                    System.out.print("(" + compIdVal + ": " + comps.get(compIdVal) + ")");
                    first = false;
                }
                System.out.println("]");

            } else {
                System.out.println("Critical path analysis failed or source component is isolated.");
            }

            // reconstruct one shortest path
            int best = -1;
            long bestDist = Long.MAX_VALUE;

            if (!topo.isEmpty()) {
                int finalCompId = topo.get(topo.size() - 1);
                if (shortest[finalCompId] != DagSP.INF) {
                    best = finalCompId;
                    bestDist = shortest[finalCompId];
                }
            }


            if (best != -1 && bestDist != DagSP.INF) {
                System.out.println("\nOne shortest path to the final component " + best + ": " + DagSP.reconstructShortestPath(sourceComp, best, dag, topo));
            } else {
                System.out.println("\nCould not find a shortest path to the final component for reconstruction example.");
            }

        } catch (Exception e) {
            System.err.println("\n--- ERROR ---");
            System.err.println("Could not process graph. Check if data/tasks.json exists and is valid.");
            e.printStackTrace();
        }

        // --- 6. Complete Total Timer and Output Metrics ---
        metrics.totalTimeNano = System.nanoTime() - totalStart;

        System.out.println("\n========================================");
        System.out.println("FINAL EXECUTION METRICS:");
        // Use dag.size() for V'
        System.out.println("Condensation Nodes (V'): " + dag.size());
        System.out.println(metrics);
        System.out.println("========================================");
    }
}