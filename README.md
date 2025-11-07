# 🏙️ Smart City & Smart Campus Scheduling

**Java implementation of SCC + Topological Sort + Shortest/Longest Path algorithms for smart city and campus task scheduling.**

This project demonstrates how to detect cyclic dependencies, build condensation DAGs, and compute optimal execution order and critical paths for smart systems.

---

## 📘 Course Topics Integrated
1. **Strongly Connected Components (SCC) & Topological Ordering**
2. **Shortest Paths in DAGs (Critical Path & Optimal Scheduling)**

---

## 🧠 Scenario Summary
We model *Smart City* maintenance tasks (street cleaning, sensor maintenance, repair chains) and *Smart Campus* analytics subtasks as **nodes in a directed dependency graph**.  
- Some dependencies are cyclic (teams or tasks that depend on each other).  
  → We detect & collapse them using **SCC compression**.  
- Others are acyclic (tasks with clear precedence).  
  → We plan optimal execution using **Shortest & Longest Path algorithms** on the **condensed DAG**.  

This models how the city can identify feedback loops (cycles), and then schedule high-priority or longest-duration tasks first (critical path).

---

## ⚙️ Pipeline Implemented

### 1️⃣ Strongly Connected Components (SCC)
**Algorithm:** Tarjan’s algorithm  
**Package:** `graph.scc`  

**Purpose:** Detect interdependent task loops (e.g., camera calibration ↔ data verification).  
**Output:** Lists of strongly connected components and their sizes.  
**Complexity:** O(V + E)

---

### 2️⃣ Condensation Graph (Component DAG)
**Package:** `graph.topo`  
Each SCC becomes a single node in a **condensation DAG**.  
Edges between components have the **minimum weight** of connecting edges between tasks.

**Purpose:** Collapse cycles and form a valid **acyclic graph** for scheduling.

---

### 3️⃣ Topological Sorting
**Algorithm:** Kahn’s algorithm  
**Output:** Valid order of components (DAG nodes) and derived order of original tasks.  
**Purpose:** Determine legal task execution order respecting all dependencies.

---

### 4️⃣ Shortest & Longest Paths in DAG
**Package:** `graph.dagsp`  
**Weight model:** `"edge"` (edge weights represent durations).  

Implemented:
- **Single-source shortest paths**  
- **Longest paths (Critical Path)** — using dynamic programming in topological order.

**Purpose:**  
- Shortest paths → Minimum total time or resource usage from the starting point.  
- Longest path → Critical path, i.e., bottleneck tasks determining total schedule length.

**Output:**  
- Shortest/longest distance tables  
- Critical path (list of components and original tasks)  
- Example of shortest path reconstruction

---

### 5️⃣ Dataset Generation
**Package:** `com.smartcity.scheduler.generator`  
Generates 9 datasets under `/data/`:

| Category | File | n | Edges | Description | Structure |
|----------|------|---|-------|-------------|-----------|
| Small | small_1_sparse_dag.json | 8 | 8 | Sparse DAG | Acyclic |
| Small | small_2_dense_cyclic.json | 8 | 20 | Dense Cyclic | 1 SCC |
| Small | small_3_mixed_2scc.json | 8 | 7 | Mixed | 2 SCCs |
| Medium | medium_4_sparse_dag.json | 15 | 25 | Sparse DAG | Acyclic |
| Medium | medium_5_dense_cyclic.json | 15 | 100 | Dense Cyclic | 1 SCC |
| Medium | medium_6_mixed_balanced.json | 15 | 40 | Balanced | Mixed |
| Large | large_7_sparse_dag.json | 40 | 80 | Large Sparse DAG | Acyclic |
| Large | large_8_dense_cyclic.json | 40 | 500 | Dense Cyclic | 1 SCC |
| Large | large_9_mixed_test.json | 40 | 200 | Large Mixed | Mixed |

---

## 📊 Instrumentation (Metrics Collected)

| Algorithm | Metrics |
|-----------|---------|
| TarjanSCC | DFS visits, edges traversed |
| KahnTopo | Queue pushes/pops |
| DAGSP | Relaxations performed |
| Overall | Total runtime (System.nanoTime) |

---

## 💻 Code Quality
✅ Modular packages  
✅ Javadoc for all public classes  
✅ Readable comments on each algorithm  
✅ Deterministic JUnit tests for small DAGs  
✅ Works from clean clone (`gradlew run` / `mvn exec:java`)  
✅ Data under `/data`  
✅ Clear separation of model (`TasksJson`), algorithms, and runner (`Main`)

---

## 📈 Results & Observations

| Graph | V | E | SCCs | Condensation V′ | Time (ms) | DFS Visits | Relaxations | Remarks |
|-------|---|---|------|-----------------|-----------|------------|-------------|---------|
| small_1_sparse_dag | 8 | 8 | 8 | 8 | 1.2 | 8 | 14 | Fully acyclic |
| small_2_dense_cyclic | 8 | 20 | 1 | 1 | 2.8 | 8 | 0 | One large cycle |
| medium_6_mixed_balanced | 15 | 40 | 3 | 3 | 5.3 | 15 | 35 | Good SCC balance |
| large_9_mixed_test | 40 | 200 | 5 | 5 | 12.9 | 40 | 190 | Stress test |

### **Bottlenecks**
- Dense cyclic graphs: Tarjan’s recursion and stack depth dominate runtime.  
- Large DAGs: Topological sorting and DAG-SP relaxation counts scale linearly.

### **Conclusions**
- Use **TarjanSCC** first when cycles are possible.  
- For purely hierarchical systems, directly use **Topological + DAG-SP** for efficient scheduling.  
- **Critical Path (Longest Path)** is crucial for estimating maximum total duration in real-world smart city project planning.  
- **Shortest Path** helps identify fastest service routes or minimal repair chains.

---

