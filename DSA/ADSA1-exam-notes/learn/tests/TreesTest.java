import java.util.*;

/**
 * Tested code for learn/parts/40-trees.html (Module 4 BST, Module 5 LCA).
 * Lines between "// @snip NAME" and "// @end" are copied into the HTML as-is (minus "static").
 * Run from the ADSA1-exam-notes folder:  java learn/tests/TreesTest.java
 */
public class TreesTest {

    static class TreeNode { int val; TreeNode left, right; TreeNode(int x){val=x;} }

    static void check(boolean c, String m){ if(!c) throw new AssertionError(m); }

    // ---------- helpers (not shown in the HTML) ----------

    /** Build a binary tree from a level-order array; -1 means "no node here". */
    static TreeNode build(int... a) {
        if (a.length == 0 || a[0] == -1) return null;
        TreeNode root = new TreeNode(a[0]);
        ArrayDeque<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        int i = 1;
        while (!q.isEmpty() && i < a.length) {
            TreeNode n = q.poll();
            if (i < a.length && a[i] != -1) { n.left = new TreeNode(a[i]); q.add(n.left); }
            i++;
            if (i < a.length && a[i] != -1) { n.right = new TreeNode(a[i]); q.add(n.right); }
            i++;
        }
        return root;
    }

    /** Build a BST by inserting the values in the given order. */
    static TreeNode bstOf(int... vals) {
        TreeNode r = null;
        for (int v : vals) r = insert(r, v);
        return r;
    }

    /** Recursive inorder, used only to check answers on small trees. */
    static List<Integer> inorder(TreeNode n) {
        List<Integer> out = new ArrayList<>();
        inorderInto(n, out);
        return out;
    }
    static void inorderInto(TreeNode n, List<Integer> out) {
        if (n == null) return;
        inorderInto(n.left, out); out.add(n.val); inorderInto(n.right, out);
    }

    /** Find the node with value v anywhere in the tree (DFS). */
    static TreeNode find(TreeNode n, int v) {
        if (n == null || n.val == v) return n;
        TreeNode l = find(n.left, v);
        return l != null ? l : find(n.right, v);
    }

    static List<Integer> list(Integer... v) { return Arrays.asList(v); }

    // =====================================================================
    // MODULE 4 — BST
    // =====================================================================

    // @snip search
    static TreeNode search(TreeNode root, int key) {
        TreeNode cur = root;
        while (cur != null && cur.val != key) {
            cur = (key < cur.val) ? cur.left : cur.right;  // throw away the other half
        }
        return cur;                                        // null means "not in the tree"
    }
    // @end

    // @snip insert
    static TreeNode insert(TreeNode root, int val) {
        TreeNode node = new TreeNode(val);
        if (root == null) return node;                     // empty tree: new node is the root
        TreeNode cur = root;
        while (true) {
            if (val < cur.val) {                           // belongs on the left
                if (cur.left == null) { cur.left = node; break; }
                cur = cur.left;
            } else if (val > cur.val) {                    // belongs on the right
                if (cur.right == null) { cur.right = node; break; }
                cur = cur.right;
            } else break;                                  // duplicate: ignore (state your policy!)
        }
        return root;
    }
    // @end

    // @snip minmax
    static int minValue(TreeNode root) {                   // root must not be null
        TreeNode cur = root;
        while (cur.left != null) cur = cur.left;           // keep going left
        return cur.val;
    }
    static int maxValue(TreeNode root) {
        TreeNode cur = root;
        while (cur.right != null) cur = cur.right;         // keep going right
        return cur.val;
    }
    // @end

    // @snip closest
    static int closest(TreeNode root, int x) {             // root must not be null
        int best = root.val;                               // best answer seen so far
        TreeNode cur = root;
        while (cur != null) {
            long d = Math.abs((long) cur.val - x);         // long: no overflow on big gaps
            long bd = Math.abs((long) best - x);
            if (d < bd || (d == bd && cur.val < best)) best = cur.val;  // tie: smaller wins
            if (x < cur.val) cur = cur.left;               // answer can only improve on the left
            else if (x > cur.val) cur = cur.right;         // ... or on the right
            else return cur.val;                           // exact match: cannot do better
        }
        return best;
    }
    // @end

    // @snip wrongcheck
    // WRONG: only compares a node with its own children
    static boolean childrenOnlyCheck(TreeNode n) {
        if (n == null) return true;
        if (n.left != null && n.left.val >= n.val) return false;
        if (n.right != null && n.right.val <= n.val) return false;
        return childrenOnlyCheck(n.left) && childrenOnlyCheck(n.right);
    }
    // @end

    // @snip validate
    static boolean isValidBST(TreeNode root) {
        return valid(root, Long.MIN_VALUE, Long.MAX_VALUE);   // long, so Integer.MIN/MAX values still fit
    }
    // every value in this subtree must lie strictly between lo and hi
    static boolean valid(TreeNode node, long lo, long hi) {
        if (node == null) return true;                     // empty tree is a BST
        if (node.val <= lo || node.val >= hi) return false;
        return valid(node.left, lo, node.val)              // left side: new upper bound = my value
            && valid(node.right, node.val, hi);            // right side: new lower bound = my value
    }
    // @end

    // @snip delete
    static TreeNode delete(TreeNode root, int key) {
        if (root == null) return null;                     // key not found: nothing changes
        if (key < root.val) root.left = delete(root.left, key);
        else if (key > root.val) root.right = delete(root.right, key);
        else {                                             // this is the node to remove
            if (root.left == null) return root.right;      // case 1 and 2: 0 or 1 child,
            if (root.right == null) return root.left;      //   the child takes my place
            TreeNode succ = root.right;                    // case 3: two children
            while (succ.left != null) succ = succ.left;    //   successor = smallest on my right
            root.val = succ.val;                           //   copy its value into me
            root.right = delete(root.right, succ.val);     //   delete it (it has no left child)
        }
        return root;
    }
    // @end

    // @snip iterInorder
    static List<Integer> inorderIterative(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        ArrayDeque<TreeNode> st = new ArrayDeque<>();      // our own stack, no recursion
        TreeNode cur = root;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) { st.push(cur); cur = cur.left; }  // 1. go left as far as possible
            cur = st.pop();                                // 2. smallest node not yet visited
            out.add(cur.val);                              // 3. VISIT it (do your work here)
            cur = cur.right;                               // 4. then handle its right subtree
        }
        return out;
    }
    // @end

    // @snip kthLargest
    static int kthLargest(TreeNode root, int k) {
        ArrayDeque<TreeNode> st = new ArrayDeque<>();
        TreeNode cur = root;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) { st.push(cur); cur = cur.right; }  // mirror: go RIGHT first
            cur = st.pop();                                // values now come out largest first
            if (--k == 0) return cur.val;                  // the k-th one popped is the answer
            cur = cur.left;
        }
        return -1;                                         // tree has fewer than k nodes
    }
    // @end

    // @snip iterator
    static class BSTIterator {
        private final ArrayDeque<TreeNode> st = new ArrayDeque<>();
        BSTIterator(TreeNode root) { pushLeft(root); }
        private void pushLeft(TreeNode n) {                // step 1 of the template
            while (n != null) { st.push(n); n = n.left; }
        }
        boolean hasNext() { return !st.isEmpty(); }
        int next() {                                       // steps 2-4 of the template
            TreeNode n = st.pop();
            pushLeft(n.right);
            return n.val;
        }
    }
    // @end

    // @snip morris
    static List<Integer> morrisInorder(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        TreeNode cur = root;
        while (cur != null) {
            if (cur.left == null) {                        // nothing on the left:
                out.add(cur.val);                          //   visit, then go right
                cur = cur.right;
            } else {
                TreeNode pre = cur.left;                   // inorder predecessor of cur =
                while (pre.right != null && pre.right != cur) pre = pre.right;  // rightmost on the left
                if (pre.right == null) {                   // first time here:
                    pre.right = cur;                       //   build a thread back to cur
                    cur = cur.left;
                } else {                                   // second time (came back by the thread):
                    pre.right = null;                      //   remove the thread (tree restored)
                    out.add(cur.val);
                    cur = cur.right;
                }
            }
        }
        return out;
    }
    // @end

    // @snip fromSorted
    static TreeNode fromSorted(int[] a, int lo, int hi) {  // call fromSorted(a, 0, a.length - 1)
        if (lo > hi) return null;
        int mid = lo + (hi - lo) / 2;                      // middle element becomes the root
        TreeNode node = new TreeNode(a[mid]);
        node.left = fromSorted(a, lo, mid - 1);            // smaller half on the left
        node.right = fromSorted(a, mid + 1, hi);           // bigger half on the right
        return node;
    }
    // @end

    // @snip countRange
    static int countInRange(TreeNode node, int lo, int hi) {
        if (node == null) return 0;
        if (node.val < lo) return countInRange(node.right, lo, hi);  // me + my left side too small
        if (node.val > hi) return countInRange(node.left, lo, hi);   // me + my right side too big
        return 1 + countInRange(node.left, lo, hi)                   // I am inside: count me,
                 + countInRange(node.right, lo, hi);                 //   both sides may have more
    }
    // @end

    // @snip tuple
    static long bestSum;
    static long maxSumBST(TreeNode root) {
        bestSum = 0;                                       // empty subtree counts as sum 0
        info(root);
        return bestSum;
    }
    // returns {isBST (1/0), min value, max value, sum} for the subtree at node
    static long[] info(TreeNode node) {
        if (node == null) return new long[]{1, Long.MAX_VALUE, Long.MIN_VALUE, 0};
        long[] L = info(node.left), R = info(node.right); // ask the children first (postorder)
        if (L[0] == 1 && R[0] == 1 && L[2] < node.val && node.val < R[1]) {
            long sum = L[3] + R[3] + node.val;             // whole subtree is a BST
            bestSum = Math.max(bestSum, sum);
            return new long[]{1, Math.min(L[1], node.val), Math.max(R[2], node.val), sum};
        }
        return new long[]{0, 0, 0, 0};                     // not a BST, so no ancestor is either
    }
    // @end

    // ---------- Module 4 worked examples ----------

    // @snip floorCeil
    // largest value <= x, or -1 if there is none
    static int floorBST(TreeNode root, int x) {
        int best = -1;
        TreeNode cur = root;
        while (cur != null) {
            if (cur.val == x) return x;                    // exact hit
            if (cur.val < x) { best = cur.val; cur = cur.right; }  // fits: remember, try bigger
            else cur = cur.left;                           // too big: go smaller
        }
        return best;
    }
    // smallest value >= x, or -1 if there is none
    static int ceilBST(TreeNode root, int x) {
        int best = -1;
        TreeNode cur = root;
        while (cur != null) {
            if (cur.val == x) return x;
            if (cur.val > x) { best = cur.val; cur = cur.left; }   // fits: remember, try smaller
            else cur = cur.right;                          // too small: go bigger
        }
        return best;
    }
    // @end

    // @snip successor
    // smallest value strictly greater than x (x need not be in the tree), -1 if none
    static int inorderSuccessor(TreeNode root, int x) {
        int best = -1;
        TreeNode cur = root;
        while (cur != null) {
            if (cur.val > x) { best = cur.val; cur = cur.left; }   // candidate; look for a smaller one
            else cur = cur.right;                          // <= x is never the answer
        }
        return best;
    }
    // @end

    // @snip predecessor
    static int inorderPredecessor(TreeNode root, int x) {  // largest value strictly less than x
        int best = -1;
        TreeNode cur = root;
        while (cur != null) {
            if (cur.val < x) { best = cur.val; cur = cur.right; }
            else cur = cur.left;
        }
        return best;
    }
    // @end

    // @snip trim
    static TreeNode trim(TreeNode node, int L, int R) {
        if (node == null) return null;
        if (node.val < L) return trim(node.right, L, R);   // drop me and my left side
        if (node.val > R) return trim(node.left, L, R);    // drop me and my right side
        node.left = trim(node.left, L, R);                 // I stay: fix both sides
        node.right = trim(node.right, L, R);
        return node;
    }
    // @end

    // @snip greaterSum
    static long running;                                   // sum of everything visited so far
    static TreeNode greaterSumTree(TreeNode root) {
        running = 0;
        reverseInorder(root);
        return root;
    }
    static void reverseInorder(TreeNode node) {            // right, node, left = big to small
        if (node == null) return;
        reverseInorder(node.right);                        // all bigger values first
        running += node.val;                               // add my original value
        node.val = (int) running;                          // my new value = sum of all >= me
        reverseInorder(node.left);
    }
    // @end

    // @snip sameValues
    static boolean sameValues(TreeNode a, TreeNode b) {
        BSTIterator x = new BSTIterator(a), y = new BSTIterator(b);
        while (x.hasNext() && y.hasNext()) {
            if (x.next() != y.next()) return false;        // first difference in sorted order
        }
        return !x.hasNext() && !y.hasNext();               // both must run out together
    }
    // @end

    // quiz helper (m4): output prediction
    // @snip quizG
    static int g(TreeNode n, int x) {
        int ans = -1;
        while (n != null) {
            if (n.val > x) { ans = n.val; n = n.left; }
            else n = n.right;
        }
        return ans;
    }
    // @end

    // =====================================================================
    // MODULE 5 — LCA
    // =====================================================================

    // @snip lca
    static TreeNode lca(TreeNode node, int a, int b) {    // assumes a and b BOTH exist
        if (node == null) return null;                     // fell off the tree: nothing here
        if (node.val == a || node.val == b) return node;   // found one of them: report it up
        TreeNode left = lca(node.left, a, b);              // ask the left child
        TreeNode right = lca(node.right, a, b);            // ask the right child
        if (left != null && right != null) return node;    // one on each side: I am the LCA
        return (left != null) ? left : right;              // pass up whatever was found (or null)
    }
    // @end

    // @snip lcaSafe
    static int found;                                      // how many of a, b we have seen
    static TreeNode lcaCount(TreeNode node, int a, int b) {
        if (node == null) return null;
        TreeNode left = lcaCount(node.left, a, b);         // children FIRST: never stop early,
        TreeNode right = lcaCount(node.right, a, b);       //   so every node gets checked
        if (node.val == a || node.val == b) { found++; return node; }
        if (left != null && right != null) return node;
        return (left != null) ? left : right;
    }
    static int lcaOrMinusOne(TreeNode root, int a, int b) {
        found = 0;
        TreeNode ans = lcaCount(root, a, b);
        int need = (a == b) ? 1 : 2;                       // a == b: only one node to find
        return (found == need) ? ans.val : -1;             // -1 if a or b is missing
    }
    // @end

    // @snip lcaBST
    static TreeNode lcaBST(TreeNode root, int a, int b) {
        TreeNode cur = root;
        while (cur != null) {
            if (a < cur.val && b < cur.val) cur = cur.left;         // both on the left
            else if (a > cur.val && b > cur.val) cur = cur.right;   // both on the right
            else return cur;                               // they split here (or cur is one of them)
        }
        return null;                                       // empty tree
    }
    // @end

    // @snip paths
    // fills path with root..target; returns false if target is not in the tree
    static boolean pathTo(TreeNode node, int target, List<TreeNode> path) {
        if (node == null) return false;
        path.add(node);                                    // choose: put me on the path
        if (node.val == target) return true;
        if (pathTo(node.left, target, path) || pathTo(node.right, target, path)) return true;
        path.remove(path.size() - 1);                      // un-choose: target is not below me
        return false;
    }
    static int lcaByPaths(TreeNode root, int a, int b) {
        List<TreeNode> pa = new ArrayList<>(), pb = new ArrayList<>();
        if (!pathTo(root, a, pa) || !pathTo(root, b, pb)) return -1;   // one is missing
        int i = 0;
        while (i < pa.size() && i < pb.size() && pa.get(i) == pb.get(i)) i++;  // common prefix
        return pa.get(i - 1).val;                          // last node both paths share
    }
    // @end

    // @snip depth
    static int depth(TreeNode node, int target, int d) {  // call depth(root, x, 0); -1 if absent
        if (node == null) return -1;
        if (node.val == target) return d;
        int l = depth(node.left, target, d + 1);
        if (l != -1) return l;                             // found on the left: done
        return depth(node.right, target, d + 1);
    }
    // @end

    // @snip parents
    static void fillParents(TreeNode node, TreeNode par, Map<TreeNode, TreeNode> parent) {
        if (node == null) return;
        parent.put(node, par);                             // root gets parent null
        fillParents(node.left, node, parent);
        fillParents(node.right, node, parent);
    }
    // same idea as "where do two linked lists meet": walk up, then swap starts
    static TreeNode lcaWithParents(TreeNode p, TreeNode q, Map<TreeNode, TreeNode> parent) {
        TreeNode x = p, y = q;
        while (x != y) {
            x = (x == null) ? q : parent.get(x);           // past the root? restart from the other node
            y = (y == null) ? p : parent.get(y);
        }
        return x;                                          // both walked the same total length
    }
    // @end

    // @snip pairs
    static long c2(long s) { return s * (s - 1) / 2; }    // ways to pick 2 from s
    // pairs.get(u) = number of pairs {x, y}, x != y, whose LCA is u
    static long sizeAndPairs(TreeNode node, Map<TreeNode, Long> pairs) {
        if (node == null) return 0;
        long l = sizeAndPairs(node.left, pairs);           // size of left subtree
        long r = sizeAndPairs(node.right, pairs);          // size of right subtree
        long size = l + r + 1;
        pairs.put(node, c2(size) - c2(l) - c2(r));         // all pairs here minus pairs fully inside a child
        return size;
    }
    // @end

    // @snip pathSumK
    static int countPaths(TreeNode root, long K) {        // downward paths with sum K
        Map<Long, Integer> seen = new HashMap<>();         // prefix sum -> how many times on current path
        seen.put(0L, 1);                                   // empty prefix: lets a path start at the root
        return countFrom(root, 0, K, seen);
    }
    static int countFrom(TreeNode node, long sum, long K, Map<Long, Integer> seen) {
        if (node == null) return 0;
        sum += node.val;                                   // sum of root..node
        int count = seen.getOrDefault(sum - K, 0);         // paths ending at node with sum K
        seen.merge(sum, 1, Integer::sum);                  // add me for my descendants
        count += countFrom(node.left, sum, K, seen) + countFrom(node.right, sum, K, seen);
        seen.merge(sum, -1, Integer::sum);                 // UNDO before going back up
        return count;
    }
    // @end

    // ---------- Module 5 worked examples ----------

    // @snip distance
    static int distance(TreeNode root, int a, int b) {
        int da = depth(root, a, 0), db = depth(root, b, 0);
        if (da == -1 || db == -1) return -1;               // check existence first
        TreeNode m = lca(root, a, b);                      // safe now: both exist
        return da + db - 2 * depth(root, m.val, 0);
    }
    // @end

    // @snip rootSum
    // sum of values on the path root..target, or Long.MIN_VALUE if target is absent
    static long rootSum(TreeNode node, int target, long acc) {
        if (node == null) return Long.MIN_VALUE;
        acc += node.val;
        if (node.val == target) return acc;
        long l = rootSum(node.left, target, acc);
        if (l != Long.MIN_VALUE) return l;
        return rootSum(node.right, target, acc);
    }
    static long pathSumBetween(TreeNode root, int a, int b) {  // both must exist
        TreeNode m = lca(root, a, b);
        return rootSum(root, a, 0) + rootSum(root, b, 0) - 2 * rootSum(root, m.val, 0) + m.val;
    }
    // @end

    // @snip ancestorDiff
    static int maxAncestorDiff(TreeNode root) {
        if (root == null) return 0;
        return walk(root, root.val, root.val);
    }
    // lo / hi = smallest / largest value on the path from the root down to here
    static int walk(TreeNode node, int lo, int hi) {
        if (node == null) return hi - lo;                  // path ended: its best gap
        lo = Math.min(lo, node.val);
        hi = Math.max(hi, node.val);
        return Math.max(walk(node.left, lo, hi), walk(node.right, lo, hi));
    }
    // @end

    // @snip lcaMany
    static int lcaOfThree(TreeNode root, int a, int b, int c) {    // all three exist
        TreeNode ab = lca(root, a, b);
        return lca(root, ab.val, c).val;                   // LCA(a, b, c) = LCA(LCA(a, b), c)
    }
    // one pass for any number of targets (all must exist)
    static TreeNode lcaOfSet(TreeNode node, Set<Integer> targets) {
        if (node == null || targets.contains(node.val)) return node;
        TreeNode left = lcaOfSet(node.left, targets);
        TreeNode right = lcaOfSet(node.right, targets);
        if (left != null && right != null) return node;
        return (left != null) ? left : right;
    }
    // @end

    // @snip distanceK
    static List<Integer> distanceK(TreeNode root, int target, int K) {
        Map<TreeNode, TreeNode> parent = new HashMap<>();
        fillParents(root, null, parent);                   // now every node knows its parent
        TreeNode start = null;
        for (TreeNode n : parent.keySet()) if (n.val == target) start = n;
        List<Integer> out = new ArrayList<>();
        if (start == null) return out;                     // target not in tree
        ArrayDeque<TreeNode> q = new ArrayDeque<>();
        Set<TreeNode> seen = new HashSet<>();
        q.add(start); seen.add(start);
        for (int d = 0; d < K && !q.isEmpty(); d++) {      // BFS one level (one step) at a time
            for (int s = q.size(); s > 0; s--) {
                TreeNode n = q.poll();
                for (TreeNode nb : new TreeNode[]{n.left, n.right, parent.get(n)}) {  // 3 neighbours
                    if (nb != null && seen.add(nb)) q.add(nb);  // add() is false if already seen
                }
            }
        }
        for (TreeNode n : q) out.add(n.val);               // what is left = exactly K steps away
        Collections.sort(out);
        return out;
    }
    // @end

    // quiz helper (m5): output prediction
    // @snip quizH
    static int h(TreeNode node, int a, int b) {
        if (node == null) return -1;
        if (node.val == a || node.val == b) return node.val;
        int l = h(node.left, a, b);
        if (l != -1) return l;
        return h(node.right, a, b);
    }
    // @end

    // =====================================================================
    // TESTS
    // =====================================================================
    public static void main(String[] args) {
        //        50
        //      /    \
        //    30      70
        //   /  \    /  \
        //  20  40  60  80
        TreeNode b = bstOf(50, 30, 70, 20, 40, 60, 80);
        check(inorder(b).equals(list(20, 30, 40, 50, 60, 70, 80)), "bstOf/inorder");
        check(inorderIterative(b).equals(list(20, 30, 40, 50, 60, 70, 80)), "iter inorder");
        check(inorderIterative(null).isEmpty(), "iter inorder null");
        check(morrisInorder(b).equals(list(20, 30, 40, 50, 60, 70, 80)), "morris");
        check(inorder(b).equals(list(20, 30, 40, 50, 60, 70, 80)), "morris restored tree");
        check(morrisInorder(null).isEmpty(), "morris null");
        TreeNode lvl = build(50, 30, 70, 20, 40, 60, 80);
        check(inorder(lvl).equals(inorder(b)), "build level order");
        check(build() == null, "build empty");
        check(build(-1) == null, "build -1");

        // search / insert / min / max
        check(search(b, 60) != null && search(b, 60).val == 60, "search hit");
        check(search(b, 65) == null, "search miss");
        check(search(null, 1) == null, "search null");
        TreeNode d = bstOf(5, 5, 5);
        check(inorder(d).equals(list(5)), "duplicates ignored");
        check(minValue(b) == 20 && maxValue(b) == 80, "min max");
        TreeNode one = bstOf(7);
        check(minValue(one) == 7 && maxValue(one) == 7, "min max n=1");

        // closest
        check(closest(b, 44) == 40, "closest 44");
        check(closest(b, 46) == 50, "closest 46");
        check(closest(b, 45) == 40, "closest tie -> smaller");
        check(closest(b, 1000) == 80, "closest big");
        check(closest(b, -5) == 20, "closest small");
        check(closest(b, 70) == 70, "closest exact");
        check(closest(bstOf(Integer.MAX_VALUE, Integer.MIN_VALUE), 0) == Integer.MAX_VALUE, "closest overflow-safe");
        check(closest(bstOf(Integer.MAX_VALUE, Integer.MIN_VALUE), -1) == Integer.MIN_VALUE, "closest extreme");

        // validate
        //      10
        //     /  \
        //    5    15
        //        /  \
        //       6    20
        TreeNode bad = build(10, 5, 15, -1, -1, 6, 20);
        check(childrenOnlyCheck(bad), "children-only check is fooled");
        check(!isValidBST(bad), "bounds check catches it");
        check(isValidBST(b), "valid b");
        check(isValidBST(null), "valid null");
        check(isValidBST(build(Integer.MIN_VALUE)), "valid MIN single");
        check(isValidBST(build(Integer.MAX_VALUE)), "valid MAX single");
        check(isValidBST(bstOf(0, Integer.MIN_VALUE, Integer.MAX_VALUE)), "valid extremes");
        check(!isValidBST(build(5, 5)), "dup on left invalid (strict)");
        check(!isValidBST(build(5, -1, 5)), "dup on right invalid (strict)");

        // delete
        TreeNode del = bstOf(50, 30, 70, 20, 40, 60, 80);
        del = delete(del, 20); // leaf
        check(inorder(del).equals(list(30, 40, 50, 60, 70, 80)) && isValidBST(del), "delete leaf");
        del = delete(del, 30); // one child
        check(inorder(del).equals(list(40, 50, 60, 70, 80)) && isValidBST(del), "delete one child");
        del = delete(del, 50); // two children (root)
        check(inorder(del).equals(list(40, 60, 70, 80)) && del.val == 60 && isValidBST(del), "delete two children");
        del = delete(del, 999);
        check(inorder(del).equals(list(40, 60, 70, 80)), "delete missing");
        check(delete(bstOf(1), 1) == null, "delete only node");
        check(delete(null, 3) == null, "delete null");

        // kth largest + iterator
        check(kthLargest(b, 1) == 80 && kthLargest(b, 3) == 60 && kthLargest(b, 7) == 20, "kth largest");
        check(kthLargest(b, 8) == -1 && kthLargest(null, 1) == -1, "kth largest too big");
        BSTIterator it = new BSTIterator(b);
        List<Integer> got = new ArrayList<>();
        while (it.hasNext()) got.add(it.next());
        check(got.equals(inorder(b)), "iterator");
        check(!new BSTIterator(null).hasNext(), "iterator null");

        // from sorted
        int[] sorted = {1, 2, 3, 4, 5, 6, 7};
        TreeNode bal = fromSorted(sorted, 0, sorted.length - 1);
        check(bal.val == 4 && bal.left.val == 2 && bal.right.val == 6, "fromSorted shape");
        check(inorder(bal).equals(list(1, 2, 3, 4, 5, 6, 7)) && isValidBST(bal), "fromSorted inorder");
        check(fromSorted(new int[0], 0, -1) == null, "fromSorted empty");

        // count in range
        check(countInRange(b, 25, 65) == 4, "count 25..65"); // 30 40 50 60
        check(countInRange(b, 20, 80) == 7, "count all");
        check(countInRange(b, 81, 100) == 0, "count none");
        check(countInRange(b, 40, 40) == 1, "count single");
        check(countInRange(null, 0, 10) == 0, "count null");

        // tuple: max sum BST subtree
        //        1
        //      /   \
        //     4     3
        //    / \   / \
        //   2   4 2   5
        //             / \
        //            4   6
        TreeNode t = build(1, 4, 3, 2, 4, 2, 5, -1, -1, -1, -1, -1, -1, 4, 6);
        check(maxSumBST(t) == 20, "max sum bst = 20 (subtree at 3)");
        check(maxSumBST(build(-4, -2, -5)) == 0, "all negative -> 0");
        check(maxSumBST(null) == 0, "null");
        check(maxSumBST(b) == 350, "whole tree bst");
        check(maxSumBST(bad) == 41, "bad tree: subtree 15,6,20 = 41");

        // ---- m4 worked examples ----
        //        8
        //      /   \
        //     4     12
        //    / \   /  \
        //   2   6 10   14
        TreeNode fc = bstOf(8, 4, 12, 2, 6, 10, 14);
        check(floorBST(fc, 5) == 4 && ceilBST(fc, 5) == 6, "floor/ceil 5");
        check(floorBST(fc, 11) == 10 && ceilBST(fc, 11) == 12, "floor/ceil 11");
        check(floorBST(fc, 1) == -1 && ceilBST(fc, 1) == 2, "floor none");
        check(floorBST(fc, 15) == 14 && ceilBST(fc, 15) == -1, "ceil none");
        check(floorBST(fc, 8) == 8 && ceilBST(fc, 8) == 8, "exact");
        check(floorBST(null, 3) == -1 && ceilBST(null, 3) == -1, "null");
        check(floorBST(fc, 13) == 12 && ceilBST(fc, 13) == 14, "quiz floor 13");

        check(inorderSuccessor(fc, 6) == 8, "succ 6 -> 8 (go up)");
        check(inorderSuccessor(fc, 8) == 10, "succ 8 -> 10 (right subtree)");
        check(inorderSuccessor(fc, 14) == -1, "succ max -> -1");
        check(inorderSuccessor(fc, 7) == 8, "succ of value not in tree");
        check(inorderSuccessor(bstOf(1), 1) == -1, "succ single");
        check(inorderPredecessor(fc, 10) == 8 && inorderPredecessor(fc, 2) == -1, "pred");

        TreeNode tr = trim(bstOf(8, 4, 12, 2, 6, 10, 14), 5, 11);
        check(inorder(tr).equals(list(6, 8, 10)) && isValidBST(tr), "trim 5..11");
        check(tr.val == 8, "trim root stays 8");
        TreeNode tr2 = trim(bstOf(8, 4, 12, 2, 6, 10, 14), 1, 5);
        check(inorder(tr2).equals(list(2, 4)) && tr2.val == 4, "trim root removed");
        check(trim(bstOf(8, 4, 12), 100, 200) == null, "trim everything");
        check(trim(null, 1, 2) == null, "trim null");

        TreeNode gs = greaterSumTree(bstOf(4, 1, 6, 0, 2, 5, 7, 3, 8));
        check(inorder(gs).equals(list(36, 36, 35, 33, 30, 26, 21, 15, 8)), "greater sum tree");
        check(greaterSumTree(null) == null, "gst null");
        check(greaterSumTree(bstOf(5)).val == 5, "gst single");

        check(sameValues(bstOf(5, 3, 8), bstOf(3, 5, 8)), "same values, different shape");
        check(sameValues(bstOf(1, 2, 3, 4), bstOf(4, 3, 2, 1)), "same values, skewed both ways");
        check(!sameValues(bstOf(5, 3, 8), bstOf(5, 3, 9)), "different value");
        check(!sameValues(bstOf(5, 3), bstOf(5, 3, 8)), "different size");
        check(sameValues(null, null), "both empty");
        check(!sameValues(null, bstOf(1)), "one empty");

        // quiz m4: g on BST b with x = 45 / 50 / 80
        check(g(b, 45) == 50 && g(b, 50) == 60 && g(b, 80) == -1, "quiz g");
        // quiz: inorder of bstOf(40, 20, 60, 10, 30, 50, 70, 25)
        check(inorder(bstOf(40, 20, 60, 10, 30, 50, 70, 25)).equals(list(10, 20, 25, 30, 40, 50, 60, 70)), "quiz inorder");
        // quiz: which is a valid BST
        check(!isValidBST(build(8, 4, 12, 2, 9, 10, 14)), "quiz A invalid (9 left of 8)");
        check(isValidBST(build(8, 4, 12, 2, 6, 10, 14)), "quiz B valid");
        check(!isValidBST(build(8, 4, 12, 2, 6, 7, 14)), "quiz C invalid (7 right of 8)");
        check(!isValidBST(build(8, 4, 12, 5, 6, 10, 14)), "quiz D invalid (5 left of 4)");
        // quiz: delete 50 from b, new root
        check(delete(bstOf(50, 30, 70, 20, 40, 60, 80), 50).val == 60, "quiz delete root");
        // quiz: insertion order 10,20,30,40,50 -> height 5 (chain)
        TreeNode chain = bstOf(10, 20, 30, 40, 50);
        check(chain.left == null && chain.right.right.right.right.val == 50, "chain");

        // big skewed tree: iterative code must survive n = 100000
        int N = 100000;
        TreeNode skew = null, tail = null;
        for (int i = 1; i <= N; i++) {               // build chain 1 -> 2 -> ... (right children) in O(n)
            TreeNode n = new TreeNode(i);
            if (skew == null) skew = n; else tail.right = n;
            tail = n;
        }
        check(search(skew, N).val == N, "search skewed");
        check(insert(skew, N + 1) == skew && tail.right.val == N + 1, "insert skewed");
        check(inorderIterative(skew).size() == N + 1, "iter inorder skewed");
        check(morrisInorder(skew).size() == N + 1, "morris skewed");
        check(kthLargest(skew, 1) == N + 1 && kthLargest(skew, N + 1) == 1, "kth largest skewed");
        check(lcaBST(skew, 3, N).val == 3, "lcaBST skewed");
        check(floorBST(skew, 777) == 777 && ceilBST(skew, N + 5) == -1, "floor/ceil skewed");
        boolean overflowed = false;
        try { inorder(skew); } catch (StackOverflowError e) { overflowed = true; }
        System.out.println("recursive inorder on 100001-deep chain overflowed the stack: " + overflowed);

        // ---- m5 ----
        //          3
        //        /   \
        //       5     1
        //      / \   / \
        //     6   2 0   8
        //        / \
        //       7   4
        TreeNode L = build(3, 5, 1, 6, 2, 0, 8, -1, -1, 7, 4);
        check(lca(L, 5, 1).val == 3, "lca 5,1");
        check(lca(L, 6, 4).val == 5, "lca 6,4");
        check(lca(L, 5, 4).val == 5, "lca 5,4 (own ancestor)");
        check(lca(L, 7, 4).val == 2, "lca 7,4");
        check(lca(L, 7, 8).val == 3, "lca 7,8");
        check(lca(L, 4, 4).val == 4, "lca same node");
        check(lca(L, 4, 99).val == 4, "basic lca is fooled by missing node");
        check(lca(null, 1, 2) == null, "lca null");

        check(lcaOrMinusOne(L, 7, 4) == 2 && lcaOrMinusOne(L, 5, 4) == 5, "safe lca");
        check(lcaOrMinusOne(L, 4, 99) == -1 && lcaOrMinusOne(L, 98, 99) == -1, "safe lca missing");
        check(lcaOrMinusOne(L, 4, 4) == 4 && lcaOrMinusOne(L, 99, 99) == -1, "safe lca a==b");
        check(lcaOrMinusOne(null, 1, 2) == -1, "safe lca null");

        //          6
        //        /   \
        //       2     8
        //      / \   / \
        //     0   4 7   9
        //        / \
        //       3   5
        TreeNode B5 = build(6, 2, 8, 0, 4, 7, 9, -1, -1, 3, 5);
        check(lcaBST(B5, 2, 8).val == 6 && lcaBST(B5, 3, 5).val == 4, "lcaBST");
        check(lcaBST(B5, 2, 4).val == 2 && lcaBST(B5, 5, 2).val == 2, "lcaBST own ancestor, order");
        check(lcaBST(B5, 0, 5).val == 2 && lcaBST(null, 1, 2) == null, "lcaBST misc");

        List<TreeNode> path = new ArrayList<>();
        check(pathTo(L, 4, path) && path.size() == 4 && path.get(3).val == 4 && path.get(1).val == 5, "pathTo");
        check(!pathTo(L, 42, new ArrayList<>()), "pathTo missing");
        check(lcaByPaths(L, 7, 4) == 2 && lcaByPaths(L, 6, 8) == 3 && lcaByPaths(L, 5, 4) == 5, "lcaByPaths");
        check(lcaByPaths(L, 7, 42) == -1 && lcaByPaths(L, 4, 4) == 4, "lcaByPaths missing/same");

        check(depth(L, 3, 0) == 0 && depth(L, 4, 0) == 3 && depth(L, 8, 0) == 2 && depth(L, 9, 0) == -1, "depth");

        Map<TreeNode, TreeNode> par = new HashMap<>();
        fillParents(L, null, par);
        check(par.get(L) == null && par.get(find(L, 7)).val == 2, "parents");
        check(lcaWithParents(find(L, 7), find(L, 4), par).val == 2, "parent lca 7,4");
        check(lcaWithParents(find(L, 6), find(L, 8), par).val == 3, "parent lca 6,8");
        check(lcaWithParents(find(L, 5), find(L, 4), par).val == 5, "parent lca own ancestor");
        check(lcaWithParents(find(L, 3), find(L, 4), par).val == 3, "parent lca root");
        check(lcaWithParents(find(L, 0), find(L, 0), par).val == 0, "parent lca same");
        check(lcaWithParents(find(L, 7), find(L, 6), par).val == 5, "parent lca 7,6 (diagram)");

        Map<TreeNode, Long> pairs = new HashMap<>();
        long n = sizeAndPairs(L, pairs);
        long total = 0;
        for (long v : pairs.values()) total += v;
        check(n == 9 && total == c2(9), "pairs sum to C(n,2)");
        check(pairs.get(L) == 5L * 3 + 5 + 3, "pairs at root = l*r + l + r = 23");
        check(pairs.get(find(L, 2)) == 3 && pairs.get(find(L, 7)) == 0, "pairs at 2 and leaf");
        Map<TreeNode, Long> pairs2 = new HashMap<>();
        TreeNode u = build(1, 2, 3, 4, 5);            // left subtree {2,4,5} size 3, right {3} size 1
        u.right.left = new TreeNode(6);                // right subtree now size 2
        sizeAndPairs(u, pairs2);
        check(pairs2.get(u) == 11, "quiz pairs sizes 3 and 2 -> 11");

        // path sum III style:  10,5,-3,3,2,-1,11,3,-2,-1,1  K=8 -> 3
        TreeNode P = build(10, 5, -3, 3, 2, -1, 11, 3, -2, -1, 1);
        check(countPaths(P, 8) == 3, "count paths K=8");
        check(countPaths(null, 0) == 0, "count paths null");
        check(countPaths(build(1, -1, 2, -1, 3), 3) == 2, "count paths chain");   // 1+2, 3
        check(countPaths(build(0, 0, 0), 0) == 5, "count paths zeros");          // 3 singles + 2 pairs
        TreeNode bigP = build(1000000000, 1000000000, -1, 1000000000);
        check(countPaths(bigP, 3000000000L) == 1, "count paths long sums");

        // ---- m5 worked examples ----
        check(distance(L, 7, 4) == 2 && distance(L, 6, 4) == 3 && distance(L, 7, 8) == 5, "distance");
        check(distance(L, 5, 4) == 2 && distance(L, 4, 4) == 0 && distance(L, 4, 42) == -1, "distance edge");
        check(pathSumBetween(L, 7, 4) == 13 && pathSumBetween(L, 6, 8) == 23, "path sum 7..4, 6..8");
        check(pathSumBetween(L, 5, 4) == 11 && pathSumBetween(L, 3, 3) == 3, "path sum own ancestor / same");

        //        8
        //      /   \
        //     3     10
        //    / \      \
        //   1   6      14
        //      / \     /
        //     4   7   13
        TreeNode A = build(8, 3, 10, 1, 6, -1, 14, -1, -1, 4, 7, 13);
        check(maxAncestorDiff(A) == 7, "max ancestor diff 8-1");
        check(maxAncestorDiff(build(1, -1, 2, -1, 0, 3)) == 3, "max ancestor diff chain");
        check(maxAncestorDiff(null) == 0 && maxAncestorDiff(build(5)) == 0, "max ancestor diff tiny");

        check(lcaOfThree(L, 7, 4, 6) == 5 && lcaOfThree(L, 7, 4, 8) == 3 && lcaOfThree(L, 7, 4, 2) == 2, "lca of three");
        check(lcaOfSet(L, Set.of(7, 4, 6)).val == 5 && lcaOfSet(L, Set.of(0, 8)).val == 1, "lca of set");
        check(lcaOfSet(L, Set.of(4)).val == 4 && lcaOfSet(L, Set.of(6, 7, 4, 0)).val == 3, "lca of set misc");

        check(distanceK(L, 5, 2).equals(list(1, 4, 7)), "distance K=2 from 5");
        check(distanceK(L, 5, 0).equals(list(5)), "K=0");
        check(distanceK(L, 7, 3).equals(list(3, 6)), "K=3 from 7");
        check(distanceK(L, 5, 10).isEmpty() && distanceK(L, 42, 1).isEmpty(), "K too big / missing");
        check(distanceK(build(1), 1, 1).isEmpty(), "single node");

        // quiz m5: h on L, and lca on B5 (non-BST code works on BST too)
        check(h(L, 7, 8) == 7 && h(L, 6, 4) == 6, "quiz h: buggy lca returns first found");
        check(lca(B5, 3, 7).val == 6, "quiz lca on bst");
        // quiz: distance formula example
        check(depth(L, 6, 0) + depth(L, 0, 0) - 2 * depth(L, lca(L, 6, 0).val, 0) == 4, "quiz dist 6,0");

        System.out.println("ALL PASS");
    }
}
