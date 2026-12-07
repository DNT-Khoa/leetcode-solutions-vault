// Time:  O(N)
// Space: O(1)

class Solution {
    public int numDecodings(String s) {
        int n = s.length();
        int next1 = 1;
        int next2 = 0;

        for (int i = n - 1; i >= 0; i--) {
            if (s.charAt(i) == '0') {
                next2 = next1;
                next1 = 0;
                continue;
            }

            int count = next1;
            if (i + 1 < s.length() && valid2Digit(s, i)) {
                count += next2;
            }
            next2 = next1;
            next1 = count;
        }

        return next1;
    }

    private boolean valid2Digit(String s, int i) {
        return (s.charAt(i) - '0') * 10 + (s.charAt(i + 1) - '0') <= 26;
    }

}
