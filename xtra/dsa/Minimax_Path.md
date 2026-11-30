# Minimax Path

In a **minimax path** problem, a path costs its **highest** cell or edge, not the sum. You want the path whose highest point is as **low** as possible: the minimum over all paths of the maximum along the path.

The everyday version: water is rising, and you can only swim through cells that are underwater. What's the lowest water level at which the start and the end are connected?

The flipped version, **maximin**, is the same idea in reverse: a path is as good as its **weakest** link, and you want the path whose weakest link is as **strong** as possible (for example, the highest minimum bandwidth).

## Contents

- [When to reach for it](#when-to-reach-for-it)
- [The water-rising picture](#the-water-rising-picture)
- [The flooded area](#the-flooded-area)
- [Approach 1: lowest cell first, one running level](#approach-1-lowest-cell-first-one-running-level)
- [Approach 2: Dijkstra with max](#approach-2-dijkstra-with-max)
- [Approach 3: binary search on the level + BFS](#approach-3-binary-search-on-the-level--bfs)
- [Approach 4: Union-Find, opening cells in order](#approach-4-union-find-opening-cells-in-order)
- [Costs on edges instead of cells (1631)](#costs-on-edges-instead-of-cells-1631)
- [Which one to use](#which-one-to-use)
- [Cost summary](#cost-summary)
- [Pitfalls checklist](#pitfalls-checklist)
- [Problems for further practice](#problems-for-further-practice)

## When to reach for it

- The question asks for the **smallest possible maximum** (or **largest possible minimum**) along a path.
- Words like: "minimum effort", "earliest time you can reach", "the water level", "the weakest link", "minimum of the maximum".
- The cost of a route is decided by **one bad step**, not by adding up all the steps.

If the cost is a sum, it's plain [Dijkstra](Dijkstra.md).

## The water-rising picture

[778. Swim in Rising Water](https://leetcode.com/problems/swim-in-rising-water/): at time `t`, every cell with height ≤ `t` is underwater, and swimming between underwater cells is instant. Find the earliest `t` at which you can get from the top-left to the bottom-right.

```
0 3 8
1 7 4
2 6 5
```

Raise the water one step at a time. **■** marks the cells you can reach from the start, swimming only through underwater cells:

```
t = 0        t = 1        t = 2        t = 3
■ · ·        ■ · ·        ■ · ·        ■ ■ ·
· · ·        ■ · ·        ■ · ·        ■ · ·
· · ·        · · ·        ■ · ·        ■ · ·
```

```
t = 4, t = 5         t = 6
■ ■ ·                ■ ■ ·
■ · ·                ■ · ■
■ · ·                ■ ■ ■   ← the end is reached
```

- At `t = 4` and `t = 5`, cells `4` and `5` are underwater, but you can't get to them: they're walled in by `6`, `7` and `8`.
- At `t = 6`, the `6` floods, and you can swim `2 → 6 → 5`.

**The answer is 6.** For any single path, the time you need is its highest cell. The answer is the smallest of those over all paths: `0 → 1 → 2 → 6 → 5` has highest cell 6, and every other path crosses a 7 or an 8.

## The flooded area

Raising the water one step at a time is correct but slow. The faster idea: the reachable area only grows when **the lowest cell touching it** floods. Every level in between changes nothing (from `t = 3` to `t = 5` above, nothing happened, because the lowest cell touching the area was 6).

So jump straight to it: **always add the lowest cell touching your area, and remember the highest one you've added.**

**"The area"** is the set of cells added so far. Two things are always true about it:

1. **It's connected.** A cell only becomes a candidate when one of its neighbors is in the area, so every new cell attaches to the area.
2. **It's all underwater at the current level.** The level is the highest cell added so far, so every cell in the area is at or below it.

Together: at the current level, you can swim from any cell of the area to any other. So when the next cell added isn't next to the previous one (above, `3` is added right after `2`), that's fine: you enter `3` from `0`, its neighbor that's already in the area.

The order cells are added is **the order they flood and join the area**. It's not the route a swimmer takes. The algorithm never needs the route, only the level at the moment the end cell joins.

**Why the level never goes higher than it must:** when the level rises to `L`, it's because `L` was the lowest cell touching the area. Any route from the start to a cell outside the area has to leave the area through one of those touching cells, and they're all ≥ `L`. So no route can avoid reaching `L`.

## Approach 1: lowest cell first, one running level

The code is exactly the flooded-area idea. The queue holds cells sorted by **their own height**, and one variable holds the level. Your [778 solution](../../swim-in-rising-water/Solution.java):

```java
public int swimInWater(int[][] grid) {
    int n = grid.length;
    PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(c -> grid[c[0]][c[1]]));
    boolean[][] visited = new boolean[n][n];

    visited[0][0] = true;
    pq.offer(new int[]{0, 0});
    int level = 0;

    while (!pq.isEmpty()) {
        int[] cell = pq.poll();                                   // lowest cell touching the area
        level = Math.max(level, grid[cell[0]][cell[1]]);          // highest cell added so far
        if (cell[0] == n - 1 && cell[1] == n - 1) return level;

        for (int[] d : DIRECTIONS) {
            int r = cell[0] + d[0], c = cell[1] + d[1];
            if (r < 0 || r == n || c < 0 || c == n || visited[r][c]) continue;
            visited[r][c] = true;                                 // mark on add, like BFS
            pq.offer(new int[]{r, c});
        }
    }
    return level;                                                 // not reached: the grid is connected
}
```

Trace on the grid above:

| Poll (height) | `level` |
|---|---|
| 0 | 0 |
| 1 | 1 |
| 2 | 2 |
| 3 | 3 |
| 6 | **6** |
| 5, the end | max(6, 5) = **6**, return |

- A cell's height never changes, so each cell is added **once**. Mark it visited when you add it, as in BFS. There are no stale entries.
- The queue can poll a cell lower than the current level (here, `5` after `6`). That's harmless: `max` keeps the level where it is.
- This is **Prim's algorithm** growing from the start, stopped when the end joins. See [Prim's MST](Prim_MST.md).

## Approach 2: Dijkstra with max

Store the level **needed to reach** each cell inside its queue entry, and use `max` where Dijkstra uses `+`:

```java
int nd = Math.max(d, grid[nr][nc]);   // instead of d + w
```

The entry is `{level needed to reach this cell, row, col}`. It's the cost to **get there**, not the cell's own height: in the grid above, cell `5` is reached with level 6, because the only way in crosses the `6`. Full code and why Dijkstra allows `max` are in [Dijkstra: other path costs](Dijkstra.md#other-path-costs-max-instead-of-sum).

It gives the same answer as approach 1 with the same complexity. Approach 1 keeps one running level; approach 2 keeps a level per entry, which is the form that carries over to every other Dijkstra problem.

## Approach 3: binary search on the level + BFS

The question "can you get from start to end at level `t`?" is easy (BFS through cells ≤ `t`), and once it's yes, it stays yes for every higher `t`. So binary search for the smallest `t` that works:

```java
public int swimInWater(int[][] grid) {
    int n = grid.length;
    int lo = grid[0][0], hi = n * n - 1;          // heights are 0 .. n²-1
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;
        if (canReach(grid, mid)) hi = mid;
        else lo = mid + 1;
    }
    return lo;
}

private boolean canReach(int[][] grid, int t) {
    int n = grid.length;
    boolean[][] seen = new boolean[n][n];
    Deque<int[]> queue = new ArrayDeque<>();
    queue.offer(new int[]{0, 0});
    seen[0][0] = true;
    while (!queue.isEmpty()) {
        int[] cell = queue.poll();
        if (cell[0] == n - 1 && cell[1] == n - 1) return true;
        for (int[] d : DIRECTIONS) {
            int r = cell[0] + d[0], c = cell[1] + d[1];
            if (r < 0 || r == n || c < 0 || c == n || seen[r][c] || grid[r][c] > t) continue;
            seen[r][c] = true;
            queue.offer(new int[]{r, c});
        }
    }
    return false;
}
```

- Start `lo` at `grid[0][0]`: you can't even stand on the start before then.
- Each check is O(n²), and there are O(log n²) = O(log n) checks.
- See [Binary Search Boundary](Binary_Search_Boundary.md) for the "smallest value that works" template.

## Approach 4: Union-Find, opening cells in order

Flood the **whole grid** in order of height, not only the part connected to the start. Each time a cell floods, join it with its flooded neighbors. Stop when the start and the end are in the same group.

```java
public int swimInWater(int[][] grid) {
    int n = grid.length;
    int[][] cellAt = new int[n * n][];                 // cellAt[h] = {row, col} of height h
    for (int r = 0; r < n; r++)
        for (int c = 0; c < n; c++)
            cellAt[grid[r][c]] = new int[]{r, c};

    UnionFind uf = new UnionFind(n * n);               // id = r * n + c
    for (int h = 0; h < n * n; h++) {
        int r = cellAt[h][0], c = cellAt[h][1];
        for (int[] d : DIRECTIONS) {
            int nr = r + d[0], nc = c + d[1];
            if (nr < 0 || nr == n || nc < 0 || nc == n || grid[nr][nc] > h) continue;
            uf.union(r * n + c, nr * n + nc);          // neighbor already flooded
        }
        if (uf.find(0) == uf.find(n * n - 1)) return h;
    }
    return -1;
}
```

- 778's heights are a permutation of `0 .. n² - 1`, so "sort by height" is just indexing by height. In general, sort the cells.
- This is **Kruskal's** idea: add the cheapest pieces first until the two ends connect. See [Union-Find](Union_Find.md).

## Costs on edges instead of cells (1631)

In [1631. Path With Minimum Effort](https://leetcode.com/problems/path-with-minimum-effort/), the cost of a step is the **height difference** between two cells, so the cost is on the **edge**, not the cell. The path's effort is its largest step.

All four approaches still work, with "cell height" replaced by "step cost":

- **Approach 1:** the queue holds `{step cost, cell}` for each step out of the area, sorted by the step cost. Keep the running max of polled step costs. A cell can now be offered several times with different step costs, so mark visited on **poll** and skip already-visited cells.
- **Approach 2:** `nd = Math.max(d, Math.abs(h[r][c] - h[nr][nc]))`.
- **Approach 3:** BFS that only takes steps with difference ≤ `t`. Binary search `t` over 0 to the largest height.
- **Approach 4:** sort all **edges** by difference, union in that order until start and end connect.

## Which one to use

| Approach | Use when |
|---|---|
| 1. Lowest first + running level | the cost is on **cells**; simplest code |
| 2. Dijkstra with `max` | you think in Dijkstra terms, or the costs are on edges |
| 3. Binary search + BFS | the "can I make it at level `t`?" check is easy, or the cost isn't something a heap handles well |
| 4. Union-Find | you're adding things over time and asking "connected yet?" (also 1970) |

All four are O(n² log n) on an n × n grid. In an interview, approach 1 or 2 is the usual answer, and approach 3 is a good second one to mention.

## Cost summary

| Problem | Approach | Time | Space |
|---|---|---|---|
| 778. Swim in Rising Water | 1. lowest first + running level | O(n² log n) | O(n²) |
| 778 | 2. Dijkstra with `max` | O(n² log n) | O(n²) |
| 778 | 3. binary search + BFS | O(n² log n) | O(n²) |
| 778 | 4. Union-Find in height order | O(n² α(n²)) here (heights are 0..n²-1), O(n² log n) with a sort | O(n²) |
| 1631. Path With Minimum Effort (m × n) | any of the four | O(mn log(mn)) | O(mn) |

n² cells, each added to and polled from a queue of up to n² entries: log(n²) = 2 log n = O(log n).

## Pitfalls checklist

- [ ] The cost to **reach** a cell is the highest cell on the way, not the cell's own height (cell `5` reached at level 6).
- [ ] Include the **start** cell's height. You can't begin before `grid[0][0]` floods.
- [ ] Approach 1 with costs on cells: mark visited when you **add**; each cell enters once.
- [ ] Approach 1 with costs on edges (1631): mark visited when you **poll**; a cell can be offered several times.
- [ ] Polled cells don't form a route. The order is the order cells join the area.
- [ ] Return when the end is **polled** (or connected), not when it's first pushed.
- [ ] Binary search: once `t` works, every larger `t` works. Search for the **first** `t` that works.

## Problems for further practice

Solved in this repo: [778. Swim in Rising Water](../../swim-in-rising-water/notes.md) (approach 1).

| Problem | Difficulty | What it adds |
|---|---|---|
| [1631. Path With Minimum Effort](https://leetcode.com/problems/path-with-minimum-effort/) | Medium | the cost is on edges (height difference), not cells |
| [1102. Path With Maximum Minimum Value](https://leetcode.com/problems/path-with-maximum-minimum-value/) | Medium (Premium) | the flipped version: maximize the weakest cell, with a max-heap |
| [1970. Last Day Where You Can Still Cross](https://leetcode.com/problems/last-day-where-you-can-still-cross/) | Hard | cells close over time: binary search + BFS, or Union-Find in reverse |
| [2812. Find the Safest Path in a Grid](https://leetcode.com/problems/find-the-safest-path-in-a-grid/) | Medium | multi-source BFS to compute each cell's value, then maximin path |

Related docs: [Dijkstra](Dijkstra.md), [Prim's MST](Prim_MST.md), [Union-Find](Union_Find.md), [Binary Search Boundary](Binary_Search_Boundary.md), [Graph BFS](Graph_BFS.md).
