package com.smartcity.scheduler.model;

import java.util.List;

/**
 * The primary data model for parsing the input graph from the 'tasks.json' format.
 * This class defines the overall structure of the scheduling problem, including
 * graph properties and the list of edges.
 */
public class TasksJson {

    public boolean directed;
    public int n;
    public List<Edge> edges;
    public Integer source;
    public String weight_model;
    public static class Edge {
        public int u;
        public int v;
        public long w;
    }
}