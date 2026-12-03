# Bellman-Ford

**Bellman-Ford** finds the cheapest distance from one source to every other node in a weighted, directed graph. It doesn't pick nodes in any clever order. It just **tries every edge, over and over, in rounds**, lowering distances whenever an edge gives a cheaper way in.

That simple approach gives it two things Dijkstra doesn't have:

- It works with **negative edge weights**, and it can **detect negative cycles**.
- Round i means "**at most i edges**", so it directly handles problems with a limit on the number of edges, like "at most k stops."

**Short version:** use Dijkstra for plain cheapest paths with weights ≥ 0. Use Bellman-Ford when weights can be negative, or when the number of edges on the path is limited.

## Contents

- [The core idea](#the-core-idea)
- [Walkthrough](#walkthrough)
- [Classic Bellman-Ford](#classic-bellman-ford)
- [Detecting negative cycles](#detecting-negative-cycles)
- [Limited edges: at most k stops](#limited-edges-at-most-k-stops)
- [Why the copy matters](#why-the-copy-matters)
- [Reading old, writing new: the `temp[to]` trap](#reading-old-writing-new-the-tempto-trap)
- [Reusing edges and cycles](#reusing-edges-and-cycles)
- [Bellman-Ford is DP](#bellman-ford-is-dp)
- [Bellman-Ford vs Dijkstra](#bellman-ford-vs-dijkstra)
- [In the real world](#in-the-real-world)
- [Cost summary](#cost-summary)
- [Pitfalls checklist](#pitfalls-checklist)
- [Problems for further practice](#problems-for-further-practice)

## The core idea

Keep `dist[v]`, the cheapest known distance to `v`. Start with `dist[src] = 0` and everything else at infinity.

One **round** goes through every edge u → v with weight w and **relaxes** it:

```java
if (dist[u] != INF && dist[u] + w < dist[v]) dist[v] = dist[u] + w;
```

That's the same relaxation step as Dijkstra. The difference is only the order: Dijkstra relaxes the edges of the cheapest unfinished node first, while Bellman-Ford relaxes **all** edges, every round.

**The key fact:** after round i, `dist[v]` is at most the cheapest cost of any path to `v` that uses **at most i edges**. Each round extends the best paths by one more edge.

**How many rounds?** A cheapest path never needs to repeat a node (if there's no negative cycle), so it has at most **V − 1 edges**. After V − 1 rounds, every distance is final.

## Walkthrough

[787. Cheapest Flights Within K Stops](../../cheapest-flights-within-k-stops/notes.md), Example 1:

```
Edges:  0→1 $100,  1→2 $100,  2→0 $100,  1→3 $600,  2→3 $200
src = 0, dst = 3, k = 1 stop  →  at most 2 edges  →  2 rounds
```

Each round reads the **previous** round's row:

| | city 0 | city 1 | city 2 | city 3 | Edges that improved something |
|---|---|---|---|---|---|
| Start | 0 | ∞ | ∞ | ∞ | — |
| Round 1 | 0 | 100 | ∞ | ∞ | 0→1 |
| Round 2 | 0 | 100 | 200 | **700** | 1→2, 1→3 |
| (Round 3) | 0 | 100 | 200 | 400 | 2→3, only allowed if k = 2 |

With k = 1, stop after Round 2: the answer is **700**. The cheaper 400 route (0→1→2→3) needs 3 edges, so it only shows up in Round 3.

## Classic Bellman-Ford

No edge limit: run up to V − 1 rounds, and update `dist` **in place**.

```java
int[] dist = new int[n];
Arrays.fill(dist, Integer.MAX_VALUE);
dist[src] = 0;

for (int round = 0; round < n - 1; round++) {
    boolean changed = false;
    for (int[] e : edges) {
        int u = e[0], v = e[1], w = e[2];
        if (dist[u] == Integer.MAX_VALUE) continue;      // can't reach u yet
        if (dist[u] + w < dist[v]) {
            dist[v] = dist[u] + w;
            changed = true;
        }
    }
    if (!changed) break;                                 // nothing improved: all distances are final
}
```

- **In place is fine here.** Updating `dist` during a round can let one round chain several edges. That only makes distances correct sooner, and without an edge limit, sooner is fine.
- **Early exit:** if a whole round changes nothing, the next round won't either, so stop. On many graphs this finishes long before V − 1 rounds.
- **Edge list, not adjacency list:** each round just loops over all edges, so the input `int[][] edges` is already the right shape.

## Detecting negative cycles

A **negative cycle** is a loop whose weights add up to less than 0. Going around it again always lowers the cost, so there is no cheapest path: the cost goes down forever.

After V − 1 rounds, every real cheapest path is final. So run **one more round**: if any edge can still be relaxed, the only explanation is a negative cycle reachable from the source.

```java
for (int[] e : edges) {
    int u = e[0], v = e[1], w = e[2];
    if (dist[u] != Integer.MAX_VALUE && dist[u] + w < dist[v]) {
        return true;                                     // negative cycle
    }
}
return false;
```

Dijkstra can't do this. It finishes a node and never looks at it again, so a negative edge found later would just give a wrong answer, with no warning.

## Limited edges: at most k stops

When the path can use **at most m edges**, run exactly **m rounds**, and give each round a **fresh copy** to write into. For 787, k stops means k + 1 flights, so k + 1 rounds:

```java
int[] prices = new int[n];
Arrays.fill(prices, Integer.MAX_VALUE);
prices[src] = 0;

for (int round = 0; round < k + 1; round++) {
    int[] temp = prices.clone();                         // write into a copy
    for (int[] f : flights) {
        int from = f[0], to = f[1], p = f[2];
        if (prices[from] == Integer.MAX_VALUE) continue; // read from last round
        temp[to] = Math.min(temp[to], prices[from] + p);
    }
    prices = temp;
}

return prices[dst] == Integer.MAX_VALUE ? -1 : prices[dst];
```

The round limit **is** the stop limit. There's no separate counter to check.

## Why the copy matters

Without the copy, a single round can chain edges. Here's **Round 1** of the walkthrough, with the edges in the order given:

| Edge | In place | With the copy (reads the start-of-round row) |
|---|---|---|
| 0→1 | `dist[1]` = 0 + 100 = 100 | `temp[1]` = 100 |
| 1→2 | reads the **new** 100, so `dist[2]` = 200 | old `dist[1]` is ∞, so skip |
| 2→0 | 200 + 100 = 300, not better than 0 | old `dist[2]` is ∞, so skip |
| 1→3 | reads the new 100, so `dist[3]` = 700 | skip |
| 2→3 | reads the new 200, so `dist[3]` = **400** ❌ | skip |

In place, **one** round already found 0→1→2→3, a route with three edges. With k = 1 the answer would come out as 400 instead of 700. With the copy, Round 1 only adds paths of one edge, as it should.

| Version | Write to | Why |
|---|---|---|
| Classic (no edge limit) | `dist` itself | chaining only finds correct distances sooner |
| Edge-limited | a copy (`temp`) | each round must add **at most one** edge |

## Reading old, writing new: the `temp[to]` trap

With the copy, there are two arrays, and each one has a specific job:

```java
temp[to] = Math.min(temp[to], prices[from] + p);
//                  ^^^^^^^^  ^^^^^^^^^^^^
//                  compare to the best found THIS round
//                            read the departure price from LAST round
```

A bug that's easy to write is comparing to the old array:

```java
temp[to] = Math.min(prices[to], prices[from] + p);   // ❌
```

If **two edges arrive at the same city in the same round**, the second one compares against the old price and overwrites the first one's result, even when the first was cheaper. In 787 Example 2 (`0→1 $100, 1→2 $100, 0→2 $500`, k = 1), Round 2 does:

| Edge | `Math.min(prices[2], …)` ❌ | `Math.min(temp[2], …)` ✅ |
|---|---|---|
| 1→2 | min(500, 200) = 200 | min(500, 200) = 200 |
| 0→2 | min(**500**, 500) = 500, the 200 is lost | min(**200**, 500) = 200 |

Whether it fails depends on the **order of the edges**, so it can pass some tests and fail others.

- **Read** the departure price from `prices` (last round).
- **Compare and write** with `temp` (this round).

## Reusing edges and cycles

Every round goes through **every** edge again, including ones that already helped earlier. That's on purpose:

- If the departure price hasn't changed, the edge gives the same value again, and `min` keeps what's there. No harm, just repeated work.
- If the departure price **dropped** in the last round, the same edge now gives a cheaper price at its end. That's the reason for checking every edge every round.

Because `temp` starts as a copy of `prices`, a price never goes up from one round to the next. "At most i edges" includes "at most i − 1 edges."

A path could also go around a **cycle** and use an edge twice. With weights > 0, that only adds cost, so `min` never picks it. With negative weights, it can lower the cost. That's exactly the negative cycle case above. In the edge-limited version, the round limit stops it from going on forever, so the answer is still well defined.

## Bellman-Ford is DP

The rounds are dynamic programming over "number of edges used":

```
dp[i][v] = cheapest cost to reach v using at most i edges

dp[0][src] = 0,  dp[0][v] = ∞ for every other v
dp[i][v]   = min( dp[i-1][v],                           // don't use an i-th edge
                  min over edges u→v of dp[i-1][u] + w )  // or extend a path by edge u→v
```

`dp[i]` only depends on `dp[i-1]`, so you only keep two rows: `prices` is `dp[i-1]` and `temp` is `dp[i]`. Starting `temp` as a copy of `prices` is the `dp[i-1][v]` term.

The same pattern comes back often in DP problems: define the state, write each layer from the one before, and keep only two rows.

## Bellman-Ford vs Dijkstra

| | Dijkstra | Bellman-Ford |
|---|---|---|
| Order of relaxing | cheapest unfinished node first (priority queue) | every edge, every round |
| Negative weights | ❌ wrong answers | ✅ works |
| Negative cycles | can't detect | ✅ detects with one extra round |
| "At most k edges" | needs `(node, edges used)` states | ✅ run k rounds with a copy |
| Time | O(E log V) | O(V · E), or O(k · (V + E)) with a limit |
| Input it likes | adjacency list | plain edge list |

**Rule of thumb:**

| The problem asks for… | Reach for |
|---|---|
| The cheapest path, weights ≥ 0, no other limits | Dijkstra |
| The cheapest path **using at most k edges** | Bellman-Ford with k rounds and a copy |
| The cheapest path with **negative weights**, or "is there a negative cycle?" | Bellman-Ford |
| The fewest edges, all edges cost the same | BFS |

Dijkstra **can** be adapted to an edge limit by putting `(cost, node, edgesUsed)` in the priority queue. The plain "finished on first pop" rule doesn't work anymore, because a more expensive route that used fewer edges may be the only one still allowed to continue. The state has to include `edgesUsed`, and that's more to keep track of than k rounds of Bellman-Ford.

**SPFA** ("Shortest Path Faster Algorithm") is Bellman-Ford with a queue: only nodes whose distance just changed get their edges relaxed. It's often faster in practice, but its worst case is still O(V · E). It's worth knowing the name, but plain Bellman-Ford is fine for interviews.

## In the real world

- **Distance-vector routing**: the RIP routing protocol is Bellman-Ford spread across routers. Each router regularly sends its distance table to its neighbours, and each neighbour relaxes using it. It's simple, but it can converge slowly when a link fails (the "count to infinity" problem). Larger networks use link-state routing with Dijkstra instead (OSPF, IS-IS).
- **Currency arbitrage**: give each exchange rate r the weight −log(r). Multiplying rates becomes adding weights, so a loop of trades that makes money becomes a **negative cycle**, and Bellman-Ford finds it.
- **Constraint systems**: a set of rules like `x_j − x_i ≤ c` can be turned into a graph. A negative cycle means the rules contradict each other. Otherwise, Bellman-Ford distances are a valid solution. This shows up in scheduling and timing analysis.

## Cost summary

| Version | Time | Extra space |
|---|---|---|
| Classic, V − 1 rounds | O(V · E) | O(V) |
| Classic with early exit | O(V · E) worst case, often much less | O(V) |
| Negative cycle check | + O(E) for one extra round | — |
| Edge-limited, k rounds with a copy | O(k · (V + E)): each round copies V values and scans E edges | O(V): two arrays |
| SPFA | O(V · E) worst case | O(V) + queue |

## Pitfalls checklist

- [ ] **Skip unreachable departures**: check `dist[u] != INF` before computing `dist[u] + w`. `Integer.MAX_VALUE + w` wraps around to a negative number.
- [ ] **Number of rounds**: V − 1 for the classic version. For "at most k stops", it's **k + 1** rounds (k stops = k + 1 edges).
- [ ] **Edge-limited**: write into a **copy** each round, or one round can chain several edges.
- [ ] **Read from `prices`, compare and write with `temp`**: `Math.min(temp[to], prices[from] + p)`, not `Math.min(prices[to], ...)`.
- [ ] Classic version: in place is fine, and the early exit on "nothing changed" is a free speed-up.
- [ ] Negative cycle check: run **one more** round after V − 1. Any successful relaxation means a cycle.
- [ ] Large weights or many edges: consider `long` for distances.
- [ ] Return `-1` (or whatever the problem asks) if the target is still infinity.

## Problems for further practice

Solved in this repo: [787. Cheapest Flights Within K Stops](../../cheapest-flights-within-k-stops/notes.md) (k + 1 rounds with a copy).

| Problem | Difficulty | What it adds |
|---|---|---|
| [743. Network Delay Time](https://leetcode.com/problems/network-delay-time/) | Medium | already solved with [Dijkstra](Dijkstra.md); re-solve with classic Bellman-Ford and compare |
| [1334. Find the City With the Smallest Number of Neighbors at a Threshold Distance](https://leetcode.com/problems/find-the-city-with-the-smallest-number-of-neighbors-at-a-threshold-distance/) | Medium | distances from **every** city: Bellman-Ford from each, or Floyd-Warshall |
| [1928. Minimum Cost to Reach Destination in Time](https://leetcode.com/problems/minimum-cost-to-reach-destination-in-time/) | Hard | the same "limit on the path" idea, but the limit is total time instead of number of edges: DP over (time, city) |

Related docs: [Dijkstra](Dijkstra.md), [Graph BFS](Graph_BFS.md), [Minimax Path](Minimax_Path.md).
