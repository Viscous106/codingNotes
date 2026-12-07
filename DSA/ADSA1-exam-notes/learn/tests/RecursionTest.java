import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;

// Module 1 · Recursion — every snippet shown in learn/parts/10-recursion.html is tested here.
// Run from ADSA1-exam-notes:  java learn/tests/RecursionTest.java
public class RecursionTest {

    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }

    // capture what a piece of code prints with System.out
    static String capture(Runnable r) {
        PrintStream old = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buf));
        try { r.run(); } finally { System.setOut(old); }
        return buf.toString();
    }

    // ===================== 1. The recipe =====================
    // sumTo(n) returns 1 + 2 + ... + n
    static int sumTo(int n) {
        if (n == 0) return 0;          // base case: nothing to add
        return n + sumTo(n - 1);       // trust sumTo(n-1), add my part
    }

    // countDigits(n) returns how many digits n has (n >= 0)
    static int countDigits(int n) {
        if (n < 10) return 1;              // one digit: answer known
        return 1 + countDigits(n / 10);    // drop last digit, trust the rest
    }

    // ===================== 2. Call stack: before / after =====================
    static void downUp(int n) {
        if (n == 0) { System.out.print("base "); return; }
        System.out.print("down" + n + " ");   // runs going DOWN
        downUp(n - 1);
        System.out.print("up" + n + " ");     // runs coming back UP
    }

    // ===================== 3. Output-prediction traced examples =====================
    // Trace A: two calls + static counter
    static int calls = 0;
    static void p(int n) {
        calls++;
        if (n == 0) return;
        p(n - 1);
        System.out.print(n + " ");
        p(n - 1);
    }

    // Trace B: array is shared, int is copied
    static void fill(int[] a, int x, int i) {
        if (i == a.length) return;
        a[i] = x;
        x++;
        fill(a, x, i + 1);
    }

    // Trace C: building a String on the way back up
    static String bin(int n) {
        if (n == 0) return "";
        return bin(n / 2) + (n % 2);
    }

    // ===================== 4. Fast power (halving) =====================
    static long power(long a, int n) {
        if (n == 0) return 1;              // a^0 = 1
        long half = power(a, n / 2);       // ONE recursive call, saved in a variable
        if (n % 2 == 0) return half * half;    // a^n = (a^(n/2))^2
        return half * half * a;                // odd n: one extra a
    }

    // ===================== 5. Backtracking templates =====================
    // Shape 1a: subsets, take / skip
    static void takeSkip(int[] a, int i, ArrayList<Integer> cur, ArrayList<ArrayList<Integer>> res) {
        if (i == a.length) {                 // decided for every element
            res.add(new ArrayList<>(cur));   // save a COPY
            return;
        }
        cur.add(a[i]);                       // choose: take a[i]
        takeSkip(a, i + 1, cur, res);        // explore
        cur.remove(cur.size() - 1);          // un-choose
        takeSkip(a, i + 1, cur, res);        // skip a[i]
    }

    // Shape 1b: subsets, loop from start
    static void subsets(int[] a, int start, ArrayList<Integer> cur, ArrayList<ArrayList<Integer>> res) {
        res.add(new ArrayList<>(cur));       // every node of the tree is a subset
        for (int i = start; i < a.length; i++) {
            cur.add(a[i]);                   // choose a[i]
            subsets(a, i + 1, cur, res);     // explore: only later elements
            cur.remove(cur.size() - 1);      // un-choose
        }
    }

    // Shape 2: combinations of size k
    static void combine(int[] a, int k, int start, ArrayList<Integer> cur, ArrayList<ArrayList<Integer>> res) {
        if (cur.size() == k) {               // full: save and stop
            res.add(new ArrayList<>(cur));
            return;
        }
        for (int i = start; i < a.length; i++) {
            cur.add(a[i]);
            combine(a, k, i + 1, cur, res);  // i + 1: never pick the same index again
            cur.remove(cur.size() - 1);
        }
    }

    // Shape 3: permutations
    static void perms(int[] a, boolean[] used, ArrayList<Integer> cur, ArrayList<ArrayList<Integer>> res) {
        if (cur.size() == a.length) {        // used every element
            res.add(new ArrayList<>(cur));
            return;
        }
        for (int i = 0; i < a.length; i++) { // any unused element can go next
            if (used[i]) continue;
            used[i] = true;  cur.add(a[i]);           // choose
            perms(a, used, cur, res);                 // explore
            cur.remove(cur.size() - 1); used[i] = false; // un-choose
        }
    }

    // ===================== 6. Tree recursion templates =====================
    static class TreeNode {
        int val; TreeNode left, right;
        TreeNode(int x) { val = x; }
    }

    // build a tree from level order, null = missing child (test helper only)
    static TreeNode build(Integer... v) {
        if (v.length == 0 || v[0] == null) return null;
        TreeNode root = new TreeNode(v[0]);
        ArrayDeque<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        int i = 1;
        while (!q.isEmpty() && i < v.length) {
            TreeNode n = q.poll();
            if (i < v.length && v[i] != null) { n.left = new TreeNode(v[i]); q.add(n.left); }
            i++;
            if (i < v.length && v[i] != null) { n.right = new TreeNode(v[i]); q.add(n.right); }
            i++;
        }
        return root;
    }

    static void inorder(TreeNode node, ArrayList<Integer> out) {
        if (node == null) return;
        inorder(node.left, out);     // left subtree first
        out.add(node.val);           // then me
        inorder(node.right, out);    // then right subtree
    }
    static void preorder(TreeNode node, ArrayList<Integer> out) {
        if (node == null) return;
        out.add(node.val);
        preorder(node.left, out);
        preorder(node.right, out);
    }
    static void postorder(TreeNode node, ArrayList<Integer> out) {
        if (node == null) return;
        postorder(node.left, out);
        postorder(node.right, out);
        out.add(node.val);
    }

    // "ask children, combine at node"
    static int height(TreeNode node) {           // number of NODES on the longest root-to-leaf path
        if (node == null) return 0;              // empty tree has height 0
        int l = height(node.left);               // ask left child
        int r = height(node.right);              // ask right child
        return 1 + Math.max(l, r);               // combine: me + taller side
    }
    static int size(TreeNode node) {
        if (node == null) return 0;
        return 1 + size(node.left) + size(node.right);
    }
    static long sum(TreeNode node) {
        if (node == null) return 0;
        return node.val + sum(node.left) + sum(node.right);
    }
    static int maxVal(TreeNode node) {
        if (node == null) return Integer.MIN_VALUE;   // neutral value for max
        return Math.max(node.val, Math.max(maxVal(node.left), maxVal(node.right)));
    }

    // passing info DOWN: count root-to-leaf paths whose sum equals target
    static int countPaths(TreeNode node, int remaining) {
        if (node == null) return 0;
        remaining -= node.val;                              // use my value
        if (node.left == null && node.right == null)        // leaf: path ends here
            return remaining == 0 ? 1 : 0;
        return countPaths(node.left, remaining) + countPaths(node.right, remaining);
    }

    // passing info DOWN: depth of each node, sum of depths
    static int sumOfDepths(TreeNode node, int depth) {
        if (node == null) return 0;
        return depth + sumOfDepths(node.left, depth + 1) + sumOfDepths(node.right, depth + 1);
    }

    // ===================== 7. Worked examples =====================
    // Ex1: balanced parentheses
    static ArrayList<String> generateParentheses(int n) {
        ArrayList<String> res = new ArrayList<>();
        gen(n, 0, 0, new StringBuilder(), res);
        return res;
    }
    static void gen(int n, int open, int close, StringBuilder cur, ArrayList<String> res) {
        if (cur.length() == 2 * n) {             // used all 2n characters
            res.add(cur.toString());             // toString() makes a copy
            return;
        }
        if (open < n) {                          // can still open a bracket
            cur.append('(');
            gen(n, open + 1, close, cur, res);
            cur.deleteCharAt(cur.length() - 1);  // un-choose
        }
        if (close < open) {                      // can only close an open one
            cur.append(')');
            gen(n, open, close + 1, cur, res);
            cur.deleteCharAt(cur.length() - 1);
        }
    }

    // Ex2: subsets with duplicates
    static ArrayList<ArrayList<Integer>> subsetsWithDup(int[] a) {
        Arrays.sort(a);                                  // equal values side by side
        ArrayList<ArrayList<Integer>> res = new ArrayList<>();
        dupSubsets(a, 0, new ArrayList<>(), res);
        return res;
    }
    static void dupSubsets(int[] a, int start, ArrayList<Integer> cur, ArrayList<ArrayList<Integer>> res) {
        res.add(new ArrayList<>(cur));
        for (int i = start; i < a.length; i++) {
            if (i > start && a[i] == a[i - 1]) continue; // same value already tried at this level
            cur.add(a[i]);
            dupSubsets(a, i + 1, cur, res);
            cur.remove(cur.size() - 1);
        }
    }

    // Ex3: unique permutations of a string
    static ArrayList<String> uniquePerms(String s) {
        char[] c = s.toCharArray();
        Arrays.sort(c);                                   // equal letters side by side
        ArrayList<String> res = new ArrayList<>();
        permDup(c, new boolean[c.length], new StringBuilder(), res);
        return res;
    }
    static void permDup(char[] c, boolean[] used, StringBuilder cur, ArrayList<String> res) {
        if (cur.length() == c.length) { res.add(cur.toString()); return; }
        for (int i = 0; i < c.length; i++) {
            if (used[i]) continue;
            // same letter as the previous one, and that one is free again:
            // we already tried this letter in this position, so skip
            if (i > 0 && c[i] == c[i - 1] && !used[i - 1]) continue;
            used[i] = true; cur.append(c[i]);
            permDup(c, used, cur, res);
            cur.deleteCharAt(cur.length() - 1); used[i] = false;
        }
    }

    // Ex4: combination sum, each number may be reused
    static ArrayList<ArrayList<Integer>> combinationSum(int[] a, int target) {
        Arrays.sort(a);                                   // sorted: lets us prune with break
        ArrayList<ArrayList<Integer>> res = new ArrayList<>();
        comboSum(a, target, 0, new ArrayList<>(), res);
        return res;
    }
    static void comboSum(int[] a, int remaining, int start, ArrayList<Integer> cur, ArrayList<ArrayList<Integer>> res) {
        if (remaining == 0) { res.add(new ArrayList<>(cur)); return; }  // exact hit
        for (int i = start; i < a.length; i++) {
            if (a[i] > remaining) break;                 // pruning: bigger ones won't fit either
            if (i > start && a[i] == a[i - 1]) continue; // input duplicates: avoid repeated lists
            cur.add(a[i]);
            comboSum(a, remaining - a[i], i, cur, res);  // i, NOT i + 1: a[i] may be used again
            cur.remove(cur.size() - 1);
        }
    }

    // Ex5: diameter of a binary tree (in edges)
    static int best;
    static int diameter(TreeNode root) {
        best = 0;
        depth(root);
        return best;
    }
    static int depth(TreeNode node) {           // returns height in nodes
        if (node == null) return 0;
        int l = depth(node.left);
        int r = depth(node.right);
        best = Math.max(best, l + r);           // longest path that bends at this node
        return 1 + Math.max(l, r);              // what my parent needs
    }

    // ===================== Quiz checks =====================
    static void q1(int n) {
        if (n > 3) return;
        System.out.print(n);
        q1(n + 1);
        System.out.print(n);
    }
    static void inc(int x, int[] arr) {
        if (x == 0) return;
        x--;
        arr[0]++;
        inc(x, arr);
    }
    static int g(int n) {
        if (n > 10) return n - 3;
        return g(g(n + 4));
    }
    static int c = 0;
    static void r(int n) {
        c++;
        if (n <= 1) return;
        r(n / 2);
        r(n / 2);
    }
    static ArrayList<List<Integer>> out = new ArrayList<>();
    static void bad(int i, List<Integer> cur) {
        if (i == 2) { out.add(cur); return; }
        cur.add(i);
        bad(i + 1, cur);
        cur.remove(cur.size() - 1);
    }
    // wrong duplicate check (i > 0 instead of i > start)
    static void wrongDup(int[] a, int start, ArrayList<Integer> cur, ArrayList<ArrayList<Integer>> res) {
        res.add(new ArrayList<>(cur));
        for (int i = start; i < a.length; i++) {
            if (i > 0 && a[i] == a[i - 1]) continue;
            cur.add(a[i]);
            wrongDup(a, i + 1, cur, res);
            cur.remove(cur.size() - 1);
        }
    }
    static int mystery(TreeNode node) {
        if (node == null) return 0;
        if (node.left == null && node.right == null) return 1;
        return mystery(node.left) + mystery(node.right);
    }
    static long slowPow(long a, int n) {
        if (n == 0) return 1;
        if (n % 2 == 0) return slowPow(a, n / 2) * slowPow(a, n / 2);
        return a * slowPow(a, n - 1);
    }

    static ArrayList<ArrayList<Integer>> L(int[]... rows) {
        ArrayList<ArrayList<Integer>> r = new ArrayList<>();
        for (int[] row : rows) { ArrayList<Integer> x = new ArrayList<>(); for (int v : row) x.add(v); r.add(x); }
        return r;
    }

    public static void main(String[] args) {
        // 1. recipe
        check(sumTo(0) == 0 && sumTo(1) == 1 && sumTo(4) == 10 && sumTo(100) == 5050, "sumTo");
        check(countDigits(0) == 1 && countDigits(7) == 1 && countDigits(12345) == 5 && countDigits(1000000000) == 10, "countDigits");

        // 2. stack
        check(capture(() -> downUp(3)).equals("down3 down2 down1 base up1 up2 up3 "), "downUp");

        // 3. traces
        calls = 0;
        check(capture(() -> p(3)).equals("1 2 1 3 1 2 1 "), "trace A output");
        check(calls == 15, "trace A calls " + calls);
        calls = 0; capture(() -> p(0)); check(calls == 1, "p(0) calls");
        {
            int[] a = new int[3]; int x = 5;
            fill(a, x, 0);
            check(Arrays.equals(a, new int[]{5, 6, 7}) && x == 5, "trace B");
        }
        check(bin(6).equals("110") && bin(1).equals("1") && bin(13).equals("1101") && bin(0).equals(""), "trace C");

        // 4. power
        check(power(2, 10) == 1024 && power(3, 0) == 1 && power(5, 1) == 5 && power(2, 62) == (1L << 62) && power(7, 5) == 16807, "power");
        check(slowPow(2, 10) == 1024 && slowPow(3, 7) == 2187, "slowPow");

        // 5. backtracking
        ArrayList<ArrayList<Integer>> res = new ArrayList<>();
        takeSkip(new int[]{1, 2, 3}, 0, new ArrayList<>(), res);
        check(res.equals(L(new int[]{1,2,3}, new int[]{1,2}, new int[]{1,3}, new int[]{1}, new int[]{2,3}, new int[]{2}, new int[]{3}, new int[]{})), "takeSkip " + res);
        res = new ArrayList<>();
        subsets(new int[]{1, 2, 3}, 0, new ArrayList<>(), res);
        check(res.equals(L(new int[]{}, new int[]{1}, new int[]{1,2}, new int[]{1,2,3}, new int[]{1,3}, new int[]{2}, new int[]{2,3}, new int[]{3})), "subsets " + res);
        res = new ArrayList<>();
        subsets(new int[]{}, 0, new ArrayList<>(), res);
        check(res.size() == 1 && res.get(0).isEmpty(), "subsets empty");
        res = new ArrayList<>();
        combine(new int[]{1, 2, 3, 4}, 2, 0, new ArrayList<>(), res);
        check(res.equals(L(new int[]{1,2}, new int[]{1,3}, new int[]{1,4}, new int[]{2,3}, new int[]{2,4}, new int[]{3,4})), "combine " + res);
        res = new ArrayList<>();
        perms(new int[]{1, 2, 3}, new boolean[3], new ArrayList<>(), res);
        check(res.equals(L(new int[]{1,2,3}, new int[]{1,3,2}, new int[]{2,1,3}, new int[]{2,3,1}, new int[]{3,1,2}, new int[]{3,2,1})), "perms " + res);
        res = new ArrayList<>();
        perms(new int[]{1, 2, 3, 4, 5}, new boolean[5], new ArrayList<>(), res);
        check(res.size() == 120, "perms 5!");

        // 6. trees
        //        1
        //       / \
        //      2   3
        //     / \   \
        //    4   5   6
        TreeNode t = build(1, 2, 3, 4, 5, null, 6);
        ArrayList<Integer> o = new ArrayList<>();
        preorder(t, o);  check(o.equals(List.of(1, 2, 4, 5, 3, 6)), "pre " + o);
        o = new ArrayList<>(); inorder(t, o);   check(o.equals(List.of(4, 2, 5, 1, 3, 6)), "in " + o);
        o = new ArrayList<>(); postorder(t, o); check(o.equals(List.of(4, 5, 2, 6, 3, 1)), "post " + o);
        check(height(t) == 3 && height(null) == 0 && height(new TreeNode(9)) == 1, "height");
        check(size(t) == 6 && size(null) == 0, "size");
        check(sum(t) == 21 && sum(null) == 0, "sum");
        check(maxVal(t) == 6 && maxVal(build(-5, -9, -2)) == -2, "max");
        check(countPaths(t, 7) == 1 && countPaths(t, 8) == 1 && countPaths(t, 10) == 1 && countPaths(t, 5) == 0 && countPaths(null, 0) == 0, "countPaths");
        check(countPaths(build(5, 3, 2, 1, null, 4, null), 9) == 1, "countPaths 2"); // 5-3-1 = 9, 5-2-4 = 11
        check(countPaths(build(1, 2, 2), 3) == 2, "countPaths 3");
        check(sumOfDepths(t, 0) == 0 + 1 + 1 + 2 + 2 + 2, "depths");
        // skewed tree with 10^5 nodes: recursion may overflow default stack
        TreeNode chain = new TreeNode(0), cur0 = chain;
        for (int i = 1; i < 100000; i++) { cur0.right = new TreeNode(i); cur0 = cur0.right; }
        final TreeNode ch = chain;
        final int[] hgt = {0};
        Thread th = new Thread(null, () -> hgt[0] = height(ch), "big", 1L << 28);
        th.start();
        try { th.join(); } catch (InterruptedException e) { throw new RuntimeException(e); }
        check(hgt[0] == 100000, "deep height with big stack");

        // 7. worked examples
        check(generateParentheses(1).equals(List.of("()")), "paren 1");
        check(generateParentheses(3).equals(List.of("((()))", "(()())", "(())()", "()(())", "()()()")), "paren 3 " + generateParentheses(3));
        check(generateParentheses(4).size() == 14 && generateParentheses(0).equals(List.of("")), "paren 4/0");

        check(subsetsWithDup(new int[]{2, 1, 2}).equals(L(new int[]{}, new int[]{1}, new int[]{1,2}, new int[]{1,2,2}, new int[]{2}, new int[]{2,2})), "subsetsWithDup");
        check(subsetsWithDup(new int[]{}).equals(L(new int[]{})), "subsetsWithDup empty");
        check(subsetsWithDup(new int[]{2, 2, 2}).size() == 4, "subsetsWithDup all same");
        check(subsetsWithDup(new int[]{1, 2, 3}).size() == 8, "subsetsWithDup distinct");

        check(uniquePerms("aab").equals(List.of("aab", "aba", "baa")), "uniquePerms aab");
        check(uniquePerms("abc").size() == 6 && uniquePerms("aaa").equals(List.of("aaa")) && uniquePerms("a").equals(List.of("a")), "uniquePerms");
        check(uniquePerms("aabb").size() == 6 && uniquePerms("bba").equals(List.of("abb", "bab", "bba")), "uniquePerms aabb");

        check(combinationSum(new int[]{2, 3, 6, 7}, 7).equals(L(new int[]{2,2,3}, new int[]{7})), "comboSum 1");
        check(combinationSum(new int[]{5, 3, 2}, 8).equals(L(new int[]{2,2,2,2}, new int[]{2,3,3}, new int[]{3,5})), "comboSum 2");
        check(combinationSum(new int[]{2}, 1).isEmpty(), "comboSum none");
        check(combinationSum(new int[]{2, 2, 3}, 4).equals(L(new int[]{2,2})), "comboSum dup input");

        check(diameter(t) == 4, "diameter t"); // 4-2-1-3-6
        check(diameter(null) == 0 && diameter(new TreeNode(1)) == 0, "diameter small");
        // diameter not through the root: 1 with left subtree only
        //      1
        //     /
        //    2
        //   / \
        //  3   4
        // /     \
        //5       6
        check(diameter(build(1, 2, null, 3, 4, 5, null, null, 6)) == 4, "diameter off-root");

        // quiz answers
        check(capture(() -> q1(1)).equals("123321"), "quiz q1");
        check(capture(() -> {
            int x = 3; int[] arr = {0};
            inc(x, arr);
            System.out.println(x + " " + arr[0]);
        }).trim().equals("3 3"), "quiz q2");
        check(g(8) == 8, "quiz q3 " + g(8));
        c = 0; r(8); check(c == 15, "quiz q4 " + c);
        out.clear(); bad(0, new ArrayList<>());
        check(out.toString().equals("[[]]"), "quiz q7 " + out);
        res = new ArrayList<>();
        wrongDup(new int[]{1, 2, 2}, 0, new ArrayList<>(), res);
        check(res.equals(L(new int[]{}, new int[]{1}, new int[]{1,2}, new int[]{2})), "quiz q8 " + res);
        //        7
        //       / \
        //      3   9
        //     /   / \
        //    1   8   4
        //         \
        //          2
        TreeNode mt = build(7, 3, 9, 1, null, 8, 4, null, null, null, 2);
        check(mystery(mt) == 3, "quiz q10 " + mystery(mt));

        System.out.println("ALL PASS");
    }
}
