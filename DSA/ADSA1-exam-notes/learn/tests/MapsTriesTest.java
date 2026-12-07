import java.util.*;

/**
 * Tested code for learn/parts/60-maps-tries.html (Module 6 TreeMap & TreeSet, Module 7 Tries).
 * Lines between "// @snip NAME" and "// @end" are copied into the HTML as-is (minus "static").
 * Run from the ADSA1-exam-notes folder:  java learn/tests/MapsTriesTest.java
 */
public class MapsTriesTest {

    static void check(boolean c, String m){ if(!c) throw new AssertionError(m); }

    /** Runs r and returns the simple name of the exception it throws, or "none". */
    static String thrown(Runnable r) {
        try { r.run(); return "none"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
    }

    // =====================================================================
    // MODULE 6 · TreeMap & TreeSet
    // =====================================================================

    // @snip nearest
    // value in the set closest to x; on a tie take the smaller one; null if the set is empty
    static Integer nearest(TreeSet<Integer> set, int x) {
        Integer lo = set.floor(x);        // biggest value <= x   (null if none)
        Integer hi = set.ceiling(x);      // smallest value >= x  (null if none)
        if (lo == null) return hi;        // nothing on the left: answer is on the right (or null)
        if (hi == null) return lo;        // nothing on the right
        // long: x - lo can overflow int when values are near Integer.MAX_VALUE / MIN_VALUE
        return ((long) x - lo <= (long) hi - x) ? lo : hi;
    }
    // @end

    // @snip multiset
    // a "multiset" = sorted bag that allows duplicates: value -> how many times it is present
    static void addOne(TreeMap<Integer, Integer> bag, int x) {
        bag.merge(x, 1, Integer::sum);            // count + 1 (puts 1 if x is new)
    }
    static void removeOne(TreeMap<Integer, Integer> bag, int x) {
        Integer c = bag.get(x);
        if (c == null) return;                    // x is not in the bag
        if (c == 1) bag.remove(x);                // last copy: delete the key completely
        else bag.put(x, c - 1);                   // otherwise just lower the count
    }
    // min = bag.firstKey()   max = bag.lastKey()   (only when the bag is not empty)
    // smallest value >= x = bag.ceilingKey(x)    largest value <= x = bag.floorKey(x)
    // @end

    // @snip maxOverlap
    // intervals are [start, end): how many are active at the busiest moment?
    static int maxOverlap(int[][] intervals) {
        TreeMap<Integer, Integer> delta = new TreeMap<>();   // time -> change in active count
        for (int[] iv : intervals) {
            delta.merge(iv[0], 1, Integer::sum);    // one more meeting starts here
            delta.merge(iv[1], -1, Integer::sum);   // one meeting ends here (end is exclusive)
        }
        int active = 0, best = 0;
        for (int change : delta.values()) {         // values() walks the keys in sorted order
            active += change;                       // running sum = meetings active from this time on
            best = Math.max(best, active);
        }
        return best;
    }
    // @end

    // @snip comparators
    static String comparatorDemo() {
        TreeSet<Integer> desc = new TreeSet<>(Comparator.reverseOrder());  // big to small
        desc.addAll(Arrays.asList(3, 1, 2));             // desc = [3, 2, 1], desc.first() = 3
        // pairs {score, id}: higher score first; equal score -> smaller id first
        TreeSet<int[]> board = new TreeSet<>((p, q) ->
                p[0] != q[0] ? Integer.compare(q[0], p[0]) : Integer.compare(p[1], q[1]));
        board.add(new int[]{90, 2});
        board.add(new int[]{90, 1});               // kept: ids differ, so compare != 0
        board.add(new int[]{95, 7});               // order: {95,7} {90,1} {90,2}
        // WRONG: compares only the score, so {90,2} looks "equal" to {90,1}
        TreeSet<int[]> bad = new TreeSet<>((p, q) -> Integer.compare(q[0], p[0]));
        bad.add(new int[]{90, 1});
        boolean added = bad.add(new int[]{90, 2}); // false: silently dropped, bad.size() == 1
        return desc + " " + board.size() + " " + added + " " + bad.size();  // "[3, 2, 1] 3 false 1"
    }
    // @end

    // @snip iterate
    static String iterateDemo() {
        TreeMap<String, Integer> marks = new TreeMap<>();
        marks.put("ravi", 72); marks.put("anu", 91); marks.put("meera", 85);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : marks.entrySet())   // sorted by KEY, not by value
            sb.append(e.getKey()).append('=').append(e.getValue()).append(' ');
        for (String name : marks.descendingKeySet())            // keys from big to small
            sb.append(name).append(' ');
        return sb.toString();  // "anu=91 meera=85 ravi=72 ravi meera anu "
    }
    // @end

    // ---------- Worked example 1: stock prices with corrections ----------
    // @snip stock
    // ops[i] = {1, time, price}  record (or correct) the price at this time
    //          {2}               ask: current price (the one with the latest time)
    //          {3}               ask: maximum price over all times
    //          {4}               ask: minimum price over all times
    static int[] stockTracker(int[][] ops) {
        HashMap<Integer, Integer> priceAt = new HashMap<>();  // time -> its price now
        TreeMap<Integer, Integer> bag = new TreeMap<>();      // price -> how many times have it
        int latest = -1;
        ArrayList<Integer> out = new ArrayList<>();
        for (int[] op : ops) {
            if (op[0] == 1) {
                int t = op[1], p = op[2];
                Integer old = priceAt.put(t, p);        // put returns the old value (or null)
                if (old != null) removeOne(bag, old);   // a correction: forget the wrong price
                addOne(bag, p);
                latest = Math.max(latest, t);
            } else if (op[0] == 2) out.add(priceAt.get(latest));
            else if (op[0] == 3) out.add(bag.lastKey());
            else out.add(bag.firstKey());
        }
        int[] ans = new int[out.size()];
        for (int i = 0; i < ans.length; i++) ans[i] = out.get(i);
        return ans;
    }
    // @end

    // ---------- Worked example 2: room booking ----------
    // @snip booking
    // requests[i] = {start, end}, half-open [start, end). Accept a request only if it does not
    // overlap anything accepted before it. ans[i] = true if request i is accepted.
    static boolean[] bookRoom(int[][] requests) {
        TreeMap<Integer, Integer> booked = new TreeMap<>();   // start -> end, never overlapping
        boolean[] ans = new boolean[requests.length];
        for (int i = 0; i < requests.length; i++) {
            int s = requests[i][0], e = requests[i][1];
            Map.Entry<Integer, Integer> before = booked.floorEntry(s);  // last booking starting at or before s
            Integer afterStart = booked.ceilingKey(s);                   // first booking starting at or after s
            boolean clashBefore = before != null && before.getValue() > s;  // it is still running at s
            boolean clashAfter = afterStart != null && afterStart < e;     // it starts before we end
            if (!clashBefore && !clashAfter) {
                booked.put(s, e);
                ans[i] = true;
            }
        }
        return ans;
    }
    // @end

    // ---------- Worked example 3: longest window with max - min <= K ----------
    // @snip window
    static int longestCalmWindow(int[] a, int k) {
        TreeMap<Integer, Integer> bag = new TreeMap<>();  // multiset of the window a[left..right]
        int left = 0, best = 0;
        for (int right = 0; right < a.length; right++) {
            addOne(bag, a[right]);                          // grow the window on the right
            // long: lastKey - firstKey can overflow int for very large / very negative values
            while ((long) bag.lastKey() - bag.firstKey() > k) {
                removeOne(bag, a[left]);                    // too wide: shrink from the left
                left++;
            }
            best = Math.max(best, right - left + 1);
        }
        return best;
    }
    // @end

    // ---------- Worked example 4: nearby almost-duplicate ----------
    // @snip nearby
    // is there i != j with |i - j| <= k and |a[i] - a[j]| <= t ?
    static boolean nearbyAlmostDuplicate(int[] a, int k, int t) {
        TreeSet<Long> window = new TreeSet<>();      // values of the last k elements
        for (int i = 0; i < a.length; i++) {
            long x = a[i];
            Long c = window.ceiling(x - t);           // smallest value >= x - t
            if (c != null && c <= x + t) return true; // it is inside [x - t, x + t]
            window.add(x);
            if (i >= k) window.remove((long) a[i - k]); // keep only indices i-k+1 .. i
        }
        return false;
    }
    // @end

    // ---------- Worked example 5: leaderboard with ties ----------
    // @snip leaderboard
    static class Leaderboard {
        HashMap<Integer, Integer> score = new HashMap<>();   // player id -> current score
        // order: higher score first; equal score -> smaller id first (the tie-break keeps both!)
        TreeSet<int[]> order = new TreeSet<>((p, q) ->
                p[0] != q[0] ? Integer.compare(q[0], p[0]) : Integer.compare(p[1], q[1]));

        void addPoints(int id, int points) {
            int old = score.getOrDefault(id, 0);
            if (score.containsKey(id)) order.remove(new int[]{old, id});  // take out the OLD entry first
            score.put(id, old + points);
            order.add(new int[]{old + points, id});                        // put back with the new score
        }
        List<Integer> top(int k) {                   // ids of the best k players
            List<Integer> ids = new ArrayList<>();
            for (int[] p : order) {                   // iteration follows the comparator
                if (ids.size() == k) break;
                ids.add(p[1]);
            }
            return ids;
        }
    }
    // @end

    static void testModule6() {
        // ---- API facts used in the module text and the quiz ----
        TreeSet<Integer> s = new TreeSet<>(Arrays.asList(40, 10, 30, 20));
        check(s.toString().equals("[10, 20, 30, 40]"), "sorted iteration");
        check(s.first() == 10 && s.last() == 40, "first/last");
        check(s.floor(25) == 20 && s.ceiling(25) == 30, "floor/ceiling 25");
        check(s.floor(20) == 20 && s.ceiling(20) == 20, "floor/ceiling equal");
        check(s.lower(20) == 10 && s.higher(20) == 30, "lower/higher strict");
        check(s.higher(40) == null && s.lower(10) == null && s.floor(5) == null && s.ceiling(45) == null, "nulls");
        check(s.headSet(30).toString().equals("[10, 20]"), "headSet exclusive");
        check(s.headSet(30, true).toString().equals("[10, 20, 30]"), "headSet inclusive");
        check(s.tailSet(30).toString().equals("[30, 40]"), "tailSet inclusive");
        check(s.tailSet(30, false).toString().equals("[40]"), "tailSet exclusive");
        check(s.subSet(20, 40).toString().equals("[20, 30]"), "subSet");
        check(s.subSet(20, true, 40, true).toString().equals("[20, 30, 40]"), "subSet incl");
        check(s.descendingSet().toString().equals("[40, 30, 20, 10]"), "descendingSet");
        check(!s.add(20) && s.size() == 4, "add duplicate false");
        check(s.add(25), "add new true");
        check(s.remove(25) && !s.remove(25), "remove returns boolean");
        check(s.contains(30) && !s.contains(35), "contains");
        // headSet is a VIEW: adding to s later shows up in it
        SortedSet<Integer> view = s.headSet(30);
        s.add(15);
        check(view.toString().equals("[10, 15, 20]"), "view live");
        s.remove(15);
        TreeSet<Integer> e = new TreeSet<>();
        check(thrown(() -> e.first()).equals("NoSuchElementException"), "first on empty");
        check(e.pollFirst() == null && e.pollLast() == null, "pollFirst empty null");
        check(e.floor(3) == null, "floor on empty null");
        check(thrown(() -> e.add(null)).equals("NullPointerException"), "add null NPE");
        check(thrown(() -> s.contains(null)).equals("NullPointerException"), "contains null NPE");
        TreeSet<Integer> p = new TreeSet<>(List.of(5, 1, 9));
        check(p.pollFirst() == 1 && p.pollLast() == 9 && p.toString().equals("[5]"), "poll removes");

        TreeMap<Integer, String> m = new TreeMap<>();
        check(m.put(20, "b") == null, "put new returns null");
        m.put(10, "a"); m.put(30, "c");
        check(m.put(20, "B").equals("b"), "put returns old");
        check(m.toString().equals("{10=a, 20=B, 30=c}"), "map sorted");
        check(m.firstKey() == 10 && m.lastKey() == 30, "first/last key");
        check(m.floorKey(25) == 20 && m.ceilingKey(25) == 30 && m.lowerKey(20) == 10 && m.higherKey(30) == null, "keys");
        check(m.floorEntry(25).getValue().equals("B") && m.ceilingEntry(31) == null, "entries");
        check(m.firstEntry().getKey() == 10 && m.lastEntry().getValue().equals("c"), "first/last entry");
        check(m.get(99) == null && m.getOrDefault(99, "z").equals("z"), "get missing");
        check(m.headMap(20).toString().equals("{10=a}"), "headMap exclusive");
        check(m.tailMap(20).toString().equals("{20=B, 30=c}"), "tailMap inclusive");
        check(m.subMap(10, 30).toString().equals("{10=a, 20=B}"), "subMap");
        check(m.descendingMap().toString().equals("{30=c, 20=B, 10=a}"), "descendingMap");
        check(m.pollFirstEntry().getKey() == 10 && m.size() == 2, "pollFirstEntry removes");
        TreeMap<Integer, String> em = new TreeMap<>();
        check(thrown(() -> em.firstKey()).equals("NoSuchElementException"), "firstKey empty");
        check(thrown(() -> em.lastKey()).equals("NoSuchElementException"), "lastKey empty");
        check(em.firstEntry() == null && em.pollFirstEntry() == null && em.floorKey(1) == null, "entry empty null");
        check(thrown(() -> em.put(null, "x")).equals("NullPointerException"), "null key put NPE");
        check(thrown(() -> m.get(null)).equals("NullPointerException"), "null key get NPE");
        em.put(1, null);                     // null VALUES are allowed
        check(em.containsKey(1) && em.get(1) == null, "null value ok");
        // unboxing a null floorKey into int -> NPE
        TreeMap<Integer, Integer> k2 = new TreeMap<>(Map.of(10, 1, 20, 2));
        check(thrown(() -> { int f = k2.floorKey(5); }).equals("NullPointerException"), "unbox null NPE");

        // merge as a counter + pollFirstEntry
        TreeMap<Integer, Integer> cnt = new TreeMap<>();
        for (int x : new int[]{5, 3, 5, 8, 3, 5}) cnt.merge(x, 1, Integer::sum);
        check(cnt.toString().equals("{3=2, 5=3, 8=1}"), "merge count");
        Map.Entry<Integer, Integer> fe = cnt.pollFirstEntry();
        check(fe.getKey() == 3 && fe.getValue() == 2 && cnt.firstKey() == 5, "pollFirstEntry");

        TreeMap<Integer, Integer> cnt2 = new TreeMap<>();
        for (int x : new int[]{5, 3, 5, 8, 3, 5}) cnt2.merge(x, 1, Integer::sum);
        Map.Entry<Integer, Integer> e2 = cnt2.pollFirstEntry();
        String mq = e2.getKey() + "=" + e2.getValue() + " " + cnt2.firstKey();
        check(mq.equals("3=2 5"), "quiz merge " + mq);
        // String keys sort as text
        TreeMap<String, Integer> sm = new TreeMap<>();
        for (String w : new String[]{"9", "10", "100", "2"}) sm.put(w, 0);
        check(sm.keySet().toString().equals("[10, 100, 2, 9]"), "string order");
        TreeSet<String> words = new TreeSet<>(List.of("banana", "Apple", "apple"));
        check(words.first().equals("Apple"), "uppercase first");

        // comparators
        TreeSet<Integer> desc = new TreeSet<>(Comparator.reverseOrder());
        desc.addAll(Arrays.asList(3, 1, 2));
        check(desc.toString().equals("[3, 2, 1]") && desc.first() == 3 && desc.floor(2) == 2 && desc.ceiling(2) == 2, "desc");
        check(desc.higher(2) == 1 && desc.lower(2) == 3, "desc higher/lower flip");
        TreeSet<int[]> bad = new TreeSet<>((x, y) -> Integer.compare(y[0], x[0]));   // score only
        check(bad.add(new int[]{90, 1}) && !bad.add(new int[]{90, 2}) && bad.size() == 1, "comparator drop");
        TreeSet<int[]> good = new TreeSet<>((x, y) -> x[0] != y[0] ? Integer.compare(y[0], x[0]) : Integer.compare(x[1], y[1]));
        good.add(new int[]{90, 2}); good.add(new int[]{90, 1}); good.add(new int[]{95, 7});
        check(good.size() == 3 && good.first()[1] == 7 && good.last()[1] == 2, "tie break");
        // TreeSet of int[] without a comparator -> ClassCastException at add
        TreeSet<int[]> noCmp = new TreeSet<>();
        check(thrown(() -> noCmp.add(new int[]{1, 2})).equals("ClassCastException"), "int[] no comparator");

        // quiz: floor/ceiling/lower/higher printed together
        String fq = s.floor(25) + " " + s.ceiling(25) + " " + s.lower(20) + " " + s.higher(40);
        check(fq.equals("20 30 10 null"), "quiz fq " + fq);
        TreeSet<int[]> bad3 = new TreeSet<>((x, y) -> Integer.compare(y[0], x[0]));
        bad3.add(new int[]{90, 1}); bad3.add(new int[]{90, 2}); bad3.add(new int[]{80, 3});
        check(bad3.size() == 2, "quiz bad3");
        // quiz: output prediction for a short program
        TreeSet<Integer> q = new TreeSet<>();
        for (int x : new int[]{7, 2, 9, 2, 4}) q.add(x);
        String out = q.size() + " " + q.ceiling(5) + " " + q.lower(2) + " " + q.headSet(7);
        check(out.equals("4 7 null [2, 4]"), "quiz output " + out);

        check(comparatorDemo().equals("[3, 2, 1] 3 false 1"), "comparatorDemo " + comparatorDemo());
        check(iterateDemo().equals("anu=91 meera=85 ravi=72 ravi meera anu "), "iterateDemo " + iterateDemo());
        // ---- nearest ----
        TreeSet<Integer> ns = new TreeSet<>(List.of(1, 5, 9));
        check(nearest(ns, 6) == 5 && nearest(ns, 8) == 9 && nearest(ns, 7) == 5, "nearest tie smaller");
        check(nearest(ns, -100) == 1 && nearest(ns, 100) == 9 && nearest(ns, 5) == 5, "nearest edges");
        check(nearest(new TreeSet<>(), 3) == null, "nearest empty");
        TreeSet<Integer> big = new TreeSet<>(List.of(Integer.MIN_VALUE, Integer.MAX_VALUE));
        check(nearest(big, 0) == Integer.MAX_VALUE && nearest(big, -1) == Integer.MIN_VALUE, "nearest overflow");

        // ---- multiset ----
        TreeMap<Integer, Integer> bag = new TreeMap<>();
        for (int x : new int[]{4, 1, 4, 7}) addOne(bag, x);
        check(bag.toString().equals("{1=1, 4=2, 7=1}"), "bag add");
        removeOne(bag, 4);
        check(bag.get(4) == 1, "remove one copy");
        removeOne(bag, 4);
        check(!bag.containsKey(4) && bag.ceilingKey(2) == 7, "last copy removes key");
        removeOne(bag, 100);
        check(bag.firstKey() == 1 && bag.lastKey() == 7 && bag.size() == 2, "remove missing no-op");

        // ---- max overlap ----
        check(maxOverlap(new int[][]{{1, 4}, {2, 5}, {7, 9}}) == 2, "overlap 2");
        check(maxOverlap(new int[][]{{1, 3}, {3, 5}}) == 1, "touching not overlapping");
        check(maxOverlap(new int[][]{{1, 10}, {2, 3}, {2, 4}, {3, 5}}) == 3, "overlap 3");
        check(maxOverlap(new int[][]{}) == 0, "overlap empty");

        // ---- stock ----
        int[] st = stockTracker(new int[][]{{1, 1, 10}, {1, 2, 5}, {2}, {3}, {1, 1, 3}, {3}, {4}, {1, 4, 2}, {2}, {4}});
        check(Arrays.equals(st, new int[]{5, 10, 5, 3, 2, 2}), "stock " + Arrays.toString(st));
        int[] st2 = stockTracker(new int[][]{{1, 5, 7}, {1, 5, 7}, {1, 5, 9}, {4}, {3}, {2}});
        check(Arrays.equals(st2, new int[]{9, 9, 9}), "stock same time " + Arrays.toString(st2));

        // ---- booking ----
        boolean[] bk = bookRoom(new int[][]{{10, 20}, {15, 25}, {20, 30}, {5, 10}, {5, 11}, {30, 31}, {0, 100}});
        check(Arrays.equals(bk, new boolean[]{true, false, true, true, false, true, false}), "booking " + Arrays.toString(bk));
        check(bookRoom(new int[][]{}).length == 0, "booking empty");
        check(Arrays.equals(bookRoom(new int[][]{{10, 20}, {10, 20}, {12, 13}}), new boolean[]{true, false, false}), "same start / inside");

        // ---- calm window ----
        check(longestCalmWindow(new int[]{8, 2, 4, 7}, 4) == 2, "window 1");
        check(longestCalmWindow(new int[]{10, 1, 2, 4, 7, 2}, 5) == 4, "window 2");
        check(longestCalmWindow(new int[]{4, 2, 2, 2, 4, 4, 2, 2}, 0) == 3, "window k=0");
        check(longestCalmWindow(new int[]{5}, 0) == 1 && longestCalmWindow(new int[]{}, 3) == 0, "window edge");
        check(longestCalmWindow(new int[]{Integer.MAX_VALUE, Integer.MIN_VALUE}, 5) == 1, "window overflow");

        // ---- nearby ----
        check(nearbyAlmostDuplicate(new int[]{1, 2, 3, 1}, 3, 0), "nearby 1");
        check(nearbyAlmostDuplicate(new int[]{1, 0, 1, 1}, 1, 2), "nearby 2");
        check(!nearbyAlmostDuplicate(new int[]{1, 5, 9, 1, 5, 9}, 2, 3), "nearby 3");
        check(!nearbyAlmostDuplicate(new int[]{1, 2, 3, 1}, 2, 0), "nearby k too small");
        check(!nearbyAlmostDuplicate(new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE}, 1, 1), "nearby overflow");
        check(!nearbyAlmostDuplicate(new int[]{7}, 1, 5), "nearby single");

        // ---- leaderboard ----
        Leaderboard lb = new Leaderboard();
        lb.addPoints(1, 50); lb.addPoints(2, 70); lb.addPoints(3, 50);
        check(lb.top(2).equals(List.of(2, 1)), "lb tie by id " + lb.top(2));
        lb.addPoints(3, 30);
        check(lb.top(3).equals(List.of(3, 2, 1)), "lb after update " + lb.top(3));
        check(lb.order.size() == 3, "lb old entry removed");
        check(lb.top(10).size() == 3 && lb.top(0).isEmpty(), "lb k bounds");
    }

    // =====================================================================
    // MODULE 7 · Tries
    // =====================================================================

    // @snip trieNode
    static class Node {
        Node[] child = new Node[26];   // child[c - 'a'] = node for the next letter c (null = no such word path)
        boolean isEnd;                 // true if a whole word ends exactly here
        int pass;                      // how many inserted words go THROUGH this node (= words with this prefix)
        int endCount;                  // how many inserted words END here (handles duplicates)
    }
    // @end

    // @snip trieBasic
    static void insert(Node root, String word) {
        Node cur = root;
        for (char ch : word.toCharArray()) {
            int c = ch - 'a';
            if (cur.child[c] == null) cur.child[c] = new Node();  // make the edge if missing
            cur = cur.child[c];                                   // walk down one letter
            cur.pass++;                                           // one more word passes here
        }
        cur.isEnd = true;                                         // mark the full word
        cur.endCount++;
    }
    // walk the letters; return the node for the last letter, or null if the path breaks
    static Node walk(Node root, String s) {
        Node cur = root;
        for (char ch : s.toCharArray()) {
            cur = cur.child[ch - 'a'];
            if (cur == null) return null;                         // no word has this prefix
        }
        return cur;
    }
    static boolean search(Node root, String word) {               // is word itself inserted?
        Node n = walk(root, word);
        return n != null && n.isEnd;                             // path exists AND a word ends here
    }
    static boolean startsWith(Node root, String prefix) {         // does any word begin with prefix?
        return walk(root, prefix) != null;                        // path exists is enough
    }
    static int countPrefix(Node root, String prefix) {            // how many words begin with prefix?
        Node n = walk(root, prefix);
        return n == null ? 0 : n.pass;
    }
    // @end

    // ---------- delete with the fixed node (children + isEnd only) ----------
    // @snip trieNodeFixed
    static class TrieNode { TrieNode[] children = new TrieNode[26]; boolean isEnd; }
    // @end

    // @snip deleteWord
    static void deleteWord(TrieNode root, String word) {
        remove(root, word, 0);                 // the root itself is never unlinked
    }
    // returns true if the CALLER should unlink this node (it holds no word any more)
    static boolean remove(TrieNode node, String word, int i) {
        if (i == word.length()) {              // we are at the node of the last letter
            if (!node.isEnd) return false;     // word not in the trie: change nothing
            node.isEnd = false;                // word is gone
            return hasNoChildren(node);        // unlink only if no longer word continues through here
        }
        int c = word.charAt(i) - 'a';
        TrieNode next = node.children[c];
        if (next == null) return false;        // path breaks: word not in the trie, change nothing
        if (!remove(next, word, i + 1)) return false;  // child stays, so this node stays too
        node.children[c] = null;               // unlink the empty child
        return !node.isEnd && hasNoChildren(node);  // am I empty now as well?
    }
    static boolean hasNoChildren(TrieNode node) {
        for (TrieNode ch : node.children) if (ch != null) return false;
        return true;
    }
    // @end

    // @snip deleteCounter
    // counter version (Node with pass / endCount): first make sure the word is there
    static void deleteWithCounters(Node root, String word) {
        Node end = walk(root, word);
        if (end == null || end.endCount == 0) return;   // not present: change nothing
        Node cur = root;
        for (char ch : word.toCharArray()) {
            int c = ch - 'a';
            if (--cur.child[c].pass == 0) {             // nobody else uses this branch any more
                cur.child[c] = null;                    // cut the whole branch at once
                return;
            }
            cur = cur.child[c];
        }
        if (--cur.endCount == 0) cur.isEnd = false;     // one copy removed
    }
    // @end

    // helpers for the fixed-node tests
    static void insertFixed(TrieNode root, String w) {
        TrieNode cur = root;
        for (char ch : w.toCharArray()) {
            int c = ch - 'a';
            if (cur.children[c] == null) cur.children[c] = new TrieNode();
            cur = cur.children[c];
        }
        cur.isEnd = true;
    }
    static boolean searchFixed(TrieNode root, String w) {
        TrieNode cur = root;
        for (char ch : w.toCharArray()) {
            cur = cur.children[ch - 'a'];
            if (cur == null) return false;
        }
        return cur.isEnd;
    }
    // @snip countNodes
    static int countNodes(TrieNode node) {     // nodes below this one (the root itself not counted)
        int total = 0;
        for (TrieNode ch : node.children)
            if (ch != null) total += 1 + countNodes(ch);
        return total;
    }
    // @end
    static String runDeleteCase(String[] a, String[] b, String[] c) {
        TrieNode root = new TrieNode();
        for (String w : a) insertFixed(root, w);
        for (String w : b) deleteWord(root, w);
        StringBuilder sb = new StringBuilder();
        for (String w : c) sb.append(searchFixed(root, w) ? 1 : 0).append(' ');
        return sb.append(countNodes(root)).toString();
    }

    // @snip shortestUniquePrefix
    static String[] shortestUniquePrefix(String[] A) {
        Node root = new Node();
        for (String w : A) insert(root, w);          // every node now knows its pass count
        String[] ans = new String[A.length];
        for (int i = 0; i < A.length; i++) {
            Node cur = root;
            int len = 0;
            for (char ch : A[i].toCharArray()) {
                cur = cur.child[ch - 'a'];
                len++;
                if (cur.pass == 1) break;              // only this word goes here: prefix is unique
            }
            ans[i] = A[i].substring(0, len);           // (if no break, the whole word is the answer)
        }
        return ans;
    }
    // @end

    // @snip contactFinder
    static int[] contactFinder(int[] A, String[] B) {
        Node root = new Node();
        ArrayList<Integer> out = new ArrayList<>();
        for (int i = 0; i < A.length; i++) {
            if (A[i] == 0) insert(root, B[i]);          // type 0: add a contact
            else out.add(countPrefix(root, B[i]));      // type 1: how many start with B[i]
        }
        int[] ans = new int[out.size()];
        for (int i = 0; i < ans.length; i++) ans[i] = out.get(i);
        return ans;
    }
    // @end

    // @snip autocomplete
    // all words that start with prefix, in alphabetical order (at most k of them)
    static List<String> autocomplete(Node root, String prefix, int k) {
        List<String> out = new ArrayList<>();
        Node start = walk(root, prefix);               // jump to the prefix node
        if (start != null) collect(start, new StringBuilder(prefix), out, k);
        return out;
    }
    static void collect(Node node, StringBuilder sb, List<String> out, int k) {
        if (out.size() == k) return;                   // have enough already
        if (node.isEnd) out.add(sb.toString());        // a word ends here
        for (int c = 0; c < 26; c++) {                 // a..z order = alphabetical output
            if (node.child[c] == null) continue;
            sb.append((char) ('a' + c));               // choose
            collect(node.child[c], sb, out, k);        // explore
            sb.deleteCharAt(sb.length() - 1);          // un-choose (backtrack)
        }
    }
    // @end

    // ---------- Worked example 1: phone directory with deletes ----------
    // @snip directory
    // op[i] is "add", "remove" or "count"; name[i] is the name / prefix. Return the answers of "count".
    static int[] phoneDirectory(String[] op, String[] name) {
        Node root = new Node();
        ArrayList<Integer> out = new ArrayList<>();
        for (int i = 0; i < op.length; i++) {
            if (op[i].equals("add")) insert(root, name[i]);
            else if (op[i].equals("remove")) deleteWithCounters(root, name[i]);
            else out.add(countPrefix(root, name[i]));
        }
        int[] ans = new int[out.size()];
        for (int i = 0; i < ans.length; i++) ans[i] = out.get(i);
        return ans;
    }
    // @end

    // ---------- Worked example 2: replace words by their shortest root ----------
    // @snip replaceRoots
    static String replaceWithRoots(String[] roots, String sentence) {
        Node trie = new Node();
        for (String r : roots) insert(trie, r);
        StringBuilder out = new StringBuilder();
        for (String w : sentence.split(" ")) {
            if (out.length() > 0) out.append(' ');
            Node cur = trie;
            int len = 0, rootLen = -1;
            for (char ch : w.toCharArray()) {
                cur = cur.child[ch - 'a'];
                if (cur == null) break;                 // no root continues this way
                len++;
                if (cur.isEnd) { rootLen = len; break; } // FIRST word-end = shortest root
            }
            out.append(rootLen == -1 ? w : w.substring(0, rootLen));
        }
        return out.toString();
    }
    // @end

    // ---------- Worked example 3: pattern with '.' wildcard ----------
    // @snip wildcard
    // does any inserted word match pattern? '.' matches any one letter. Lengths must be equal.
    static boolean matches(Node node, String pattern, int i) {
        if (node == null) return false;                // fell off the trie
        if (i == pattern.length()) return node.isEnd;  // used all letters: is a word ending here?
        char ch = pattern.charAt(i);
        if (ch != '.') return matches(node.child[ch - 'a'], pattern, i + 1);  // one fixed path
        for (Node next : node.child)                   // '.': try every child
            if (matches(next, pattern, i + 1)) return true;
        return false;
    }
    // call: matches(root, pattern, 0)
    // @end

    // ---------- extra: distinct substrings, longest common prefix ----------
    // @snip distinctSubstrings
    static int distinctSubstrings(String s) {          // non-empty substrings, O(n^2) nodes at most
        Node root = new Node();
        int nodes = 0;
        for (int i = 0; i < s.length(); i++) {         // insert every suffix s[i..]
            Node cur = root;
            for (int j = i; j < s.length(); j++) {
                int c = s.charAt(j) - 'a';
                if (cur.child[c] == null) { cur.child[c] = new Node(); nodes++; }  // new node = new substring
                cur = cur.child[c];
            }
        }
        return nodes;                                  // each node = one distinct substring
    }
    // @end

    // @snip lcp
    static String longestCommonPrefix(String[] words) {
        Node root = new Node();
        for (String w : words) insert(root, w);
        StringBuilder sb = new StringBuilder();
        Node cur = root;
        while (true) {
            int only = -1;
            for (int c = 0; c < 26; c++) {
                if (cur.child[c] != null && cur.child[c].pass == words.length) only = c;  // every word goes here
            }
            if (only == -1) break;                      // the words split (or one ended)
            sb.append((char) ('a' + only));
            cur = cur.child[only];
        }
        return sb.toString();
    }
    // @end

    // ---------- Bonus: binary trie for max XOR (Tries 3, not in this exam) ----------
    // @snip maxXor
    static int maxXorPair(int[] a) {                    // values are >= 0
        int[][] next = new int[a.length * 31 + 1][2];  // node -> child for bit 0 / bit 1 (0 = none)
        int nodes = 1;                                  // node 0 is the root
        int best = 0;
        for (int idx = 0; idx < a.length; idx++) {
            int x = a[idx];
            if (idx > 0) {                              // query: best partner already inserted
                int cur = 0, val = 0;
                for (int b = 30; b >= 0; b--) {
                    int bit = (x >> b) & 1;
                    if (next[cur][1 - bit] != 0) { val |= 1 << b; cur = next[cur][1 - bit]; } // go opposite: XOR bit = 1
                    else cur = next[cur][bit];
                }
                best = Math.max(best, val);
            }
            int cur = 0;                                // insert x, high bit first
            for (int b = 30; b >= 0; b--) {
                int bit = (x >> b) & 1;
                if (next[cur][bit] == 0) next[cur][bit] = nodes++;
                cur = next[cur][bit];
            }
        }
        return best;
    }
    // @end

    static int bruteXor(int[] a) {
        int best = 0;
        for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) best = Math.max(best, a[i] ^ a[j]);
        return best;
    }
    static int bruteDistinct(String s) {
        HashSet<String> set = new HashSet<>();
        for (int i = 0; i < s.length(); i++) for (int j = i + 1; j <= s.length(); j++) set.add(s.substring(i, j));
        return set.size();
    }

    static void testModule7() {
        Node root = new Node();
        for (String w : new String[]{"car", "cart", "care", "cat", "dog"}) insert(root, w);
        check(search(root, "car") && search(root, "cart") && !search(root, "ca") && !search(root, "cars"), "search");
        check(startsWith(root, "ca") && startsWith(root, "") && !startsWith(root, "co"), "startsWith");
        check(countPrefix(root, "car") == 3 && countPrefix(root, "ca") == 4 && countPrefix(root, "d") == 1
                && countPrefix(root, "z") == 0 && countPrefix(root, "carts") == 0, "countPrefix");
        check(walk(root, "c").pass == 4 && walk(root, "cart").pass == 1, "pass values");
        // node count for the picture: c a r t e t d o g = 9
        int nodes = 0; ArrayDeque<Node> dq = new ArrayDeque<>(); dq.add(root);
        while (!dq.isEmpty()) { Node n = dq.poll(); for (Node ch : n.child) if (ch != null) { nodes++; dq.add(ch); } }
        check(nodes == 9, "picture node count " + nodes);
        // quiz: nodes for "tea","ten","to","in","inn" = t,e,a,n,o,i,n,n = 8
        Node q = new Node();
        for (String w : new String[]{"tea", "ten", "to", "in", "inn"}) insert(q, w);
        int qn = 0; dq.add(q);
        while (!dq.isEmpty()) { Node n = dq.poll(); for (Node ch : n.child) if (ch != null) { qn++; dq.add(ch); } }
        check(qn == 8, "quiz node count " + qn);
        check(walk(q, "t").pass == 3 && walk(q, "in").pass == 2 && walk(q, "te").pass == 2, "quiz pass");
        // duplicates
        Node d = new Node();
        insert(d, "hi"); insert(d, "hi");
        check(countPrefix(d, "h") == 2 && walk(d, "hi").endCount == 2, "duplicate insert");

        Node cc = new Node(); insert(cc, "car"); insert(cc, "cat");
        check(!search(cc, "ca") && startsWith(cc, "ca"), "quiz car/cat");
        check(runDeleteCase(new String[]{"app"}, new String[]{"ap"}, new String[]{"app"}).equals("1 3"), "quiz delete ap");
        check(countPrefix(root, "") == 0, "empty prefix pass is 0");
        // delete (fixed node) - the three samples
        check(runDeleteCase(new String[]{"apple", "app", "bat"}, new String[]{"app"},
                new String[]{"app", "apple", "bat"}).equals("0 1 1 8"), "delete sample 1");
        check(runDeleteCase(new String[]{"scaler", "scale", "sc"}, new String[]{"s"},
                new String[]{"s", "sc", "scale", "scaler"}).equals("0 1 1 1 6"), "delete sample 2");
        check(runDeleteCase(new String[]{"apple", "app", "bat"}, new String[]{"bat", "apple"},
                new String[]{"app", "apple", "bat", "ba"}).equals("1 0 0 0 3"), "delete sample 3");
        // dry run in the module: ten, tent, tea, to
        String[] tw = {"ten", "tent", "tea", "to"};
        check(runDeleteCase(tw, new String[]{}, new String[]{"ten"}).equals("1 6"), "dry start");
        check(runDeleteCase(tw, new String[]{"tent"}, new String[]{"ten", "tent"}).equals("1 0 5"), "dry tent");
        check(runDeleteCase(tw, new String[]{"tent", "tea"}, new String[]{"ten", "tea", "to"}).equals("1 0 1 4"), "dry tea");
        check(runDeleteCase(tw, new String[]{"tent", "tea", "te"}, new String[]{"ten", "to"}).equals("1 1 4"), "dry te missing");
        // quiz: delete apple from {apple, app, bat}
        check(runDeleteCase(new String[]{"apple", "app", "bat"}, new String[]{"apple"}, new String[]{"app"}).equals("1 6"), "quiz delete apple");
        // more delete edge cases
        check(runDeleteCase(new String[]{"a"}, new String[]{"a"}, new String[]{"a"}).equals("0 0"), "delete only word");
        check(runDeleteCase(new String[]{"abc"}, new String[]{"abcd", "ab", "x"}, new String[]{"abc"}).equals("1 3"), "delete missing");
        check(runDeleteCase(new String[]{"abc", "abd"}, new String[]{"abc"}, new String[]{"abc", "abd"}).equals("0 1 3"), "delete branch");
        check(runDeleteCase(new String[]{"ab", "abcd"}, new String[]{"abcd"}, new String[]{"ab", "abcd"}).equals("1 0 2"), "delete stops at word");
        check(runDeleteCase(new String[]{"ab"}, new String[]{"ab", "ab"}, new String[]{"ab"}).equals("0 0"), "delete twice");
        TrieNode r0 = new TrieNode(); deleteWord(r0, "x");
        check(countNodes(r0) == 0, "delete on empty");

        // counter delete
        Node cd = new Node();
        for (String w : new String[]{"app", "apple", "bat", "app"}) insert(cd, w);
        deleteWithCounters(cd, "app");
        check(search(cd, "app") && countPrefix(cd, "app") == 2, "counter delete one copy");
        deleteWithCounters(cd, "app");
        check(!search(cd, "app") && search(cd, "apple") && countPrefix(cd, "a") == 1, "counter delete second copy");
        deleteWithCounters(cd, "ap");  // not a word
        check(countPrefix(cd, "ap") == 1 && search(cd, "apple"), "counter delete missing");
        deleteWithCounters(cd, "bat");
        check(cd.child['b' - 'a'] == null, "counter delete cuts branch");
        deleteWithCounters(cd, "apple");
        check(countPrefix(cd, "") == 0 && cd.child[0] == null, "counter delete all");

        // shortest unique prefix
        check(Arrays.equals(shortestUniquePrefix(new String[]{"zebra", "dog", "duck", "dove"}),
                new String[]{"z", "dog", "du", "dov"}), "sup 1");
        check(Arrays.equals(shortestUniquePrefix(new String[]{"apple", "ball", "cat"}),
                new String[]{"a", "b", "c"}), "sup 2");
        check(Arrays.equals(shortestUniquePrefix(new String[]{"abc"}), new String[]{"a"}), "sup single");
        check(Arrays.equals(shortestUniquePrefix(new String[]{"aab", "aac"}), new String[]{"aab", "aac"}), "sup full");

        check(Arrays.equals(shortestUniquePrefix(new String[]{"tank", "table", "zoo"}),
                new String[]{"tan", "tab", "z"}), "sup quiz");
        check(Arrays.equals(shortestUniquePrefix(new String[]{"table", "tank", "tiger", "zoo"}),
                new String[]{"tab", "tan", "ti", "z"}), "sup text");
        // contact finder
        check(Arrays.equals(contactFinder(new int[]{0, 0, 1, 1}, new String[]{"hack", "hacker", "hac", "hak"}), new int[]{2, 0}), "cf 1");
        check(Arrays.equals(contactFinder(new int[]{0, 1}, new String[]{"abcde", "abc"}), new int[]{1}), "cf 2");
        check(Arrays.equals(contactFinder(new int[]{1, 0, 1, 0, 1, 1}, new String[]{"a", "ab", "a", "ab", "ab", "abc"}),
                new int[]{0, 1, 2, 0}), "cf order + duplicates");

        // autocomplete
        check(autocomplete(root, "car", 10).equals(List.of("car", "care", "cart")), "auto 1");
        check(autocomplete(root, "ca", 2).equals(List.of("car", "care")), "auto k");
        check(autocomplete(root, "x", 5).isEmpty() && autocomplete(root, "", 10).size() == 5, "auto edge");

        // phone directory
        int[] pd = phoneDirectory(new String[]{"add", "add", "add", "count", "remove", "count", "remove", "count", "count"},
                new String[]{"priya", "pooja", "rahul", "p", "priya", "p", "neha", "pr", "r"});
        check(Arrays.equals(pd, new int[]{2, 1, 0, 1}), "directory " + Arrays.toString(pd));

        // replace roots
        check(replaceWithRoots(new String[]{"cat", "bat", "rat"}, "the cattle was rattled by the battery")
                .equals("the cat was rat by the bat"), "roots 1");
        check(replaceWithRoots(new String[]{"a", "aa", "aaa"}, "aadsfasf absbs bbab cadsfafs")
                .equals("a a bbab cadsfafs"), "roots shortest");
        check(replaceWithRoots(new String[]{"catt", "cat"}, "ca cat catt").equals("ca cat cat"), "roots order");

        // wildcard
        Node wl = new Node();
        for (String w : new String[]{"bad", "dad", "mad"}) insert(wl, w);
        check(!matches(wl, "pad", 0) && matches(wl, "bad", 0) && matches(wl, ".ad", 0) && matches(wl, "b..", 0), "wild 1");
        check(!matches(wl, "b.", 0) && !matches(wl, "...d", 0) && matches(wl, "...", 0) && !matches(wl, "", 0), "wild 2");

        // distinct substrings
        check(distinctSubstrings("aba") == 5 && distinctSubstrings("aaa") == 3 && distinctSubstrings("") == 0, "distinct");
        for (String s : new String[]{"abcab", "banana", "abab", "z"}) check(distinctSubstrings(s) == bruteDistinct(s), "distinct " + s);

        // lcp
        check(longestCommonPrefix(new String[]{"flower", "flow", "flight"}).equals("fl"), "lcp 1");
        check(longestCommonPrefix(new String[]{"dog", "racecar", "car"}).equals(""), "lcp 2");
        check(longestCommonPrefix(new String[]{"ab", "abc"}).equals("ab"), "lcp prefix word");
        check(longestCommonPrefix(new String[]{"same"}).equals("same"), "lcp single");

        // max xor
        check(maxXorPair(new int[]{3, 10, 5, 25, 2, 8}) == 28, "xor 1");
        check(maxXorPair(new int[]{0}) == 0 && maxXorPair(new int[]{7, 7}) == 0, "xor edge");
        Random rnd = new Random(7);
        for (int t = 0; t < 200; t++) {
            int[] a = new int[1 + rnd.nextInt(8)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(Integer.MAX_VALUE);
            check(maxXorPair(a) == bruteXor(a), "xor random");
        }
    }

    public static void main(String[] args) {
        testModule6();
        testModule7();
        System.out.println("ALL PASS");
    }
}
