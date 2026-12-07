import java.util.*;

// Solutions shown in index.html for the three Tries 2 assignment problems, in Scaler's signatures.
// Run: java learn/tests/Tries2BankTest.java
public class Tries2BankTest {
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }

    // ===== Q1 Shortest Unique Prefix (problem 277)
    static class Node {
        Node[] next = new Node[26];
        int pass;                                          // how many words go through this node
    }
    public static String[] prefix(String[] A) {
        Node root = new Node();
        for (String w : A) {                               // insert every word, counting passes
            Node cur = root;
            for (char ch : w.toCharArray()) {
                int c = ch - 'a';
                if (cur.next[c] == null) cur.next[c] = new Node();
                cur = cur.next[c];
                cur.pass++;
            }
        }
        String[] ans = new String[A.length];
        for (int k = 0; k < A.length; k++) {
            String w = A[k];
            Node cur = root;
            int len = w.length();                          // fallback: the whole word
            for (int i = 0; i < w.length(); i++) {
                cur = cur.next[w.charAt(i) - 'a'];
                if (cur.pass == 1) { len = i + 1; break; } // only this word goes here: unique
            }
            ans[k] = w.substring(0, len);
        }
        return ans;
    }

    // ===== Q2 Contact Finder (problem 9384)
    public static int[] solve(int[] A, String[] B) {
        Node root = new Node();
        ArrayList<Integer> out = new ArrayList<>();
        for (int i = 0; i < A.length; i++) {
            String s = B[i];
            if (A[i] == 0) {                               // add contact
                Node cur = root;
                for (char ch : s.toCharArray()) {
                    int c = ch - 'a';
                    if (cur.next[c] == null) cur.next[c] = new Node();
                    cur = cur.next[c];
                    cur.pass++;
                }
            } else {                                       // count contacts starting with s
                Node cur = root;
                for (char ch : s.toCharArray()) {
                    cur = cur.next[ch - 'a'];
                    if (cur == null) break;
                }
                out.add(cur == null ? 0 : cur.pass);
            }
        }
        int[] res = new int[out.size()];
        for (int i = 0; i < res.length; i++) res[i] = out.get(i);
        return res;
    }

    // ===== Q3 Delete a Word from a Trie (problem 335406), Scaler's TrieNode has no counters
    static class TrieNode {
        TrieNode[] children = new TrieNode[26];
        boolean isEnd;
    }
    public static void deleteWord(TrieNode root, String word) {
        del(root, word, 0);                                // the root itself is never removed
    }
    // returns true when node is now useless, so its parent must unlink it
    static boolean del(TrieNode node, String w, int i) {
        if (i == w.length()) {
            if (!node.isEnd) return false;                 // word not stored: change nothing
            node.isEnd = false;
        } else {
            int c = w.charAt(i) - 'a';
            TrieNode child = node.children[c];
            if (child == null || !del(child, w, i + 1)) return false;
            node.children[c] = null;                       // child became useless: unlink it
        }
        if (node.isEnd) return false;                      // another word ends here: keep
        for (TrieNode ch : node.children) if (ch != null) return false;  // still on a path: keep
        return true;
    }

    // ---- harness helpers
    static void ins(TrieNode root, String w) {
        TrieNode cur = root;
        for (char ch : w.toCharArray()) {
            int c = ch - 'a';
            if (cur.children[c] == null) cur.children[c] = new TrieNode();
            cur = cur.children[c];
        }
        cur.isEnd = true;
    }
    static boolean has(TrieNode root, String w) {
        TrieNode cur = root;
        for (char ch : w.toCharArray()) { cur = cur.children[ch - 'a']; if (cur == null) return false; }
        return cur.isEnd;
    }
    static int nodes(TrieNode n) {
        int s = 0;
        for (TrieNode c : n.children) if (c != null) s += 1 + nodes(c);
        return s;
    }
    static String runDelete(String[] A, String[] B, String[] C) {
        TrieNode root = new TrieNode();
        for (String w : A) ins(root, w);
        for (String w : B) deleteWord(root, w);
        StringBuilder sb = new StringBuilder();
        for (String w : C) sb.append(has(root, w) ? 1 : 0).append(' ');
        return sb.append(nodes(root)).toString();
    }

    public static void main(String[] args) {
        check(Arrays.equals(prefix(new String[]{"zebra", "dog", "duck", "dove"}), new String[]{"z", "dog", "du", "dov"}), "p1");
        check(Arrays.equals(prefix(new String[]{"apple", "ball", "cat"}), new String[]{"a", "b", "c"}), "p2");
        check(Arrays.equals(prefix(new String[]{"a"}), new String[]{"a"}), "p3");
        check(Arrays.equals(prefix(new String[]{"ab", "ac"}), new String[]{"ab", "ac"}), "p4");

        check(Arrays.equals(solve(new int[]{0, 0, 1, 1}, new String[]{"hack", "hacker", "hac", "hak"}), new int[]{2, 0}), "c1");
        check(Arrays.equals(solve(new int[]{0, 1}, new String[]{"abcde", "abc"}), new int[]{1}), "c2");
        check(Arrays.equals(solve(new int[]{1, 0, 1, 0, 1, 1}, new String[]{"a", "a", "a", "ab", "a", "abc"}), new int[]{0, 1, 2, 0}), "c3");
        check(Arrays.equals(solve(new int[]{0, 0, 1}, new String[]{"ab", "ab", "ab"}), new int[]{2}), "c4 duplicates count twice");

        check(runDelete(new String[]{"apple", "app", "bat"}, new String[]{"app"}, new String[]{"app", "apple", "bat"}).equals("0 1 1 8"), "d1");
        check(runDelete(new String[]{"scaler", "scale", "sc"}, new String[]{"s"}, new String[]{"s", "sc", "scale", "scaler"}).equals("0 1 1 1 6"), "d2");
        check(runDelete(new String[]{"apple", "app", "bat"}, new String[]{"bat", "apple"}, new String[]{"app", "apple", "bat", "ba"}).equals("1 0 0 0 3"), "d3");
        check(runDelete(new String[]{"abc"}, new String[]{"abcd", "ab", "abc", "abc"}, new String[]{"abc"}).equals("0 0"), "d4 missing words, then all");
        check(runDelete(new String[]{"ab", "abcd"}, new String[]{"abcd"}, new String[]{"ab", "abcd"}).equals("1 0 2"), "d5 cut back to ab");
        System.out.println("ALL PASS");
    }
}
