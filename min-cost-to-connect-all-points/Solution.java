
import java.util.Comparator;
import java.util.PriorityQueue;

// Time:  O(N^2*log(N)) where N is the number points
// Space: O(N^2)

class Solution {

    public int minCostConnectPoints(int[][] points) {
        boolean[] inTree = new boolean[points.length];

        // [weight, index]
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(e -> e[0]));
        pq.offer(new int[]{0, 0});

        int cost = 0;
        while (!pq.isEmpty()) {
            int[] e = pq.poll();
            int w = e[0], i = e[1];

            if (inTree[i]) continue; // skip visited point
            inTree[i] = true;
            cost += w;

            int[] currentPoint = points[i];
            for (int idx = 0; idx < points.length; idx++) {
                if (inTree[idx]) continue;
                int[] neighborPoint = points[idx];
                int weight = Math.abs(neighborPoint[0] - currentPoint[0]) + Math.abs(neighborPoint[1] - currentPoint[1]);
                pq.offer(new int[]{weight, idx});
            }
        }

        return cost;
    }
}
