// Time:  O(S * (W*L)) where S is the length of s, W is number of words in word dict, and L is max word length in word dict
// Space: O(S)

class Solution {
    public boolean wordBreak(String s, List<String> wordDict) {
        int n = s.length();
        boolean[] dp = new boolean[n + 1];
        dp[n] = true;

        for (int i = n - 1; i >= 0; i--) {
            boolean breakable = false;
            for (String word : wordDict) {
                if (s.startsWith(word, i)) {
                    breakable |= dp[i + word.length()];
                }

                if (breakable) break;
            }
            dp[i] = breakable;
        }

        return dp[0];
    }
}
