# Alien Dictionary

**Difficulty:** Hard (Premium)  
**Link:** https://leetcode.com/problems/alien-dictionary/  
**Free versions:** https://neetcode.io/problems/foreign-dictionary, https://www.lintcode.com/problem/892

> LintCode 892 likely asks for the smallest valid order in normal dictionary order, not any valid order (confirm on the problem page). If so, use a `PriorityQueue` instead of a plain queue in Kahn's algorithm.

---

An alien language uses lowercase English letters, but in an order you don't know.

You're given a list of words from this language's dictionary, and the list is sorted in the alien alphabet's order. Work out the order of the letters and return it as a string containing every letter that appears in the words, each exactly once.

- If no order fits the words, return `""`.
- If more than one order fits, return any of them.

Words are compared the usual way: at the first position where two words differ, the word with the earlier letter comes first. If one word is a prefix of the other, the shorter word comes first.

Example 1:

```
Input:
 words = ["wrt","wrf","er","ett","rftt"]

Output:
 "wertf"
```

Example 2:

```
Input:
 words = ["z","x"]

Output:
 "zx"
```

Example 3:

```
Input:
 words = ["z","x","z"]

Output:
 ""

Explanation:
 The order would need z before x and x before z, which is impossible.
```

Example 4:

```
Input:
 words = ["abc","ab"]

Output:
 ""

Explanation:
 "ab" is a prefix of "abc", so it must come first in any order. The list isn't sorted.
```

Constraints:

- 1 <= words.length <= 100

- 1 <= words[i].length <= 100

- words[i] consists of only lowercase English letters.
