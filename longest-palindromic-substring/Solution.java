// Time:  O(N^2)
// Space: O(1)

class Solution {
    public String longestPalindrome(String s) {
        int n = s.length();

        // check possible odd size palindrome
        String result = "";
        for (int i = 0; i < n; i++) {
            int left = i, right = i;
            while (left >= 0 && right < n && s.charAt(left) == s.charAt(right)) {
                if (right - left + 1 > result.length()) result = s.substring(left, right + 1);
                left--;
                right++;
            }
        }

        // check possible even size palindrome
        for (int i = 0; i < n - 1; i++) {
            int left = i, right = left + 1;
            while (left >= 0 && right < n && s.charAt(left) == s.charAt(right)) {
                if (right - left + 1 > result.length()) result = s.substring(left, right + 1);
                left--;
                right++;
            }
        }

        return result;
    }

    
}
