package com.smartcity.scheduler.generator;
/**
 * A class representing an edge in the graph for dataset generation purposes.
 * It is used for serializing the graph data into the tasks.json format.
 */

public class GeneratedEdge {
    public int u;
    public int v;
    public long w;

    public GeneratedEdge(int u, int v, long w) {
        this.u = u;
        this.v = v;
        this.w = w;
    }
}