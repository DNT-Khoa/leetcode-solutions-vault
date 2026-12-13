// Time:  O(N)
// Space: O(1)

class Solution {
    public int maxProduct(int[] nums) {
        int min = nums[0], max = nums[0];
        int res = max;
        for (int i = 1; i < nums.length; i++) {
            int resA = nums[i] * min;
            int resB = nums[i] * max; 
            min = Math.min(nums[i], Math.min(resA, resB));
            max = Math.max(nums[i], Math.max(resA, resB));
            res = Math.max(res, max);
        }
        return res;
    }
}
