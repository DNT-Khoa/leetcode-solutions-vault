# Prim's Algorithm (Minimum Spanning Tree)

A **minimum spanning tree (MST)** of a connected, undirected, weighted graph is a set of edges that:

1. connects **every** node,
2. has **no cycle**, so it's a tree: N nodes, N - 1 edges, and
3. has the **smallest total weight** of all trees that meet 1 and 2.

Picture cities and the cost of laying cable between pairs of them. The MST is the cheapest cable network that still connects every city.

**Prim's algorithm** builds one in a single sentence: **start at any node, then repeatedly add the cheapest edge that reaches a node not yet in the tree.**

## Contents

- [Walkthrough](#walkthrough)
- [Why the cheapest edge is safe (the cut property)](#why-the-cheapest-edge-is-safe-the-cut-property)
- [Three wrong mental models](#three-wrong-mental-models)
- [Heap version (lazy)](#heap-version-lazy)
- [Array version (eager, for dense graphs)](#array-version-eager-for-dense-graphs)
- [From the heap version to the array version](#from-the-heap-version-to-the-array-version)
- [Details that trip people up](#details-that-trip-people-up)
- [Prim's vs Dijkstra](#prims-vs-dijkstra)
- [Prim's vs Kruskal's](#prims-vs-kruskals)
- [Cost summary](#cost-summary)
- [Pitfalls checklist](#pitfalls-checklist)
- [Problems for further practice](#problems-for-further-practice)

## Walkthrough

```
      2
  A ----- B
  |     / |
 3|   1/  |4
  |   /   |
  C ----- D
      5
```

Start at A:

| Round | Edges from the tree to a new node | Pick | Tree |
|---|---|---|---|
| 1 | A-B (2), A-C (3) | A-B (2) | A, B |
| 2 | A-C (3), B-C (1), B-D (4) | B-C (1) | A, B, C |
| 3 | B-D (4), C-D (5) | B-D (4) | A, B, C, D |

In round 3, A-C is no longer a candidate, because both A and C are already in the tree. The MST is A-B, B-C, B-D, for a **total of 7**.

### The starting node doesn't change the total

Start at D instead:

| Round | Edges from the tree to a new node | Pick | Tree |
|---|---|---|---|
| 1 | B-D (4), C-D (5) | B-D (4) | D, B |
| 2 | A-B (2), B-C (1), C-D (5) | B-C (1) | D, B, C |
| 3 | A-B (2), A-C (3) | A-B (2) | D, B, C, A |

You get the same three edges in a different order, and the same total of **7**. The minimum total belongs to the graph, not to the search. When edges are tied in weight, different starting nodes can pick **different trees**, but those trees always have the same total. That's why it's fine to start at node 0.

## Why the cheapest edge is safe (the cut property)

At any moment, split the nodes into **"in the tree"** and **"not yet."** The edges that cross between the two groups are the candidates. The claim is that **the cheapest crossing edge is always part of some MST.**

Here's the argument, using round 1 of the walkthrough. The tree is {A}, the crossing edges are A-B (2) and A-C (3), and Prim's picks A-B.

**Assume a tree avoids A-B.** It still has to reach A, so it uses A-C:

```
T = { A-C (3), B-C (1), B-D (4) }     total = 8
```

**1. Add A-B, and you get a cycle.** T already connects A and B through A-C-B. Adding A-B gives a second route, so there's now a cycle A - B - C - A.

**2. The cycle crosses the boundary twice.** It leaves {A} through A-B. A cycle ends where it started, so it has to come **back** through another crossing edge, which here is A-C. Any cycle that goes out across the boundary has to cross back.

**3. Remove that other crossing edge.** Deleting one edge of a cycle keeps everything connected, so this is still a spanning tree:

```
T' = { A-B (2), B-C (1), B-D (4) }    total = 7  (= 8 - 3 + 2)
```

You took out one crossing edge and put in a cheaper (or equally cheap) one. The edge count is the same, it's still a tree, and the total didn't go up. So:

- **If the total went down,** the tree that avoided A-B wasn't minimum after all.
- **If the total stayed the same** (a tie), you have another MST, and it does use A-B.

Either way, some MST uses the cheapest crossing edge. Prim's makes that exact choice every round, so after N - 1 choices it has built an MST.

## Three wrong mental models

### 1. "Taking A-C means paying for another edge to get to B"

That's **shortest-path** thinking. An MST doesn't care how expensive the route between two nodes is, only about the **total weight of the edges**:

```
  A --2-- B
   \     /
    3   2
     \ /
      C
```

The MST is A-B + B-C = **4**. The route from A to C inside the MST costs 4, but the direct edge A-C costs only 3. A-C still isn't in the MST, because using it would mean replacing an edge of weight 2 with one of weight 3. The argument is always a **one-for-one swap** of edges, never a comparison of paths. Every spanning tree has exactly N - 1 edges, so you're only ever choosing *which* N - 1.

### 2. "Just take the N - 1 smallest edges"

```
  A --1-- B
   \     /
    1   1
     \ /
      C ----10---- D
```

The three smallest edges, A-B, B-C, and A-C, form a **cycle** and leave D disconnected. The edges have to form a **tree**. Prim's ensures that by only considering edges that reach a **new** node. Kruskal's ensures it by skipping any edge whose `union` fails.

### 3. "Each round, take the cheapest edge out of the node just added"

That's not Prim's. Each round takes the cheapest edge out of **the whole tree**:

```
P0 = (0, 0)    P1 = (1, 0)    P2 = (0, 5)
dist(P0, P1) = 1,  dist(P0, P2) = 5,  dist(P1, P2) = 6
```

After P0 and P1 join, the right edge to P2 is **P0-P2 (5)**, which starts at an *older* node. Looking only at P1's edges would pick P1-P2 (6), giving a total of 7 instead of 6.

## Heap version (lazy)

On an adjacency list, where `adj.get(u)` holds `{neighbor, weight}` pairs and every edge is added **both ways**:

```java
int prim(int n, List<List<int[]>> adj) {
    boolean[] inTree = new boolean[n];
    PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));  // {edgeWeight, node}
    pq.offer(new int[]{0, 0});            // start at node 0; joining costs nothing
    int total = 0, added = 0;

    while (!pq.isEmpty() && added < n) {
        int[] cur = pq.poll();
        int w = cur[0], u = cur[1];
        if (inTree[u]) continue;          // already in the tree: stale entry
        inTree[u] = true;                 // u joins through an edge of weight w
        total += w;
        added++;

        for (int[] e : adj.get(u)) {
            if (!inTree[e[0]]) pq.offer(new int[]{e[1], e[0]});   // push the EDGE weight
        }
    }
    return added == n ? total : -1;       // -1: the graph isn't connected
}
```

- **Mark a node as in the tree when it's popped, not when it's pushed.** Setting `inTree[0] = true` before the loop makes the very first pop look stale, so nothing is ever processed and the result is 0.
- `added < n` stops the loop once everyone is in, instead of popping through leftover stale entries.
- A node can be in the heap many times, once for each tree node that joined before it. Only the cheapest copy gets used.

**Time:** O(E log E) = O(E log V). **Space:** O(V + E), and the heap alone can hold up to E entries.

## Array version (eager, for dense graphs)

When every node connects to (almost) every other node, drop the heap. Keep one number per node:

```
minDist[v] = the cheapest edge from ANY node in the tree to v   (∞ if none yet)
```

Here it is for 1584. Min Cost to Connect All Points, where the nodes are point indices and edge weights are Manhattan distances computed on the spot:

```java
public int minCostConnectPoints(int[][] points) {
    int n = points.length;
    boolean[] inTree = new boolean[n];
    int[] minDist = new int[n];
    Arrays.fill(minDist, Integer.MAX_VALUE);
    minDist[0] = 0;                               // point 0 joins first, for free
    int cost = 0;

    for (int i = 0; i < n; i++) {                 // n rounds: one point joins per round
        // 1. scan: the point outside the tree with the cheapest edge into it
        int u = -1;
        for (int v = 0; v < n; v++) {
            if (!inTree[v] && (u == -1 || minDist[v] < minDist[u])) u = v;
        }

        // 2. add it
        inTree[u] = true;
        cost += minDist[u];

        // 3. update: u may offer a cheaper edge to the points still outside
        for (int v = 0; v < n; v++) {
            if (inTree[v]) continue;
            int d = Math.abs(points[u][0] - points[v][0]) + Math.abs(points[u][1] - points[v][1]);
            minDist[v] = Math.min(minDist[v], d);  // keep the MIN, never overwrite
        }
    }
    return cost;
}
```

**Time:** O(V²): V rounds × (V for the scan + V for the update). **Space:** O(V).

### Reading the scan

```java
int u = -1;    // the best point found so far; -1 means none found yet
for (int v = 0; v < n; v++) {
    if (!inTree[v] && (u == -1 || minDist[v] < minDist[u])) u = v;
}
```

This is an ordinary "find the minimum" loop that skips points already in the tree. `u == -1` lets the first point that passes the filter win by default, since there's nothing to compare it with yet. Without that check, the code would read `minDist[-1]`. An equivalent, plainer version keeps a `best` value starting at `Integer.MAX_VALUE` and uses `continue` for points already in the tree.

```
v:         0    1    2    3    4
inTree:    ✓    ✓    .    .    .
minDist:   -    -    7    3    5          →  u = 3
```

### Trace

On the walkthrough graph (there's no A-D edge):

| Round | minDist before (A, B, C, D) | Pick | cost | Update from the picked node |
|---|---|---|---|---|
| 1 | **0**, ∞, ∞, ∞ | A | 0 | B: ∞ → 2, C: ∞ → 3 |
| 2 | ✓, **2**, 3, ∞ | B | 2 | C: 3 → **1**, D: ∞ → 4 |
| 3 | ✓, ✓, **1**, 4 | C | 3 | D stays 4 (C-D is 5) |
| 4 | ✓, ✓, ✓, **4** | D | 7 | |

In round 2, a heap would now hold both (3, C) and (1, C). The array just **overwrites the value with the smaller one**, because only the cheapest edge into C can ever be chosen.

## From the heap version to the array version

Change two lines of the heap version:

| Heap version | Array version | Why |
|---|---|---|
| `pq.offer(new int[]{weight, idx})` | `minDist[idx] = Math.min(minDist[idx], weight)` | only the cheapest copy of each node is ever used, so keep just that one |
| `pq.poll()` | scan for the smallest `minDist` outside the tree | there's no heap, so look at every node |

The scan is O(V) compared with O(log V) for `poll()`. That sounds worse, but compare **one whole round**:

| One round | Heap | Array |
|---|---|---|
| Find the cheapest node | `poll()`, plus extra rounds spent on stale pops | O(V) scan |
| Process its neighbors (all V of them in a complete graph) | V pushes × O(log V) = **O(V log V)** | V comparisons = **O(V)** |
| **Round total** | O(V log V) | O(V) |

The expensive part was never the `poll()`. It was the V pushes. In a dense graph, each round touches all V neighbors anyway, so one more O(V) pass to find the minimum costs nothing extra. In a **sparse** graph, a node has only a few neighbors, so the O(V) scan becomes the most expensive part of each round, and the heap wins.

This is the same trade as lazy vs eager Dijkstra. See [Dijkstra](Dijkstra.md#dense-graphs-the-ov²-array-version).

## Details that trip people up

### `min`, not overwrite

```java
minDist[v] = d;                           // ❌ remembers only the newest tree node
minDist[v] = Math.min(minDist[v], d);     // ✅ remembers the best of ALL tree nodes
```

With `min`, this stays true after every round:

```
minDist[v] = the smallest of dist(t, v) over every node t in the tree
```

Each tree node does its comparison **once, at the moment it joins**, and its best value stays in `minDist`. That's why each round only needs distances from the node that just joined: every older node has already done its part. If you overwrite instead, you throw away what the older nodes found, which is wrong model #3 from above (P0/P1/P2 returns 7 instead of 6).

### n rounds, not n - 1

The loop adds **nodes**, not edges. In round 1, the scan picks the start node (because `minDist[0] = 0`) and adds 0 to the cost. Rounds 2 to n add the other n - 1 nodes, each through one real edge.

```
n rounds = 1 free round (the start node) + (n - 1) real edges
```

An n - 1 loop also works if you add the start node by hand before the loop: mark it as in the tree and fill `minDist` from it. Writing it as n rounds means the start node goes through the same scan as every other node.

### `cost +=` belongs inside the loop

Each round adds one node through one edge, and `minDist[u]` is that edge's weight. Adding once after the loop would count only the last edge. Read `minDist[u]` **before** the update loop; that's clearest, even though the update skips nodes already in the tree anyway.

### Nodes are indices

When the input is coordinates, as in 1584, use each point's **index** as its node ID. `inTree[i]` and `minDist[i]` refer to `points[i]`. The coordinates only matter when you compute an edge weight. Duplicate coordinates still get separate indices, so you never need `"x,y"` string keys.

### Don't build the edge list for a complete graph

With n = 1000 points there are about 500,000 edges, or about a million `int[]` entries once each is added both ways. You already know every node's neighbors (everyone else), so compute distances when you need them, the same way Word Ladder generates neighbors instead of storing them.

## Prim's vs Dijkstra

The heap code is almost identical. The difference is **what you push**:

| | Dijkstra | Prim's |
|---|---|---|
| Heap priority | total distance from the source: `d + w` | **just the edge weight**: `w` |
| What a pop means | that node's shortest distance is final | that node joins the tree through that edge |
| Result | a distance to every node | one total weight for the tree |
| Graph | directed or undirected | **undirected only** |

Dijkstra cares about the whole path from the source. Prim's only cares about the one edge it's adding. The "MST" of a directed graph is a different problem (minimum spanning arborescence, Chu-Liu/Edmonds), and it doesn't come up on LeetCode.

## Prim's vs Kruskal's

| | Prim's | Kruskal's |
|---|---|---|
| How it grows | one tree, outward from a node | many pieces that merge together |
| Each step | cheapest edge out of the tree | cheapest edge left overall; skip it if `union` fails |
| Data structure | heap, or an array for dense graphs | sort + [union-find](Union_Find.md) |
| Time | O(E log V), or O(V²) dense | O(E log E) for the sort |
| Best for | dense graphs; edges you can compute on the fly | sparse graphs; an edge list given as input |

Both rely on the cut property. For 1584, Kruskal's has to build and sort all about n²/2 edges, which is O(n² log n) time and O(n²) space, so array Prim's is the better fit.

## Cost summary

| Version | Time | Extra space |
|---|---|---|
| Heap, adjacency list | O(E log V) | O(V + E) |
| Heap, complete graph (1584, distances on the fly) | O(n² log n) | O(n²) for the heap |
| Array, complete graph (1584) | **O(n²)** | **O(n)** |
| Kruskal's | O(E log E) | O(V + E) |

Which version is faster depends on E:

| Graph | E | Heap O(E log V) | Array O(V²) | Better |
|---|---|---|---|---|
| Sparse (road map) | ≈ V | O(V log V) | O(V²) | heap |
| Dense (1584) | ≈ V² | O(V² log V) | O(V²) | array |

### Isn't E log V always faster than V²?

No. E log V only **looks** smaller because it hides E. The two formulas use different variables, so you can't compare them until you know how E relates to V. E ranges from about V (sparse) to about V² (dense, every pair connected).

**Plugging in V = 1000.** First, where the 10 comes from: log V means log base 2, the number of times you double 1 to reach V.

```
2^10 = 1024 ≈ 1000   →   log₂(1000) ≈ 10
```

That's about how many levels a heap of 1000 items has, so each push or pop costs about 10 steps.

**Sparse graph** (E ≈ V = 1,000 edges):

```
heap:   E × log V  =  1,000 edges × ~10 steps        ≈     10,000
array:  V × V      =  1,000 rounds × 1,000 scanned  =  1,000,000
```

The array does V rounds and scans all V nodes in every round, even when each node has only one or two real edges, so most of that scanning is wasted. The heap only does work for edges that actually exist.

**Dense graph** (E ≈ V² = 1,000,000 edges):

```
heap:   E × log V  =  1,000,000 edges × ~10 steps   ≈  10,000,000
array:  V × V      =  1,000 rounds × 1,000 scanned  =   1,000,000
```

A complete undirected graph has exactly V(V - 1)/2, about 500,000 edges. Big-O ignores the ½, so it's rounded to 1,000,000 here. The array number **didn't change**: it's always V × V, however many edges there are.

| | Heap: E × log V | Array: V × V | Winner |
|---|---|---|---|
| Sparse (E ≈ 1,000) | ≈ 10,000 | 1,000,000 | heap, about 100× less |
| Dense (E ≈ 1,000,000) | ≈ 10,000,000 | 1,000,000 | array, about 10× less |

The heap's cost **grows with the number of edges**. The array's cost **stays fixed at V²**. So once there are enough edges, the array comes out ahead. Roughly, the crossover is at E ≈ V² / log V:

- **Heap**: you're given an edge list, or an adjacency list with a modest number of edges.
- **Array**: every node connects to every other node, or nearly so.

These are rough counts, since Big-O ignores constants. Read them as "about how much work," not exact step counts. What matters is the size of the gap.

## Pitfalls checklist

- [ ] The graph is **undirected**: add every edge both ways.
- [ ] Heap: push the **edge weight**, not `distance so far + weight` (that's Dijkstra).
- [ ] Heap: mark a node as in the tree when it's **popped**, not before the loop. Pre-marking the start node returns 0.
- [ ] Heap: skip stale entries (`if (inTree[u]) continue`).
- [ ] Array: update with **`Math.min`**, never overwrite.
- [ ] Array: loop **n** rounds when the start node is chosen by the scan.
- [ ] Array: `u == -1` (or a `best = MAX_VALUE`) guards the first comparison.
- [ ] `cost +=` goes **inside** the loop, once per round.
- [ ] Size arrays with `points.length` / `n`, not a hard-coded maximum.
- [ ] Disconnected graph: check that all n nodes joined, or there's no spanning tree.
- [ ] Complete graph: compute edge weights when needed instead of building an edge list.

## Problems for further practice

Solved in this repo: [1584. Min Cost to Connect All Points](../../min-cost-to-connect-all-points/notes.md) (heap version first, then the array version).

| Problem | Difficulty | What it adds |
|---|---|---|
| [1135. Connecting Cities With Minimum Cost](https://leetcode.com/problems/connecting-cities-with-minimum-cost/) | Medium (Premium) | plain MST on an edge list; return -1 when the graph is disconnected |
| [1168. Optimize Water Distribution in a Village](https://leetcode.com/problems/optimize-water-distribution-in-a-village/) | Hard (Premium) | add a virtual node 0 whose edge weights are the well costs |
| [1489. Find Critical and Pseudo-Critical Edges in Minimum Spanning Tree](https://leetcode.com/problems/find-critical-and-pseudo-critical-edges-in-minimum-spanning-tree/) | Hard | rerun Kruskal's with an edge forced in or left out |
| [1631. Path With Minimum Effort](https://leetcode.com/problems/path-with-minimum-effort/) | Medium | minimax path; can be solved Kruskal-style, adding edges in order of weight |
| [778. Swim in Rising Water](https://leetcode.com/problems/swim-in-rising-water/) | Hard | minimax path on a grid; same "add in order of weight until connected" idea |

Related docs: [Dijkstra](Dijkstra.md), [Union-Find](Union_Find.md), [Heap & PriorityQueue](Heap_PriorityQueue.md).
