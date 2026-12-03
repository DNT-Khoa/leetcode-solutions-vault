// Time:  O(C) where C is the total number of characters in words
// Space: O(1), at most 26 letters and 26^2 edges, regardless of the input

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

class Solution {

    public String alienOrder(String[] words) {
        Map<Character, Set<Character>> adjList = buildAdjacencyList(words);
        if (adjList == null) return "";

        // build indegree hashmap
        Map<Character, Integer> indegree = new HashMap<>();
        for (char c : adjList.keySet()) {
            indegree.put(c, 0);
        }
        
        for (Set<Character> neighbors : adjList.values()) {
            for (char neighbor : neighbors) {
                indegree.merge(neighbor, 1, Integer::sum);
            }
        }

        Deque<Character> queue = new ArrayDeque<>();
        for (char c : indegree.keySet()) {
            if (indegree.get(c) == 0) queue.offer(c);
        }

        StringBuilder result = new StringBuilder();
        while (!queue.isEmpty()) {
            char c = queue.poll();
            result.append(c);

            for (char neighbor : adjList.get(c)) {
                if (indegree.merge(neighbor, -1, Integer::sum) == 0) queue.offer(neighbor);
            }
        }

        if (result.length() != adjList.size()) return "";
        return result.toString();
    }

    private Map<Character, Set<Character>> buildAdjacencyList(String[] words) {
        Map<Character, Set<Character>> adjList = new HashMap<>(); // use set to avoid duplicate edge
        for (String word : words) {
            for (char c : word.toCharArray()) {
                adjList.putIfAbsent(c, new HashSet<>());
            }
        }

        for (int i = 0; i < words.length - 1; i++) {
            String wordA = words[i];
            String wordB = words[i + 1];
            int len = Math.min(wordA.length(), wordB.length());
            int p = 0;
            while (p < len && wordA.charAt(p) == wordB.charAt(p)) p++;

            if (p < len) {
                char charA = wordA.charAt(p);
                char charB = wordB.charAt(p);
                adjList.get(charA).add(charB);
            } else if (wordA.length() > wordB.length()) {
                return null; // invalid
            }
        }

        return adjList;
    }
}
