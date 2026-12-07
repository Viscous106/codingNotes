import java.util.*;

// Every snippet on the cheat sheet (learn/parts/95-cheat.html), tested. Run: java learn/tests/CheatTest.java
public class CheatTest {
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }
    static class TreeNode { int val; TreeNode left, right; TreeNode(int x) { val = x; } }
    static class TrieNode { TrieNode[] children = new TrieNode[26]; boolean isEnd; int pass; }

    // ---- backtracking
    static void bt(int[] a, int start, ArrayList<Integer> cur, ArrayList<ArrayList<Integer>> res) {
        res.add(new ArrayList<>(cur));                 // save a COPY
        for (int i = start; i < a.length; i++) {
            if (i > start && a[i] == a[i - 1]) continue; // skip duplicates (a sorted)
            cur.add(a[i]);                             // choose
            bt(a, i + 1, cur, res);                    // explore (i: reuse allowed)
            cur.remove(cur.size() - 1);                // un-choose
        }
    }

    // ---- tree recursion
    static int height(TreeNode n) {
        if (n == null) return 0;
        return 1 + Math.max(height(n.left), height(n.right));
    }

    // ---- mod
    static final long M = 1_000_000_007L;
    static long power(long a, long b, long m) {
        long r = 1 % m; a %= m; if (a < 0) a += m;
        while (b > 0) {
            if ((b & 1) == 1) r = r * a % m;
            a = a * a % m; b >>= 1;
        }
        return r;
    }
    static long[] fact, inv;
    static void pre(int n) {
        fact = new long[n + 1]; inv = new long[n + 1]; fact[0] = 1;
        for (int i = 1; i <= n; i++) fact[i] = fact[i - 1] * i % M;
        inv[n] = power(fact[n], M - 2, M);
        for (int i = n; i >= 1; i--) inv[i - 1] = inv[i] * i % M;
    }
    static long nCr(int n, int r) {
        if (r < 0 || r > n) return 0;
        return fact[n] * inv[r] % M * inv[n - r] % M;
    }
    static long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }

    // ---- binary search on the answer: smallest x in [lo, hi] with ok(x) true
    static long kthDivisible(long A, long B, long K) {
        long L = A / gcd(A, B) * B;
        long lo = 1, hi = K * Math.min(A, B);
        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            if (mid / A + mid / B - mid / L >= K) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    // ---- BST
    static Integer floorBST(TreeNode root, int x) {    // largest value <= x, or null
        Integer best = null;
        TreeNode cur = root;
        while (cur != null) {
            if (cur.val == x) return x;
            if (cur.val < x) { best = cur.val; cur = cur.right; }
            else cur = cur.left;
        }
        return best;
    }
    static boolean valid(TreeNode n, long lo, long hi) {
        if (n == null) return true;
        if (n.val <= lo || n.val >= hi) return false;
        return valid(n.left, lo, n.val) && valid(n.right, n.val, hi);
    }
    static int kthSmallest(TreeNode root, int k) {
        ArrayDeque<TreeNode> st = new ArrayDeque<>();
        TreeNode cur = root;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) { st.push(cur); cur = cur.left; }
            cur = st.pop();
            if (--k == 0) return cur.val;              // visit
            cur = cur.right;
        }
        return -1;
    }
    static TreeNode insert(TreeNode n, int v) {
        if (n == null) return new TreeNode(v);
        if (v < n.val) n.left = insert(n.left, v); else n.right = insert(n.right, v);
        return n;
    }

    // ---- LCA
    static TreeNode lca(TreeNode n, int a, int b) {
        if (n == null || n.val == a || n.val == b) return n;
        TreeNode l = lca(n.left, a, b), r = lca(n.right, a, b);
        if (l != null && r != null) return n;
        return l != null ? l : r;
    }
    static TreeNode lcaBST(TreeNode n, int a, int b) {
        while (n != null) {
            if (a < n.val && b < n.val) n = n.left;
            else if (a > n.val && b > n.val) n = n.right;
            else return n;
        }
        return null;
    }

    // ---- TreeMap multiset
    static void addOne(TreeMap<Integer, Integer> ms, int x) { ms.merge(x, 1, Integer::sum); }
    static void removeOne(TreeMap<Integer, Integer> ms, int x) {
        if (ms.merge(x, -1, Integer::sum) == 0) ms.remove(x);
    }

    // ---- Trie
    static void insert(TrieNode root, String w) {
        TrieNode cur = root;
        for (char ch : w.toCharArray()) {
            int c = ch - 'a';
            if (cur.children[c] == null) cur.children[c] = new TrieNode();
            cur = cur.children[c];
            cur.pass++;                                // words through this node
        }
        cur.isEnd = true;
    }
    static TrieNode walk(TrieNode root, String s) {    // node for prefix s, or null
        TrieNode cur = root;
        for (char ch : s.toCharArray()) {
            cur = cur.children[ch - 'a'];
            if (cur == null) return null;
        }
        return cur;
    }
    static boolean search(TrieNode root, String w) { TrieNode n = walk(root, w); return n != null && n.isEnd; }
    static int countPrefix(TrieNode root, String p) { TrieNode n = walk(root, p); return n == null ? 0 : n.pass; }
    static String uniquePrefix(TrieNode root, String w) {
        TrieNode cur = root;
        for (int i = 0; i < w.length(); i++) {
            cur = cur.children[w.charAt(i) - 'a'];
            if (cur.pass == 1) return w.substring(0, i + 1);
        }
        return w;
    }
    // returns true when this node is now useless (caller unlinks it)
    static boolean del(TrieNode node, String w, int i) {
        if (i == w.length()) {
            if (!node.isEnd) return false;             // word not stored: change nothing
            node.isEnd = false;
        } else {
            int c = w.charAt(i) - 'a';
            TrieNode child = node.children[c];
            if (child == null || !del(child, w, i + 1)) return false;
            node.children[c] = null;                   // child became useless: unlink
        }
        if (node.isEnd) return false;
        for (TrieNode ch : node.children) if (ch != null) return false;
        return true;
    }
    static int countNodes(TrieNode n) {
        int s = 0;
        for (TrieNode c : n.children) if (c != null) s += 1 + countNodes(c);
        return s;
    }

    public static void main(String[] args) {
        // backtracking with duplicates
        ArrayList<ArrayList<Integer>> res = new ArrayList<>();
        bt(new int[]{1, 2, 2}, 0, new ArrayList<>(), res);
        check(res.toString().equals("[[], [1], [1, 2], [1, 2, 2], [2], [2, 2]]"), "bt " + res);

        // trees
        TreeNode bst = null;
        for (int v : new int[]{8, 3, 10, 1, 6, 14, 4, 7, 13}) bst = insert(bst, v);
        check(height(bst) == 4 && height(null) == 0, "height");
        check(floorBST(bst, 5) == 4 && floorBST(bst, 0) == null && floorBST(bst, 100) == 14 && floorBST(bst, 6) == 6, "floor");
        check(valid(bst, Long.MIN_VALUE, Long.MAX_VALUE), "valid");
        TreeNode bad = new TreeNode(5); bad.left = new TreeNode(1); bad.right = new TreeNode(6); bad.right.left = new TreeNode(3);
        check(!valid(bad, Long.MIN_VALUE, Long.MAX_VALUE), "invalid");
        check(kthSmallest(bst, 1) == 1 && kthSmallest(bst, 5) == 7 && kthSmallest(bst, 9) == 14, "kth");
        check(lca(bst, 4, 7).val == 6 && lca(bst, 1, 7).val == 3 && lca(bst, 13, 1).val == 8 && lca(bst, 6, 4).val == 6, "lca");
        check(lcaBST(bst, 4, 7).val == 6 && lcaBST(bst, 1, 7).val == 3 && lcaBST(bst, 13, 1).val == 8 && lcaBST(bst, 6, 4).val == 6, "lcaBST");

        // maths
        check(power(3, 5, 7) == 5 && power(2, 0, 1) == 0 && power(-2, 3, 7) == 6, "power");
        check(power(3, M - 2, M) * 3 % M == 1, "inverse");
        pre(1000);
        check(nCr(5, 2) == 10 && nCr(10, 0) == 1 && nCr(3, 5) == 0 && nCr(1000, 500) == 159835829L, "nCr");
        check(gcd(12, 18) == 6, "gcd");
        check(kthDivisible(2, 3, 1) == 2 && kthDivisible(2, 3, 4) == 6 && kthDivisible(4, 6, 7) == 20, "kth div");

        // multiset
        TreeMap<Integer, Integer> ms = new TreeMap<>();
        addOne(ms, 5); addOne(ms, 5); addOne(ms, 9);
        removeOne(ms, 5); check(ms.get(5) == 1, "ms1");
        removeOne(ms, 5); check(!ms.containsKey(5) && ms.firstKey() == 9, "ms2");

        // TreeSet API facts used on the sheet
        TreeSet<Integer> t = new TreeSet<>(Arrays.asList(10, 20, 30, 40));
        check(t.floor(25) == 20 && t.ceiling(25) == 30 && t.lower(20) == 10 && t.higher(20) == 30, "api1");
        check(t.floor(5) == null && t.headSet(30).toString().equals("[10, 20]") && t.tailSet(30).toString().equals("[30, 40]")
                && t.subSet(20, 40).toString().equals("[20, 30]") && !t.add(10), "api2");
        boolean threw = false;
        try { new TreeMap<Integer, Integer>().firstKey(); } catch (NoSuchElementException e) { threw = true; }
        check(threw && new TreeMap<Integer, Integer>().firstEntry() == null && new TreeSet<Integer>().pollFirst() == null, "empty");
        threw = false;
        try { new TreeMap<Integer, Integer>().put(null, 1); } catch (NullPointerException e) { threw = true; }
        check(threw, "null key");

        // trie
        TrieNode root = new TrieNode();
        for (String w : new String[]{"zebra", "dog", "duck", "dove"}) insert(root, w);
        check(uniquePrefix(root, "zebra").equals("z") && uniquePrefix(root, "dog").equals("dog")
                && uniquePrefix(root, "duck").equals("du") && uniquePrefix(root, "dove").equals("dov"), "unique prefix");
        TrieNode c = new TrieNode();
        insert(c, "hack"); insert(c, "hacker");
        check(countPrefix(c, "hac") == 2 && countPrefix(c, "hak") == 0 && countPrefix(c, "hacke") == 1, "contacts");
        check(search(c, "hack") && !search(c, "hac"), "search");

        // delete: the three samples of Scaler problem 335406
        String[][][] cases = {
            {{"apple", "app", "bat"}, {"app"}, {"app", "apple", "bat"}},
            {{"scaler", "scale", "sc"}, {"s"}, {"s", "sc", "scale", "scaler"}},
            {{"apple", "app", "bat"}, {"bat", "apple"}, {"app", "apple", "bat", "ba"}}};
        String[] expect = {"0 1 1 8", "0 1 1 1 6", "1 0 0 0 3"};
        for (int k = 0; k < 3; k++) {
            TrieNode r = new TrieNode();
            for (String w : cases[k][0]) insert(r, w);
            for (String w : cases[k][1]) del(r, w, 0);
            StringBuilder sb = new StringBuilder();
            for (String w : cases[k][2]) sb.append(search(r, w) ? 1 : 0).append(' ');
            sb.append(countNodes(r));
            check(sb.toString().equals(expect[k]), "delete sample " + (k + 1) + ": " + sb);
        }
        TrieNode r = new TrieNode(); insert(r, "a"); del(r, "a", 0); del(r, "a", 0);
        check(countNodes(r) == 0 && !search(r, "a"), "delete to empty, twice");
        System.out.println("ALL PASS");
    }
}
