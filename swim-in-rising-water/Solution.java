// Time:  O(N^2*log(N)) where N is the grid length
// Space: O(N^2)

import java.util.Comparator;
import java.util.PriorityQueue;

class Solution {
    public int swimInWater(int[][] grid) {
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        int n = grid.length;
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(c -> grid[c[0]][c[1]]));
        boolean[][] visited = new boolean[n][n];
        
        visited[0][0] = true;
        pq.offer(new int[]{0,0});
        int level = 0;
        while (!pq.isEmpty()) {
            int[] cell = pq.poll();
            level = Math.max(level, grid[cell[0]][cell[1]]);

            if (cell[0] == n - 1 && cell[1] == n - 1) return level;

            for (int[] direction : directions) {
                int nextRow = direction[0] + cell[0];
                int nextCol = direction[1] + cell[1];

                if (nextRow < 0 || nextRow == n || nextCol < 0 || nextCol == n) continue;
                if (visited[nextRow][nextCol]) continue;
                
                visited[nextRow][nextCol] = true;
                pq.offer(new int[]{nextRow, nextCol});
            }
        }

        return level;
    }
}
