// Time:  O(K* (N + E)) where K is k, E is flights length and N is N
// Space: O(N) 

import java.util.Arrays;

class Solution {
    public int findCheapestPrice(int n, int[][] flights, int src, int dst, int k) {
        int[] prices = new int[n];
        Arrays.fill(prices, Integer.MAX_VALUE);
        prices[src] = 0;

        int numOfRounds = k + 1;
        for (int i = 0; i < numOfRounds; i++) {
            int[] temp = prices.clone();
            for (int[] flight : flights) {
                int from = flight[0], to = flight[1], p = flight[2];
                if (prices[from] == Integer.MAX_VALUE) continue; 
                temp[to] = Math.min(temp[to], prices[from] + p);
            }
            prices = temp;
        }

        return prices[dst] == Integer.MAX_VALUE ? -1 : prices[dst];
    }
}
