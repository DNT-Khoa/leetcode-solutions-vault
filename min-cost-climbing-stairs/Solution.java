// Time:  O(N) where N is the number of stairs
// Space: O(1)

class Solution {
    public int minCostClimbingStairs(int[] cost) {
        int n = cost.length;
        int prev2 = cost[0];
        int prev1 = cost[1];
        for (int i = 2; i < n; i++) {
            int temp = prev1;
            prev1 = cost[i] + Math.min(prev1, prev2);
            prev2 = temp;
        }

        return Math.min(prev1, prev2);
    }
}
