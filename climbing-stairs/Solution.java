// Time:  O(N) where N is n or number of steps
// Space: O(1)

class Solution {
    public int climbStairs(int n) {
        int prev2 = 1;
        int prev1 = 1;
        for (int i = 2; i <= n; i++) {
            int temp = prev2;
            prev2 = prev1;
            prev1 = prev1 + temp;
        }
        return prev1;
    }
}
