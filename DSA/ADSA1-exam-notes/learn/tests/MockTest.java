import java.util.*;

// Tests for learn/parts/85-mock.html (mock test).
// Each problem is a nested class Pk with solve(...) = the full solution shown in the HTML
// and brute(...) = the partial-marks brute force shown in the HTML.
// Run: java learn/tests/MockTest.java
public class MockTest {
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }

    static class TreeNode { int val; TreeNode left, right; TreeNode(int x) { val = x; } }

    // ---------- helpers for building trees ----------
    static TreeNode insert(TreeNode root, int v) {
        if (root == null) return new TreeNode(v);
        if (v < root.val) root.left = insert(root.left, v); else root.right = insert(root.right, v);
        return root;
    }
    static TreeNode bst(int... vals) { TreeNode r = null; for (int v : vals) r = insert(r, v); return r; }
    static void pre(TreeNode n, List<Integer> out) { if (n == null) return; out.add(n.val); pre(n.left, out); pre(n.right, out); }
    static void post(TreeNode n, List<Integer> out) { if (n == null) return; post(n.left, out); post(n.right, out); out.add(n.val); }
    static void in(TreeNode n, List<Integer> out) { if (n == null) return; in(n.left, out); out.add(n.val); in(n.right, out); }
    static List<Integer> preList(TreeNode n) { List<Integer> o = new ArrayList<>(); pre(n, o); return o; }
    static TreeNode copy(TreeNode n) { if (n == null) return null; TreeNode c = new TreeNode(n.val); c.left = copy(n.left); c.right = copy(n.right); return c; }
    static boolean same(TreeNode a, TreeNode b) {
        if (a == null || b == null) return a == b;
        return a.val == b.val && same(a.left, b.left) && same(a.right, b.right);
    }
    // random binary tree (not a BST) with unique values 1..n shuffled
    static TreeNode randomTree(Random rnd, int n) {
        List<Integer> vals = new ArrayList<>(); for (int i = 1; i <= n; i++) vals.add(i);
        Collections.shuffle(vals, rnd);
        List<TreeNode> nodes = new ArrayList<>();
        TreeNode root = new TreeNode(vals.get(0)); nodes.add(root);
        for (int i = 1; i < n; i++) {
            TreeNode t = new TreeNode(vals.get(i));
            while (true) {
                TreeNode p = nodes.get(rnd.nextInt(nodes.size()));
                if (rnd.nextBoolean()) { if (p.left == null) { p.left = t; break; } }
                else { if (p.right == null) { p.right = t; break; } }
            }
            nodes.add(t);
        }
        return root;
    }
    static TreeNode randomBST(Random rnd, int n, int maxVal) {
        TreeSet<Integer> used = new TreeSet<>(); TreeNode r = null;
        while (used.size() < n) { int v = 1 + rnd.nextInt(maxVal); if (used.add(v)) r = insert(r, v); }
        return r;
    }

    // ================= P1 Parking garage: floor in BST =================
    static class P1 {
        public int solve(TreeNode A, int B) {
            int ans = -1;                      // best slot found so far (-1 = none yet)
            TreeNode cur = A;
            while (cur != null) {
                if (cur.val == B) return B;    // exact match: cannot do better
                if (cur.val < B) {             // allowed: remember it, then look for a bigger one
                    ans = cur.val;
                    cur = cur.right;
                } else {                       // too big: only the left side can help
                    cur = cur.left;
                }
            }
            return ans;
        }
        public int brute(TreeNode A, int B) {  // visit every node, keep the best allowed value
            if (A == null) return -1;
            int here = (A.val <= B) ? A.val : -1;
            return Math.max(here, Math.max(brute(A.left, B), brute(A.right, B)));
        }
    }

    // ================= P2 Festival bulbs: divisible by B or C =================
    static class P2 {
        public long solve(long A, int B, int C) {
            long g = gcd(B, C);
            long lcm = (long) B / g * C;       // divide first, multiply in long
            return A / B + A / C - A / lcm;    // inclusion-exclusion
        }
        long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }

        public long brute(long A, int B, int C) {   // O(A): fine only for small A
            long count = 0;
            for (long i = 1; i <= A; i++) if (i % B == 0 || i % C == 0) count++;
            return count;
        }
    }

    // ================= P3 Price watcher: higher in TreeSet =================
    static class P3 {
        public ArrayList<Integer> solve(ArrayList<Integer> A) {
            TreeSet<Integer> seen = new TreeSet<>();     // all earlier prices, sorted
            ArrayList<Integer> ans = new ArrayList<>();
            for (int x : A) {
                Integer up = seen.higher(x);             // smallest earlier price strictly > x
                ans.add(up == null ? -1 : up);           // null means "none"
                seen.add(x);                             // now x is an earlier price too
            }
            return ans;
        }
        public ArrayList<Integer> brute(ArrayList<Integer> A) {   // O(n^2)
            ArrayList<Integer> ans = new ArrayList<>();
            for (int i = 0; i < A.size(); i++) {
                int best = -1;
                for (int j = 0; j < i; j++)
                    if (A.get(j) > A.get(i) && (best == -1 || A.get(j) < best)) best = A.get(j);
                ans.add(best);
            }
            return ans;
        }
    }

    // ================= P4 Office message route: max on path B..C =================
    static class P4 {
        public int solve(TreeNode A, int B, int C) {
            ArrayList<TreeNode> pb = new ArrayList<>(), pc = new ArrayList<>();
            findPath(A, B, pb);                          // root ... B
            findPath(A, C, pc);                          // root ... C
            int i = 0;                                   // walk the common part
            while (i < pb.size() && i < pc.size() && pb.get(i) == pc.get(i)) i++;
            int best = pb.get(i - 1).val;                // last common node = LCA
            for (int j = i; j < pb.size(); j++) best = Math.max(best, pb.get(j).val);
            for (int j = i; j < pc.size(); j++) best = Math.max(best, pc.get(j).val);
            return best;
        }
        boolean findPath(TreeNode node, int target, ArrayList<TreeNode> path) {
            if (node == null) return false;
            path.add(node);                              // choose
            if (node.val == target) return true;
            if (findPath(node.left, target, path) || findPath(node.right, target, path)) return true;
            path.remove(path.size() - 1);                // dead end: un-choose
            return false;
        }

        public int brute(TreeNode A, int B, int C) {     // parent pointers, O(n + h*h)
            HashMap<Integer, TreeNode> parent = new HashMap<>(), byVal = new HashMap<>();
            fill(A, null, parent, byVal);
            ArrayList<Integer> upFromB = new ArrayList<>();          // B, parent(B), ..., root
            for (TreeNode x = byVal.get(B); x != null; x = parent.get(x.val)) upFromB.add(x.val);
            int best = Integer.MIN_VALUE;
            TreeNode y = byVal.get(C);
            while (!upFromB.contains(y.val)) {                       // climb from C until we meet B's chain
                best = Math.max(best, y.val);
                y = parent.get(y.val);
            }
            for (int v : upFromB) {                                  // B's side, up to the meeting node
                best = Math.max(best, v);
                if (v == y.val) break;
            }
            return best;
        }
        void fill(TreeNode node, TreeNode par, HashMap<Integer, TreeNode> parent, HashMap<Integer, TreeNode> byVal) {
            if (node == null) return;
            parent.put(node.val, par);
            byVal.put(node.val, node);
            fill(node.left, node, parent, byVal);
            fill(node.right, node, parent, byVal);
        }
    }

    // ================= P5 Light patterns: no two adjacent 1s =================
    static class P5 {
        public ArrayList<String> solve(int A) {
            ArrayList<String> out = new ArrayList<>();
            build(new StringBuilder(), A, out);
            return out;
        }
        void build(StringBuilder cur, int n, ArrayList<String> out) {
            if (cur.length() == n) { out.add(cur.toString()); return; }   // full pattern
            cur.append('0');                                              // '0' is always allowed
            build(cur, n, out);
            cur.deleteCharAt(cur.length() - 1);                           // undo
            if (cur.length() == 0 || cur.charAt(cur.length() - 1) == '0') { // '1' only after a '0' (or at start)
                cur.append('1');
                build(cur, n, out);
                cur.deleteCharAt(cur.length() - 1);                       // undo
            }
        }
        public ArrayList<String> brute(int A) {          // try all 2^A patterns, keep the good ones
            ArrayList<String> out = new ArrayList<>();
            for (int mask = 0; mask < (1 << A); mask++) {
                if ((mask & (mask >> 1)) != 0) continue; // two neighbouring 1 bits
                StringBuilder sb = new StringBuilder();
                for (int b = A - 1; b >= 0; b--) sb.append((mask >> b) & 1);
                out.add(sb.toString());
            }
            return out;
        }
    }

    // ================= P6 Sensor window: max - min with a TreeMap multiset =================
    static class P6 {
        public ArrayList<Integer> solve(ArrayList<Integer> A, int B) {
            TreeMap<Integer, Integer> count = new TreeMap<>();     // value -> copies in the window
            ArrayList<Integer> ans = new ArrayList<>();
            for (int i = 0; i < A.size(); i++) {
                int x = A.get(i);
                count.put(x, count.getOrDefault(x, 0) + 1);        // reading enters
                if (i >= B) {                                      // reading A[i-B] leaves
                    int old = A.get(i - B);
                    if (count.get(old) == 1) count.remove(old);    // last copy: remove the key
                    else count.put(old, count.get(old) - 1);
                }
                if (i >= B - 1) ans.add(count.lastKey() - count.firstKey()); // full window
            }
            return ans;
        }
        public ArrayList<Integer> brute(ArrayList<Integer> A, int B) {     // O(n*B)
            ArrayList<Integer> ans = new ArrayList<>();
            for (int s = 0; s + B <= A.size(); s++) {
                int mx = Integer.MIN_VALUE, mn = Integer.MAX_VALUE;
                for (int i = s; i < s + B; i++) { mx = Math.max(mx, A.get(i)); mn = Math.min(mn, A.get(i)); }
                ans.add(mx - mn);
            }
            return ans;
        }
        // the trap version: TreeSet loses duplicates
        public ArrayList<Integer> wrongTreeSet(ArrayList<Integer> A, int B) {
            TreeSet<Integer> set = new TreeSet<>(); ArrayList<Integer> ans = new ArrayList<>();
            for (int i = 0; i < A.size(); i++) {
                set.add(A.get(i));
                if (i >= B) set.remove(A.get(i - B));
                if (i >= B - 1) ans.add(set.last() - set.first());
            }
            return ans;
        }
    }

    // ================= P7 Closest ratings: min difference in BST =================
    static class P7 {
        int prev, best;
        boolean hasPrev;
        public int solve(TreeNode A) {
            hasPrev = false;                     // reset fields: the judge may reuse this object
            best = Integer.MAX_VALUE;
            inorder(A);
            return best;
        }
        void inorder(TreeNode node) {
            if (node == null) return;
            inorder(node.left);
            if (hasPrev) best = Math.min(best, node.val - prev);  // sorted order: node.val > prev
            prev = node.val;
            hasPrev = true;
            inorder(node.right);
        }
        public int brute(TreeNode A) {           // all pairs, O(n^2)
            ArrayList<Integer> all = new ArrayList<>();
            collect(A, all);
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < all.size(); i++)
                for (int j = i + 1; j < all.size(); j++)
                    best = Math.min(best, Math.abs(all.get(i) - all.get(j)));
            return best;
        }
        void collect(TreeNode node, ArrayList<Integer> all) {
            if (node == null) return;
            all.add(node.val);
            collect(node.left, all);
            collect(node.right, all);
        }
    }

    // ================= P8 Banned stems: how many dictionary words are prefixes of the query =================
    static class P8 {
        class Node {
            Node[] next = new Node[26];
            int end = 0;                         // how many dictionary words finish exactly here
        }
        public ArrayList<Integer> solve(ArrayList<String> A, ArrayList<String> B) {
            Node root = new Node();
            for (String w : A) {                 // normal trie insert
                Node cur = root;
                for (char ch : w.toCharArray()) {
                    int k = ch - 'a';
                    if (cur.next[k] == null) cur.next[k] = new Node();
                    cur = cur.next[k];
                }
                cur.end++;                       // ++, not = 1: duplicates count
            }
            ArrayList<Integer> ans = new ArrayList<>();
            for (String q : B) {
                Node cur = root;
                int total = 0;
                for (char ch : q.toCharArray()) {
                    cur = cur.next[ch - 'a'];
                    if (cur == null) break;      // no dictionary word goes this far
                    total += cur.end;            // words ending here are prefixes of q
                }
                ans.add(total);
            }
            return ans;
        }
        public ArrayList<Integer> brute(ArrayList<String> A, ArrayList<String> B) {  // O(Q * N * L)
            ArrayList<Integer> ans = new ArrayList<>();
            for (String q : B) {
                int total = 0;
                for (String w : A) if (q.startsWith(w)) total++;
                ans.add(total);
            }
            return ans;
        }
    }

    // ================= P9 Exact change: subsets of distinct coins summing to B =================
    static class P9 {
        public ArrayList<ArrayList<Integer>> solve(ArrayList<Integer> A, int B) {
            ArrayList<Integer> coins = new ArrayList<>(A);
            Collections.sort(coins);                      // sorted: output comes in order + we can stop early
            ArrayList<ArrayList<Integer>> out = new ArrayList<>();
            pick(coins, 0, B, new ArrayList<>(), out);
            return out;
        }
        void pick(ArrayList<Integer> coins, int start, int left, ArrayList<Integer> cur,
                  ArrayList<ArrayList<Integer>> out) {
            if (left == 0) { out.add(new ArrayList<>(cur)); return; }   // add a COPY
            for (int i = start; i < coins.size(); i++) {
                int c = coins.get(i);
                if (c > left) break;                      // sorted: all later coins are too big too
                cur.add(c);                               // choose
                pick(coins, i + 1, left - c, cur, out);   // i + 1: each coin at most once
                cur.remove(cur.size() - 1);               // un-choose
            }
        }
        public ArrayList<ArrayList<Integer>> brute(ArrayList<Integer> A, int B) {   // O(2^n * n)
            ArrayList<Integer> coins = new ArrayList<>(A);
            Collections.sort(coins);
            int n = coins.size();
            ArrayList<ArrayList<Integer>> out = new ArrayList<>();
            for (int mask = 0; mask < (1 << n); mask++) {
                ArrayList<Integer> sub = new ArrayList<>();
                long sum = 0;
                for (int i = 0; i < n; i++)
                    if (((mask >> i) & 1) == 1) { sub.add(coins.get(i)); sum += coins.get(i); }
                if (sum == B) out.add(sub);
            }
            out.sort((x, y) -> {                          // dictionary order of two lists
                for (int i = 0; i < Math.min(x.size(), y.size()); i++)
                    if (!x.get(i).equals(y.get(i))) return Integer.compare(x.get(i), y.get(i));
                return Integer.compare(x.size(), y.size());
            });
            return out;
        }
    }

    // ================= P10 Loyalty points: greater-sum tree (reverse inorder) =================
    static class P10 {
        int running;
        public TreeNode solve(TreeNode A) {
            running = 0;                 // reset: the judge may reuse this object
            visit(A);
            return A;
        }
        void visit(TreeNode node) {      // reverse inorder: right, node, left = big to small
            if (node == null) return;
            visit(node.right);
            running += node.val;         // sum of every value >= node.val
            node.val = running;
            visit(node.left);
        }
        public TreeNode brute(TreeNode A) {   // O(n^2)
            ArrayList<Integer> all = new ArrayList<>();
            collect(A, all);             // copy the ORIGINAL values first
            update(A, all);
            return A;
        }
        void collect(TreeNode node, ArrayList<Integer> all) {
            if (node == null) return;
            all.add(node.val);
            collect(node.left, all);
            collect(node.right, all);
        }
        void update(TreeNode node, ArrayList<Integer> all) {
            if (node == null) return;
            int s = 0;
            for (int v : all) if (v >= node.val) s += v;
            node.val = s;
            update(node.left, all);
            update(node.right, all);
        }
    }

    // ================= P11 Chocolates: stars and bars mod p =================
    static class P11 {
        static final long MOD = 1_000_000_007L;
        public int solve(int A, int B, int C) {
            long left = (long) A - (long) B * C;       // give everyone C first; B*C can be 10^12
            if (left < 0) return 0;                    // not enough chocolates
            int n = (int) (left + B - 1), r = B - 1;   // stars and bars: C(left + B - 1, B - 1)
            long[] fact = new long[n + 1];
            fact[0] = 1;
            for (int i = 1; i <= n; i++) fact[i] = fact[i - 1] * i % MOD;
            long den = fact[r] * fact[n - r] % MOD;
            return (int) (fact[n] * power(den, MOD - 2) % MOD);  // divide = multiply by inverse (Fermat)
        }
        long power(long base, long exp) {              // fast power, O(log exp)
            long result = 1;
            base %= MOD;
            while (exp > 0) {
                if ((exp & 1) == 1) result = result * base % MOD;
                base = base * base % MOD;
                exp >>= 1;
            }
            return result;
        }
        public int brute(int A, int B, int C) {        // DP over children, O(B * A^2)
            long[] ways = new long[A + 1];
            ways[0] = 1;                               // no children yet, 0 used: 1 way
            for (int child = 1; child <= B; child++) {
                long[] next = new long[A + 1];
                for (int s = 0; s <= A; s++)           // chocolates used so far
                    for (int give = C; give <= s; give++)
                        next[s] = (next[s] + ways[s - give]) % MOD;
                ways = next;
            }
            return (int) ways[A];
        }
    }

    // ================= P12 Cable length: sum of distances over all pairs =================
    static class P12 {
        static final long MOD = 1_000_000_007L;
        long total;
        int n;
        public int solve(TreeNode A) {
            n = countNodes(A);
            total = 0;
            size(A);
            return (int) total;
        }
        int countNodes(TreeNode node) {
            return node == null ? 0 : 1 + countNodes(node.left) + countNodes(node.right);
        }
        int size(TreeNode node) {                     // returns the size of this subtree
            if (node == null) return 0;
            int s = 1 + size(node.left) + size(node.right);
            // edge (node -> its parent) is used by s * (n - s) pairs; for the root s = n, adds 0
            total = (total + (long) s * (n - s)) % MOD;
            return s;
        }
        public int brute(TreeNode A) {                // BFS from every node, O(n^2)
            HashMap<TreeNode, ArrayList<TreeNode>> adj = new HashMap<>();
            link(A, null, adj);
            long sum = 0;
            for (TreeNode start : adj.keySet()) {
                HashMap<TreeNode, Integer> dist = new HashMap<>();
                ArrayDeque<TreeNode> q = new ArrayDeque<>();
                dist.put(start, 0);
                q.add(start);
                while (!q.isEmpty()) {
                    TreeNode u = q.poll();
                    for (TreeNode v : adj.get(u))
                        if (!dist.containsKey(v)) { dist.put(v, dist.get(u) + 1); q.add(v); }
                }
                for (int d : dist.values()) sum += d;
            }
            return (int) (sum / 2 % MOD);             // every pair was counted twice
        }
        void link(TreeNode node, TreeNode par, HashMap<TreeNode, ArrayList<TreeNode>> adj) {
            if (node == null) return;
            adj.put(node, new ArrayList<>());
            if (par != null) { adj.get(node).add(par); adj.get(par).add(node); }
            link(node.left, node, adj);
            link(node.right, node, adj);
        }
    }

    // ================= Part B helpers (rapid fire) =================
    // the three methods below are shown verbatim in mock-q1, mock-q7, mock-q13
    static StringBuilder out = new StringBuilder();
    static int calls = 0;
    static void f(int n) { if (n == 0) return; f(n / 2); out.append(n % 2); }
    static int g(int n) { calls++; if (n <= 1) return 1; return g(n - 1) + g(n - 2); }
    static void p(int start, int n, String cur) {
        out.append("[" + cur + "]");
        for (int i = start; i <= n; i++) p(i + 1, n, cur + i);
    }
    // captures what a snippet prints with System.out.println
    static java.io.ByteArrayOutputStream buf = new java.io.ByteArrayOutputStream();
    static java.io.PrintStream realOut = System.out;
    static void capture() { buf.reset(); System.setOut(new java.io.PrintStream(buf, true)); }
    static String released() { System.setOut(realOut); return buf.toString().trim(); }
    static void q8snippet() {
        TreeMap<Integer, Integer> m = new TreeMap<>();
        m.put(null, 1);
    }
    static void q16snippet() {
        TreeSet<Integer> s = new TreeSet<>();
        for (int x : new int[]{3, 1, 4, 1, 5}) s.add(x);
        s.pollFirst(); s.pollFirst();
        System.out.println(s);
    }
    static void q19snippet() {
        TreeMap<Integer, String> m = new TreeMap<>();
        m.put(1, "a"); m.put(3, "c"); m.put(2, "b");
        System.out.println(m.descendingMap());
    }
    static long powMod(long b, long e, long m) { long r = 1; b %= m; while (e > 0) { if ((e & 1) == 1) r = r * b % m; b = b * b % m; e >>= 1; } return r; }
    static long nCr(int n, int r) { long x = 1; for (int i = 1; i <= r; i++) x = x * (n - r + i) / i; return x; }
    static TreeNode lca(TreeNode root, int a, int b) {
        if (root == null || root.val == a || root.val == b) return root;
        TreeNode l = lca(root.left, a, b), r = lca(root.right, a, b);
        if (l != null && r != null) return root;
        return l != null ? l : r;
    }
    static TreeNode deleteNode(TreeNode root, int key) {   // successor version
        if (root == null) return null;
        if (key < root.val) root.left = deleteNode(root.left, key);
        else if (key > root.val) root.right = deleteNode(root.right, key);
        else {
            if (root.left == null) return root.right;
            if (root.right == null) return root.left;
            TreeNode s = root.right; while (s.left != null) s = s.left;
            root.val = s.val;
            root.right = deleteNode(root.right, s.val);
        }
        return root;
    }
    static int trieNodes(String... words) {
        HashSet<String> prefixes = new HashSet<>();
        for (String w : words) for (int i = 1; i <= w.length(); i++) prefixes.add(w.substring(0, i));
        return prefixes.size();
    }

    static ArrayList<Integer> L(Integer... xs) { return new ArrayList<>(Arrays.asList(xs)); }
    static ArrayList<String> S(String... xs) { return new ArrayList<>(Arrays.asList(xs)); }

    public static void main(String[] args) {
        Random rnd = new Random(7);

        // ---- P1 ----
        TreeNode t1 = bst(20, 10, 30, 5, 15, 40);
        P1 p1 = new P1();
        check(p1.solve(t1, 17) == 15, "p1 17");
        check(p1.solve(t1, 3) == -1, "p1 3");
        check(p1.solve(t1, 30) == 30, "p1 30");
        check(p1.solve(t1, 1000) == 40, "p1 big");
        check(p1.solve(null, 5) == -1, "p1 null");
        for (int it = 0; it < 300; it++) {
            TreeNode r = randomBST(rnd, 1 + rnd.nextInt(30), 100); int B = rnd.nextInt(110);
            check(p1.solve(r, B) == p1.brute(r, B), "p1 rand");
        }

        // ---- P2 ----
        P2 p2 = new P2();
        check(p2.solve(20, 4, 6) == 7, "p2 ex1");
        check(20 / 4 + 20 / 6 - 20 / (4 * 6) == 8, "p2 trap B*C gives 8");
        check(p2.solve(1_000_000_000_000_000_000L, 1_000_000_000, 1_000_000_000) == 1_000_000_000L, "p2 ex2");
        check(p2.solve(1, 2, 3) == 0, "p2 small");
        check(p2.solve(1_000_000_000_000_000_000L, 999_999_937, 999_999_929) ==
              1_000_000_000_000_000_000L / 999_999_937 + 1_000_000_000_000_000_000L / 999_999_929
              - 1_000_000_000_000_000_000L / (999_999_937L * 999_999_929L), "p2 big coprime");
        for (int it = 0; it < 300; it++) {
            long A = 1 + rnd.nextInt(500); int B = 1 + rnd.nextInt(30), C = 1 + rnd.nextInt(30);
            check(p2.solve(A, B, C) == p2.brute(A, B, C), "p2 rand");
        }

        // ---- P3 ----
        P3 p3 = new P3();
        check(p3.solve(L(5, 1, 8, 3, 8, 6)).equals(L(-1, 5, -1, 5, -1, 8)), "p3 ex1");
        check(p3.solve(L(7)).equals(L(-1)), "p3 one");
        check(p3.solve(L(3, 3, 3)).equals(L(-1, -1, -1)), "p3 dup");
        for (int it = 0; it < 300; it++) {
            ArrayList<Integer> a = new ArrayList<>(); int n = 1 + rnd.nextInt(20);
            for (int i = 0; i < n; i++) a.add(rnd.nextInt(10));
            check(p3.solve(a).equals(p3.brute(a)), "p3 rand");
        }

        // ---- P4 ----
        TreeNode t4 = new TreeNode(5);
        t4.left = new TreeNode(3); t4.right = new TreeNode(8);
        t4.left.left = new TreeNode(9); t4.left.right = new TreeNode(1);
        t4.left.right.left = new TreeNode(7); t4.right.right = new TreeNode(2);
        P4 p4 = new P4();
        check(p4.solve(t4, 7, 2) == 8, "p4 ex1");
        check(p4.solve(t4, 9, 1) == 9, "p4 ex2");
        check(p4.solve(t4, 7, 7) == 7, "p4 same");
        check(p4.solve(t4, 3, 7) == 7, "p4 ancestor");
        check(p4.brute(t4, 7, 2) == 8 && p4.brute(t4, 9, 1) == 9 && p4.brute(t4, 7, 7) == 7, "p4 brute ex");
        for (int it = 0; it < 300; it++) {
            int n = 1 + rnd.nextInt(25); TreeNode r = randomTree(rnd, n);
            int B = 1 + rnd.nextInt(n), C = 1 + rnd.nextInt(n);
            check(p4.solve(r, B, C) == p4.brute(r, B, C), "p4 rand");
        }

        // ---- P5 ----
        P5 p5 = new P5();
        check(p5.solve(3).equals(S("000", "001", "010", "100", "101")), "p5 ex1");
        check(p5.solve(1).equals(S("0", "1")), "p5 one");
        for (int a = 1; a <= 15; a++) check(p5.solve(a).equals(p5.brute(a)), "p5 vs brute " + a);
        check(p5.solve(20).size() == 17711, "p5 count fib(22)");

        // ---- P6 ----
        P6 p6 = new P6();
        check(p6.solve(L(4, 2, 12, 3, 8), 3).equals(L(10, 10, 9)), "p6 ex1");
        check(p6.solve(L(5, 5, 1, 5), 2).equals(L(0, 4, 4)), "p6 ex2");
        check(p6.wrongTreeSet(L(5, 5, 1, 5), 2).equals(L(0, 0, 0)), "p6 trap");
        check(p6.solve(L(9), 1).equals(L(0)), "p6 one");
        for (int it = 0; it < 300; it++) {
            ArrayList<Integer> a = new ArrayList<>(); int n = 1 + rnd.nextInt(25);
            for (int i = 0; i < n; i++) a.add(1 + rnd.nextInt(6));
            int B = 1 + rnd.nextInt(n);
            check(p6.solve(a, B).equals(p6.brute(a, B)), "p6 rand");
        }

        // ---- P7 ----
        P7 p7 = new P7();
        TreeNode t7 = bst(40, 20, 70, 35, 50);
        check(p7.solve(t7) == 5, "p7 ex1");
        check(p7.solve(bst(1, 1000000000)) == 999999999, "p7 two");
        check(p7.solve(t7) == 5, "p7 reuse object");
        for (int it = 0; it < 300; it++) {
            TreeNode r = randomBST(rnd, 2 + rnd.nextInt(30), 200);
            check(p7.solve(r) == p7.brute(r), "p7 rand");
        }

        // ---- P8 ----
        P8 p8 = new P8();
        check(p8.solve(S("a", "ab", "abc", "b", "ab"), S("abcd", "ab", "ba", "c")).equals(L(4, 3, 1, 0)), "p8 ex1");
        check(p8.solve(S("cat"), S("ca", "cat", "cats")).equals(L(0, 1, 1)), "p8 ex2");
        String al = "ab";
        for (int it = 0; it < 300; it++) {
            ArrayList<String> A = new ArrayList<>(), B = new ArrayList<>();
            for (int i = 0; i < 1 + rnd.nextInt(8); i++) { StringBuilder sb = new StringBuilder(); for (int k = 0; k < 1 + rnd.nextInt(4); k++) sb.append(al.charAt(rnd.nextInt(2))); A.add(sb.toString()); }
            for (int i = 0; i < 1 + rnd.nextInt(8); i++) { StringBuilder sb = new StringBuilder(); for (int k = 0; k < 1 + rnd.nextInt(5); k++) sb.append(al.charAt(rnd.nextInt(2))); B.add(sb.toString()); }
            check(p8.solve(A, B).equals(p8.brute(A, B)), "p8 rand");
        }

        // ---- P9 ----
        P9 p9 = new P9();
        ArrayList<ArrayList<Integer>> e9 = new ArrayList<>(); e9.add(L(2, 3, 5)); e9.add(L(3, 7));
        check(p9.solve(L(6, 2, 7, 3, 5), 10).equals(e9), "p9 ex1");
        check(p9.solve(L(4), 3).isEmpty(), "p9 ex2");
        for (int it = 0; it < 200; it++) {
            TreeSet<Integer> ds = new TreeSet<>(); int n = 1 + rnd.nextInt(12);
            while (ds.size() < n) ds.add(1 + rnd.nextInt(30));
            ArrayList<Integer> a = new ArrayList<>(ds); Collections.shuffle(a, rnd);
            int B = 1 + rnd.nextInt(60);
            check(p9.solve(a, B).equals(p9.brute(a, B)), "p9 rand");
        }

        // ---- P10 ----
        P10 p10 = new P10();
        TreeNode t10 = p10.solve(bst(4, 2, 6, 1, 3, 7));
        check(preList(t10).equals(L(17, 22, 23, 20, 13, 7)), "p10 ex1 preorder");
        check(p10.solve(bst(5)).val == 5, "p10 one (reused object)");
        check(p10.solve(null) == null, "p10 null");
        for (int it = 0; it < 300; it++) {
            TreeNode r = randomBST(rnd, 1 + rnd.nextInt(30), 500);
            TreeNode c = copy(r);
            check(same(p10.solve(r), p10.brute(c)), "p10 rand");
        }

        // ---- P11 ----
        P11 p11 = new P11();
        check(p11.solve(5, 2, 1) == 4, "p11 ex1");
        check(p11.solve(10, 3, 4) == 0, "p11 ex2");
        check(p11.solve(10, 3, 2) == 15, "p11 C(6,2)");
        check(p11.solve(1_000_000, 1_000_000, 1_000_000) == 0, "p11 overflow guard");
        check(p11.solve(1_000_000, 1_000_000, 1) == 1, "p11 exactly one each");
        check(p11.solve(7, 1, 0) == 1, "p11 one child");
        for (int A = 1; A <= 40; A++) for (int B = 1; B <= 6; B++) for (int C = 0; C <= 4; C++)
            check(p11.solve(A, B, C) == p11.brute(A, B, C), "p11 vs brute " + A + " " + B + " " + C);
        // large: compare with a slow but exact nCr mod via Pascal row is too big; check symmetry instead
        check(p11.solve(1_000_000, 3, 0) == (int) ((1_000_001L * 1_000_002L / 2) % P11.MOD), "p11 large C(n+2,2)");

        // ---- P12 ----
        P12 p12 = new P12();
        TreeNode t12 = new TreeNode(1); t12.left = new TreeNode(2); t12.right = new TreeNode(3); t12.left.left = new TreeNode(4);
        check(p12.solve(t12) == 10, "p12 ex1");
        check(p12.solve(new TreeNode(1)) == 0, "p12 one");
        check(p12.solve(null) == 0, "p12 null");
        for (int it = 0; it < 200; it++) {
            TreeNode r = randomTree(rnd, 1 + rnd.nextInt(40));
            check(p12.solve(r) == p12.brute(r), "p12 rand");
        }
        // path of 2000 nodes: sum of distances = C(n+1,3)
        TreeNode chain = new TreeNode(0), cur = chain;
        for (int i = 1; i < 2000; i++) { cur.right = new TreeNode(i); cur = cur.right; }
        check(p12.solve(chain) == (int) (2001L * 2000 * 1999 / 6 % P12.MOD), "p12 chain");

        // ================= Part B: rapid fire answers (ids mock-q1..mock-q20) =================
        out.setLength(0); f(13); check(out.toString().equals("1101"), "q1 " + out);
        TreeSet<Integer> s2 = new TreeSet<>(List.of(10, 20, 30, 40));
        check(s2.floor(25) == 20 && s2.higher(40) == null && s2.ceiling(30) == 30, "q2");
        check(powMod(3, 5, 7) == 5 && (3 * 5) % 7 == 1, "q3");
        TreeNode t4b = bst(50, 30, 70, 20, 40, 60, 80, 35);
        check(preList(t4b).equals(L(50, 30, 20, 40, 35, 70, 60, 80)), "q4");
        List<Integer> post4 = new ArrayList<>(); post(t4b, post4);
        check(post4.equals(L(20, 35, 40, 30, 60, 80, 70, 50)), "q4 distractor = postorder");
        check(trieNodes("car", "cart", "care", "dog") == 8, "q5");
        TreeNode t6 = new TreeNode(1);
        t6.left = new TreeNode(2); t6.right = new TreeNode(3);
        t6.left.left = new TreeNode(4); t6.left.right = new TreeNode(5); t6.right.right = new TreeNode(6);
        t6.left.right.left = new TreeNode(7); t6.left.right.right = new TreeNode(8);
        check(lca(t6, 7, 4).val == 2 && lca(t6, 5, 8).val == 5, "q6");
        calls = 0; int gv = g(5); check(calls == 15 && gv == 8, "q7 calls=" + calls);
        boolean npe = false;
        try { q8snippet(); } catch (NullPointerException e) { npe = true; }
        check(npe, "q8 null key NPE");
        int ways9 = 0; for (int a = 0; a <= 10; a++) for (int b = 0; a + b <= 10; b++) ways9++;
        check(nCr(12, 2) == 66 && ways9 == 66, "q9");
        int atLeastOne = 0; for (int a = 1; a <= 10; a++) for (int b = 1; a + b <= 9; b++) atLeastOne++;
        check(nCr(9, 2) == 36 && atLeastOne == 36, "q9 distractor 36");
        TreeNode sk = null; for (int i = 1; i <= 50; i++) sk = insert(sk, i);
        int h = 0; for (TreeNode x = sk; x != null; x = x.right) h++;
        check(h == 50, "q10 skewed height = n");
        check((-7) % 3 == -1 && ((-7) % 3 + 3) % 3 == 2, "q11");
        TreeSet<Integer> s12 = new TreeSet<>(List.of(5, 10, 15, 20, 25));
        check((s12.headSet(15) + " " + s12.tailSet(15)).equals("[5, 10] [15, 20, 25]"), "q12");
        out.setLength(0); p(1, 3, "");
        check(out.toString().equals("[][1][12][123][13][2][23][3]"), "q13 " + out);
        TreeNode t14 = deleteNode(bst(50, 30, 70, 20, 40, 60, 80, 35), 50);
        check(preList(t14).equals(L(60, 30, 20, 40, 35, 70, 80)), "q14 " + preList(t14));
        // predecessor version (distractor): 40 to the root, 35 takes 40's place
        TreeNode pr = new TreeNode(40); pr.left = new TreeNode(30); pr.left.left = new TreeNode(20); pr.left.right = new TreeNode(35);
        pr.right = new TreeNode(70); pr.right.left = new TreeNode(60); pr.right.right = new TreeNode(80);
        check(preList(pr).equals(L(40, 30, 20, 35, 70, 60, 80)), "q14 distractor");
        check(powMod(3, 200, 13) == 9 && powMod(3, 8, 13) == 9 && 200 % 12 == 8, "q15");
        capture(); q16snippet(); String o16 = released();
        check(o16.equals("[4, 5]"), "q16 " + o16);
        check(trieNodes("abc", "def", "ghi") == 9, "q17 N*L nodes when nothing is shared");
        List<Integer> po = new ArrayList<>(); post(bst(8, 3, 10, 1, 6, 14, 4, 7, 13), po);
        check(po.equals(L(1, 4, 7, 6, 3, 13, 14, 10, 8)), "q18 " + po);
        capture(); q19snippet(); String o19 = released();
        check(o19.equals("{3=c, 2=b, 1=a}"), "q19 " + o19);
        TreeMap<Integer, String> m20 = new TreeMap<>(); m20.put(10, "x"); m20.put(20, "y"); m20.put(30, "z");
        check((m20.headMap(20).size() + " " + m20.tailMap(20).size()).equals("1 2"), "q20");

        System.out.println("ALL PASS");
    }
}
