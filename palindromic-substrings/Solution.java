// Time:  O(N^2)
// Space: O(1)

class Solution {
    public int countSubstrings(String s) {
        int n = s.length();
        int num = 0;

        // count odd size palindrome substrings
        for (int i = 0; i < n; i++) {
            num += expand(s, i, i);
        }

        // count even size palindrome substrings
        for (int left = 0; left < n - 1; left++) {
            int right = left + 1;
            num += expand(s, left, right);
        }

        return num;
    }

    private int expand(String s, int left, int right) {
        int num = 0;
        while (left >= 0 && right < s.length() && s.charAt(left) == s.charAt(right)) {
            num++;
            left--;
            right++;
        }

        return num;
    }
}
