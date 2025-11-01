package com.smartcity.scheduler.generator;
import java.util.List;

/**
 * A data model representing the overall structure of the scheduling problem,
 * corresponding directly to the format required by the 'tasks.json' file.
 * This class is used by Gson for serialization during the dataset generation phase.
 */

public class GeneratedTasksJson {
    public boolean directed = true;
    public int n;
    public List<GeneratedEdge> edges;
    public Integer source;
    public String weight_model = "edge";

    public GeneratedTasksJson(int n, List<GeneratedEdge> edges, Integer source) {
        this.n = n;
        this.edges = edges;
        this.source = source;
    }
}