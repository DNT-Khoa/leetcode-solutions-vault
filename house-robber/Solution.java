// Time:  O(N) where N is nums length
// Space: O(1)

class Solution {
    public int rob(int[] nums) {

        // [1, 2, 3, 1]
        // - house 0: 1
        // - house 1: 2
        // - house 2: Math.max(3 + dp[2 - 2], dp[1]) = Math.max(3 + 1, 2) = 4
        // - house 3: Math.max(1 + dp[3 - 2], dp[3 - 1]) = Math.max(1 + 2, 4) = 4
        int n = nums.length;
        int prev0 = 0, prev1 = 0;
        for (int i = 0; i < n; i++) {
            int temp = prev1;
            prev1 = Math.max(nums[i] + prev0, prev1);
            prev0 = temp;
        }

        return prev1;
    }
}
