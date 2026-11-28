
import java.util.Arrays;

// Time:  O(N^2) where N is the number of points
// Space: O(N)

class Solution {

    public int minCostConnectPoints(int[][] points) {
        int n = points.length;
        boolean[] inTree = new boolean[n];

        int[] minDist = new int[n];
        Arrays.fill(minDist, Integer.MAX_VALUE);
        minDist[0] = 0;

        int cost = 0;
        for (int i = 0; i < n; i++) {
            int idxMinWeight = -1;
            for (int j = 0; j < n; j++) {
                if (!inTree[j] && (idxMinWeight == -1 || minDist[j] < minDist[idxMinWeight])) {
                    idxMinWeight = j;
                }
            }

            inTree[idxMinWeight] = true;
            int[] point = points[idxMinWeight];
            cost += minDist[idxMinWeight];

            for (int k = 0; k < n; k++) {
                if (inTree[k]) continue;
                int[] neighborPoint = points[k];
                minDist[k] = Math.min(minDist[k], Math.abs(neighborPoint[0] - point[0]) + Math.abs(neighborPoint[1] - point[1]));
            }
        }

        return cost;
    }
}
