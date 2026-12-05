// Time:  O(N) where N is the nums length
// Space: O(1)

class Solution {
    public int rob(int[] nums) {
        int n = nums.length;
        if (n == 1) return nums[0];

        return Math.max(robRange(nums, 1, n), robRange(nums, 0, n - 1));
    }

    private int robRange(int[] nums, int start, int end) {
        int prev0 = 0, prev1 = 0;
        for (int i = start; i < end; i++) {
            int temp = prev1;
            prev1 = Math.max(nums[i] + prev0, prev1);
            prev0 = temp;
        }

        return prev1;
    }
}
