package com.smartcity.scheduler.util;


public class Metrics {
    // SCC
    public long sccDfsVisits = 0;
    public long sccEdgesTraversed = 0;

    // Topo / Kahn (queue operations)
    public long topoQueueOperations = 0;

    // DAG-SP
    public long dagspRelaxations = 0;
    public long totalTimeNano = 0;

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Metrics{");
        sb.append("sccDfsVisits=").append(sccDfsVisits);
        sb.append(", sccEdgesTraversed=").append(sccEdgesTraversed);
        sb.append(", topoQueueOperations=").append(topoQueueOperations);
        sb.append(", dagspRelaxations=").append(dagspRelaxations);
        sb.append(", totalTimeNano=").append(totalTimeNano);
        sb.append('}');
        return sb.toString();
    }
}
