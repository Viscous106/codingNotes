import java.math.BigInteger;
import java.util.*;

// Tests for learn/parts/20-maths.html (modules m2 Counting, m3 Modular & Fermat).
// Run from ADSA1-exam-notes:  java learn/tests/MathsTest.java
public class MathsTest {
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }

    static final long MOD = 1_000_000_007L;

    // ======================= m2 : Counting =======================

    // ★ Pascal table: C[i][j] = number of ways to choose j items from i items, % M.
    static long[][] pascal(int n, long M) {
        long[][] C = new long[n + 1][n + 1];
        for (int i = 0; i <= n; i++) {
            C[i][0] = 1 % M;                                   // choose nothing: exactly 1 way
            for (int j = 1; j <= i; j++) {
                // item i is either picked (choose j-1 from the rest) or not picked (choose j from the rest)
                C[i][j] = (C[i - 1][j - 1] + C[i - 1][j]) % M;
            }
        }
        return C;
    }

    // ★ Contribution technique: sum of all subarray sums, % 1e9+7.
    static long sumOfAllSubarraySums(int[] a) {
        int n = a.length;
        long total = 0;
        for (int i = 0; i < n; i++) {
            long left = i + 1;                                 // choices for the start: 0..i
            long right = n - i;                                // choices for the end:   i..n-1
            long times = left * right % MOD;                   // subarrays that contain a[i]
            long value = ((a[i] % MOD) + MOD) % MOD;           // make negatives safe
            total = (total + value * times) % MOD;
        }
        return total;
    }

    // Worked example: committee of k people with at least one woman.
    static long committeeWithWoman(int men, int women, int k) {
        long[][] C = pascal(men + women, MOD);
        long all = C[men + women][k];                          // any k people
        long noWoman = (k <= men) ? C[men][k] : 0;             // only men
        return ((all - noWoman) % MOD + MOD) % MOD;            // subtract, keep it positive
    }

    static long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }
    static long lcm(long a, long b) { return a / gcd(a, b) * b; }   // divide first, then multiply

    // Worked example: how many numbers in [1, N] are divisible by A or B or C.
    static long countDivisibleByAny(long N, long A, long B, long C) {
        long ab = lcm(A, B), ac = lcm(A, C), bc = lcm(B, C), abc = lcm(ab, C);
        return N / A + N / B + N / C          // add singles
             - N / ab - N / ac - N / bc        // remove pairs (counted twice)
             + N / abc;                        // add back the triple (removed once too often)
    }

    // Worked example: distinct arrangements of the letters of s, % 1e9+7 (s.length() <= 1000).
    static long distinctArrangements(String s) {
        int n = s.length();
        long[][] C = pascal(n, MOD);
        int[] cnt = new int[26];
        for (char ch : s.toCharArray()) cnt[ch - 'a']++;
        long ways = 1;
        int free = n;                                          // empty positions left
        for (int c = 0; c < 26; c++) {
            if (cnt[c] == 0) continue;
            ways = ways * C[free][cnt[c]] % MOD;               // pick positions for this letter
            free -= cnt[c];
        }
        return ways;
    }

    // Worked example: paths from (0,0) to (R,Cc) (moves: down or right) that pass through (x,y).
    static long pathsThrough(int R, int Cc, int x, int y) {
        if (x < 0 || y < 0 || x > R || y > Cc) return 0;
        long[][] C = pascal(R + Cc, MOD);
        long firstLeg = C[x + y][x];                           // (0,0) -> (x,y): choose which moves are downs
        long secondLeg = C[(R - x) + (Cc - y)][R - x];         // (x,y) -> (R,Cc)
        return firstLeg * secondLeg % MOD;                     // first leg AND second leg -> multiply
    }

    // Worked example: sum of (a[i] XOR a[j]) over all pairs i < j, % 1e9+7.
    static long sumXorAllPairs(int[] a) {
        int n = a.length;
        long total = 0;
        for (int b = 0; b < 31; b++) {
            long ones = 0;
            for (int v : a) if (((v >> b) & 1) == 1) ones++;
            long zeros = n - ones;
            long pairs = ones * zeros % MOD;                   // pairs whose XOR has bit b set
            total = (total + pairs * ((1L << b) % MOD)) % MOD;
        }
        return total;
    }

    // ======================= m3 : Modular & Fermat =======================

    // ★ Fast power: a^b % M in O(log b).
    static long power(long a, long b, long M) {
        long result = 1 % M;
        a %= M;
        if (a < 0) a += M;
        while (b > 0) {
            if ((b & 1) == 1) result = result * a % M;         // this bit is 1: multiply it in
            a = a * a % M;                                     // a, a^2, a^4, a^8, ...
            b >>= 1;                                           // move to the next bit
        }
        return result;
    }

    // Modular inverse of a, when p is prime and a % p != 0 (Fermat).
    static long modInverse(long a, long p) {
        return power(a, p - 2, p);
    }

    // ★ nCr % prime with precomputed factorials.
    static long[] fact, invFact;

    static void precompute(int N) {
        fact = new long[N + 1];
        invFact = new long[N + 1];
        fact[0] = 1;
        for (int i = 1; i <= N; i++) fact[i] = fact[i - 1] * i % MOD;
        invFact[N] = power(fact[N], MOD - 2, MOD);             // one Fermat call
        for (int i = N; i >= 1; i--) invFact[i - 1] = invFact[i] * i % MOD;   // walk backwards
    }

    static long nCr(int n, int r) {
        if (r < 0 || r > n) return 0;
        return fact[n] * invFact[r] % MOD * invFact[n - r] % MOD;
    }

    // Worked example: probability that 2 cards drawn from red+black are both red, as P * Q^-1 % MOD.
    static long bothRedProbability(int red, int black) {
        long P = (long) red * (red - 1) / 2 % MOD;             // C(red, 2)
        long total = red + black;
        long Q = total * (total - 1) / 2 % MOD;                // C(red+black, 2)
        return P * modInverse(Q, MOD) % MOD;
    }

    // Worked example: many queries "binary strings of length n with exactly k ones".
    static long[] binaryStringQueries(int[][] queries) {
        int maxN = 0;
        for (int[] q : queries) maxN = Math.max(maxN, q[0]);
        precompute(maxN);                                      // once, O(maxN)
        long[] ans = new long[queries.length];
        for (int i = 0; i < queries.length; i++) ans[i] = nCr(queries[i][0], queries[i][1]);   // O(1) each
        return ans;
    }

    // ★ Binary search on the answer: time of the K-th blink of lamps blinking every A and B seconds.
    static long kthBlink(long A, long B, long K) {
        long L = lcm(A, B);
        long lo = 1, hi = K * Math.min(A, B);                  // the K-th multiple of the smaller one is enough
        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            long count = mid / A + mid / B - mid / L;          // blinks in [1, mid]
            if (count >= K) hi = mid;                          // mid works, try smaller
            else lo = mid + 1;                                 // too few blinks, go right
        }
        return lo;
    }

    // Worked example: 1 + r + r^2 + ... + r^(n-1)  % MOD.
    static long geometricSum(long r, long n) {
        r %= MOD;
        if (r < 0) r += MOD;
        if (r == 1) return n % MOD;                            // every term is 1; formula would divide by 0
        long top = (power(r, n, MOD) - 1 + MOD) % MOD;         // r^n - 1
        long bottom = (r - 1 + MOD) % MOD;                     // r - 1
        return top * modInverse(bottom, MOD) % MOD;
    }

    // Worked example: n-th number made only of digits 4 and 7 (1-indexed): 4, 7, 44, 47, 74, 77, 444 ...
    static String nthLucky(long n) {
        StringBuilder sb = new StringBuilder();
        while (n > 0) {
            n--;                                               // shift to 0-indexed (the Excel trick)
            sb.append(n % 2 == 0 ? '4' : '7');
            n /= 2;
        }
        return sb.reverse().toString();
    }

    // Base conversion (k >= 2).
    static String toBase(long n, int k) {
        if (n == 0) return "0";
        StringBuilder sb = new StringBuilder();
        while (n > 0) {
            sb.append(n % k);                                  // last digit
            n /= k;                                            // drop it
        }
        return sb.reverse().toString();
    }

    static long fromBase(String digits, int k) {
        long n = 0;
        for (char ch : digits.toCharArray()) n = n * k + (ch - '0');
        return n;
    }

    // All divisors in O(sqrt n).
    static List<Long> divisors(long n) {
        List<Long> small = new ArrayList<>(), big = new ArrayList<>();
        for (long i = 1; i * i <= n; i++) {
            if (n % i == 0) {
                small.add(i);
                if (i != n / i) big.add(n / i);                // the partner divisor
            }
        }
        Collections.reverse(big);
        small.addAll(big);
        return small;                                          // sorted
    }

    // Sieve of Eratosthenes: isPrime[0..n].
    static boolean[] sieve(int n) {
        boolean[] isPrime = new boolean[n + 1];
        Arrays.fill(isPrime, true);
        isPrime[0] = false;
        if (n >= 1) isPrime[1] = false;
        for (int i = 2; (long) i * i <= n; i++) {
            if (!isPrime[i]) continue;
            for (int j = i * i; j <= n; j += i) isPrime[j] = false;   // cross out multiples
        }
        return isPrime;
    }

    // Trailing zeros of n! (count the factors of 5).
    static long trailingZeros(long n) {
        long count = 0;
        while (n > 0) {
            n /= 5;
            count += n;
        }
        return count;
    }

    // ======================= brute forces for testing =======================
    static long bruteSubarray(int[] a) {
        long s = 0;
        for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) for (int k = i; k <= j; k++) s += a[k];
        return ((s % MOD) + MOD) % MOD;
    }

    static BigInteger bigC(int n, int r) {
        BigInteger x = BigInteger.ONE;
        for (int i = 0; i < r; i++) x = x.multiply(BigInteger.valueOf(n - i)).divide(BigInteger.valueOf(i + 1));
        return x;
    }

    static long bruteArrangements(String s) {
        Set<String> seen = new HashSet<>();
        permute(s.toCharArray(), 0, seen);
        return seen.size();
    }

    static void permute(char[] a, int i, Set<String> seen) {
        if (i == a.length) { seen.add(new String(a)); return; }
        for (int j = i; j < a.length; j++) {
            char t = a[i]; a[i] = a[j]; a[j] = t;
            permute(a, i + 1, seen);
            t = a[i]; a[i] = a[j]; a[j] = t;
        }
    }

    static long brutePaths(int r, int c, int R, int Cc, int x, int y, boolean seen) {
        if (r == x && c == y) seen = true;
        if (r == R && c == Cc) return seen ? 1 : 0;
        long s = 0;
        if (r < R) s += brutePaths(r + 1, c, R, Cc, x, y, seen);
        if (c < Cc) s += brutePaths(r, c + 1, R, Cc, x, y, seen);
        return s;
    }

    public static void main(String[] args) {
        Random rnd = new Random(7);

        // ---- pascal
        long[][] P = pascal(60, Long.MAX_VALUE);
        for (int n = 0; n <= 60; n++) for (int r = 0; r <= n; r++)
            check(P[n][r] == bigC(n, r).longValueExact(), "pascal " + n + " " + r);
        long[][] P10 = pascal(30, 10);
        for (int n = 0; n <= 30; n++) for (int r = 0; r <= n; r++)
            check(P10[n][r] == bigC(n, r).mod(BigInteger.TEN).longValue(), "pascal mod 10");
        check(pascal(0, 1)[0][0] == 0, "pascal mod 1");
        check(P[5][2] == 10 && P[6][3] == 20 && P[6][2] == 15 && P[7][2] == 21, "small nCr");
        long rowSum = 0; for (int r = 0; r <= 10; r++) rowSum += P[10][r];
        check(rowSum == 1024, "row sum 2^n");

        // ---- contribution
        check(sumOfAllSubarraySums(new int[]{1, 2, 3}) == 20, "subarray 123");
        check(sumOfAllSubarraySums(new int[]{}) == 0, "subarray empty");
        check(sumOfAllSubarraySums(new int[]{5}) == 5, "subarray single");
        check(sumOfAllSubarraySums(new int[]{-1, 4}) == bruteSubarray(new int[]{-1, 4}), "subarray negative");
        for (int t = 0; t < 200; t++) {
            int n = rnd.nextInt(12);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = rnd.nextInt(2_000_000_001) - 1_000_000_000;
            check(sumOfAllSubarraySums(a) == bruteSubarray(a), "subarray random");
        }
        int[] big = new int[100000]; Arrays.fill(big, 1_000_000_000);
        long expect = 0;
        for (int i = 0; i < big.length; i++) expect = (expect + 1_000_000_000L * ((long) (i + 1) * (big.length - i) % MOD)) % MOD;
        check(sumOfAllSubarraySums(big) == expect, "subarray big");

        // ---- committee
        check(committeeWithWoman(4, 3, 3) == 31, "committee 4 3 3");     // C(7,3)=35, C(4,3)=4
        check(committeeWithWoman(2, 3, 3) == 10, "committee no all-men");
        check(committeeWithWoman(5, 0, 2) == 0, "committee no women");
        check(committeeWithWoman(0, 4, 2) == 6, "committee only women");
        check(committeeWithWoman(500, 500, 500) == bigC(1000, 500).subtract(bigC(500, 500)).mod(BigInteger.valueOf(MOD)).longValue(), "committee big");

        // ---- inclusion-exclusion
        check(countDivisibleByAny(100, 2, 3, 5) == 74, "IE 100");
        check(countDivisibleByAny(20, 4, 6, 6) == 7, "IE dup");
        check(countDivisibleByAny(1, 2, 3, 5) == 0, "IE 1");
        for (int t = 0; t < 300; t++) {
            long N = rnd.nextInt(500) + 1, A = rnd.nextInt(20) + 1, B = rnd.nextInt(20) + 1, C = rnd.nextInt(20) + 1;
            long b = 0; for (long x = 1; x <= N; x++) if (x % A == 0 || x % B == 0 || x % C == 0) b++;
            check(countDivisibleByAny(N, A, B, C) == b, "IE random");
        }
        check(countDivisibleByAny(1_000_000_000_000_000_000L, 999_983, 999_979, 1_000_000) > 0, "IE large no overflow");

        // ---- arrangements
        check(distinctArrangements("banana") == 60, "banana");
        check(distinctArrangements("mississippi") == 34650, "mississippi");
        check(distinctArrangements("a") == 1 && distinctArrangements("") == 1, "arr tiny");
        check(distinctArrangements("aaaa") == 1, "arr same");
        for (String s : new String[]{"abcab", "aabbc", "xyzzy", "abcdefg"})
            check(distinctArrangements(s) == bruteArrangements(s), "arr brute " + s);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) sb.append((char) ('a' + i % 26));
        BigInteger mult = BigInteger.ONE; // 1000! / prod(cnt!)
        for (int i = 2; i <= 1000; i++) mult = mult.multiply(BigInteger.valueOf(i));
        int[] cnt = new int[26]; for (int i = 0; i < 1000; i++) cnt[i % 26]++;
        for (int c : cnt) { BigInteger f = BigInteger.ONE; for (int i = 2; i <= c; i++) f = f.multiply(BigInteger.valueOf(i)); mult = mult.divide(f); }
        check(distinctArrangements(sb.toString()) == mult.mod(BigInteger.valueOf(MOD)).longValue(), "arr 1000");

        // ---- paths through
        check(pathsThrough(2, 3, 1, 1) == 6, "paths 2 3 via 1 1");   // C(2,1) * C(3,1)
        check(pathsThrough(3, 3, 1, 2) == bigC(3, 1).longValue() * bigC(3, 2).longValue(), "paths 3 3");
        check(pathsThrough(2, 2, 5, 0) == 0, "paths outside");
        for (int R = 0; R <= 5; R++) for (int Cc = 0; Cc <= 5; Cc++) for (int x = 0; x <= R; x++) for (int y = 0; y <= Cc; y++)
            check(pathsThrough(R, Cc, x, y) == brutePaths(0, 0, R, Cc, x, y, false), "paths brute");

        // ---- xor pairs
        check(sumXorAllPairs(new int[]{1, 2, 3}) == 6, "xor 123");   // 3 + 2 + 1
        check(sumXorAllPairs(new int[]{7}) == 0 && sumXorAllPairs(new int[]{}) == 0, "xor tiny");
        for (int t = 0; t < 200; t++) {
            int n = rnd.nextInt(30);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = rnd.nextInt(Integer.MAX_VALUE);
            long b = 0; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) b = (b + (a[i] ^ a[j])) % MOD;
            check(sumXorAllPairs(a) == b, "xor random");
        }

        // ---- power
        check(power(3, 5, 7) == 5, "3^5 mod 7");
        check(power(3, 13, 7) == 3, "3^13 mod 7");
        check(power(2, 10, 1000) == 24, "2^10 mod 1000");
        check(power(5, 0, 7) == 1 && power(5, 0, 1) == 0, "power b=0");
        check(power(0, 0, 7) == 1 && power(0, 5, 7) == 0, "power 0");
        check(power(-2, 3, 7) == 6, "power negative base");             // -8 mod 7 = 6
        check(power(2, 1_000_000_006L, MOD) == 1, "fermat 2");
        for (int t = 0; t < 300; t++) {
            long a = rnd.nextInt(1_000_000_000), b = rnd.nextInt(1_000_000), m = rnd.nextInt(1_000_000_000) + 1;
            check(power(a, b, m) == BigInteger.valueOf(a).modPow(BigInteger.valueOf(b), BigInteger.valueOf(m)).longValue(), "power random");
        }
        check(power(123456789, 1_000_000_000_000_000_000L, MOD) == BigInteger.valueOf(123456789).modPow(BigInteger.TEN.pow(18), BigInteger.valueOf(MOD)).longValue(), "power huge exp");
        // exponent reduction mod (p-1) works when a % p != 0
        long e = 1_000_000_000_000_000_000L;
        check(power(7, e % (MOD - 1), MOD) == power(7, e, MOD), "exp reduce");
        check(power(MOD, (MOD - 1) % (MOD - 1), MOD) == 1 && power(MOD, MOD - 1, MOD) == 0, "a%p==0 trap");

        // ---- inverse
        check(modInverse(3, 7) == 5, "inv 3 mod 7");
        check(modInverse(2, MOD) == 500_000_004L, "inv 2");
        for (int t = 0; t < 100; t++) {
            long a = rnd.nextInt(1_000_000_000) + 1;
            check(a * modInverse(a, MOD) % MOD == 1, "inv random");
        }
        check(7 * modInverse(2, MOD) % MOD == 500_000_007L, "7/2");

        // ---- nCr precompute
        precompute(1000);
        long[][] PM = pascal(1000, MOD);
        for (int n = 0; n <= 1000; n += 7) for (int r = 0; r <= n; r++) check(nCr(n, r) == PM[n][r], "nCr vs pascal");
        check(nCr(5, 7) == 0 && nCr(5, -1) == 0 && nCr(0, 0) == 1, "nCr edges");
        precompute(1_000_000);
        check(nCr(1_000_000, 3) == bigC(1_000_000, 3).mod(BigInteger.valueOf(MOD)).longValue(), "nCr 1e6");
        check(nCr(1_000_000, 500_000) == nCr(1_000_000, 500_000) && nCr(10, 3) == 120, "nCr ok");

        // ---- both red
        check(bothRedProbability(2, 2) == modInverse(6, MOD), "both red 1/6");       // 1/6
        check(bothRedProbability(3, 1) == 500_000_004L, "both red 1/2");             // 3/6
        check(bothRedProbability(5, 0) == 1, "only red");
        check(bothRedProbability(1, 5) == 0, "one red");
        check(bothRedProbability(100000, 100000) * (200000L * 199999 / 2 % MOD) % MOD == 100000L * 99999 / 2 % MOD, "both red big");

        // ---- queries
        long[] qa = binaryStringQueries(new int[][]{{4, 2}, {5, 0}, {5, 5}, {3, 4}, {1_000_000, 3}});
        check(qa[0] == 6 && qa[1] == 1 && qa[2] == 1 && qa[3] == 0, "queries small");
        check(qa[4] == bigC(1_000_000, 3).mod(BigInteger.valueOf(MOD)).longValue(), "queries big");

        // ---- kth blink
        check(kthBlink(2, 3, 4) == 6, "blink 2 3 4");      // 2 3 4 6
        check(kthBlink(4, 6, 7) == 20, "blink 4 6 7");      // 4 6 8 12 16 18 20
        check(kthBlink(5, 5, 3) == 15, "blink same");
        check(kthBlink(1, 1_000_000_000, 1) == 1, "blink 1");
        for (int t = 0; t < 300; t++) {
            long A = rnd.nextInt(30) + 1, B = rnd.nextInt(30) + 1, K = rnd.nextInt(200) + 1;
            long x = 0, c = 0; while (c < K) { x++; if (x % A == 0 || x % B == 0) c++; }
            check(kthBlink(A, B, K) == x, "blink random");
        }
        check(kthBlink(40000, 39999, 1_000_000_000L) > 0, "blink large");

        // ---- geometric
        check(geometricSum(2, 4) == 15, "geo 2 4");
        check(geometricSum(3, 1) == 1 && geometricSum(3, 0) == 0, "geo tiny");
        check(geometricSum(1, 10) == 10, "geo r=1");
        check(geometricSum(MOD + 1, 5) == 5, "geo r%p==1");
        for (int t = 0; t < 100; t++) {
            long r = rnd.nextInt(1_000_000_000), n = rnd.nextInt(2000);
            long s = 0, term = 1; for (int i = 0; i < n; i++) { s = (s + term) % MOD; term = term * (r % MOD) % MOD; }
            check(geometricSum(r, n) == s, "geo random");
        }

        // ---- lucky / base
        String[] lucky = {"", "4", "7", "44", "47", "74", "77", "444", "447"};
        for (int i = 0; i < lucky.length; i++) check(nthLucky(i).equals(lucky[i]), "lucky " + i);
        check(nthLucky(1_000_000_000L).length() == 29, "lucky big");
        check(toBase(10, 2).equals("1010") && toBase(100, 7).equals("202") && toBase(0, 7).equals("0"), "toBase");
        check(fromBase("202", 7) == 100 && fromBase("1010", 2) == 10, "fromBase");
        for (int t = 0; t < 100; t++) { long n = rnd.nextInt(Integer.MAX_VALUE); int k = rnd.nextInt(9) + 2; check(fromBase(toBase(n, k), k) == n && toBase(n, k).equals(Long.toString(n, k)), "base round"); }

        // ---- gcd / lcm / divisors / sieve / zeros
        check(gcd(48, 18) == 6 && gcd(7, 0) == 7 && gcd(0, 7) == 7, "gcd");
        check(lcm(4, 6) == 12 && lcm(1_000_000_000L, 999_999_999L) == 999_999_999_000_000_000L, "lcm");
        check(divisors(36).equals(List.of(1L, 2L, 3L, 4L, 6L, 9L, 12L, 18L, 36L)), "div 36");
        check(divisors(1).equals(List.of(1L)) && divisors(13).equals(List.of(1L, 13L)), "div small");
        check(divisors(72).size() == 12, "div 72");
        boolean[] pr = sieve(30);
        List<Integer> ps = new ArrayList<>(); for (int i = 0; i <= 30; i++) if (pr[i]) ps.add(i);
        check(ps.equals(List.of(2, 3, 5, 7, 11, 13, 17, 19, 23, 29)), "sieve");
        check(!sieve(1)[1] && !sieve(0)[0], "sieve tiny");
        int pc = 0; boolean[] pr6 = sieve(1_000_000); for (boolean b : pr6) if (b) pc++;
        check(pc == 78498, "sieve 1e6");
        check(trailingZeros(100) == 24 && trailingZeros(25) == 6 && trailingZeros(4) == 0, "zeros");

        // ---- quiz numbers (printed so the quiz answers are confirmed by running code)
        int x = 100000; int y = x * x;
        check(y == 1410065408, "int overflow value");
        check(((2 - 5) % 7) == -3 && (((2 - 5) % 7) + 7) % 7 == 4, "java negative mod");
        check(countDivisibleByAny(100, 2, 3, 3) == 67, "2 or 3 up to 100");
        check(sumOfAllSubarraySums(new int[]{2, 4}) == 12, "quiz subarray 2 4");
        check(P[5][2] == 10, "grid (2,3) paths");
        check((1 + 2 + 3) * (1 << 2) == 24, "subset sums");
        check(4 * 5 * 3 - 1 == 59, "menu");
        check(modInverse(4, 5) == 4 && 12 % 5 * modInverse(4, 5) % 5 == 3 && (12 % 5) / (4 % 5) == 0, "12/4 mod 5");
        check(7 * modInverse(2, MOD) % MOD == 500_000_007L, "dice 7/2");
        check(power(10, 4, Long.MAX_VALUE) - power(9, 4, Long.MAX_VALUE) == 3439, "PIN at least one 7");
        check(countDivisibleByAny(20, 2, 3, 3) == 13, "1..20 by 2 or 3");
        check(kthBlink(4, 6, 7) == 20 && (23 / 4 + 23 / 6 - 23 / 12) == 7, "largest x count<=K lands on 23");
        check(P[4][2] == 6 && P[4][1] == P[4][3] && P[7][2] == 21 && P[4][2] == 6, "stars >=1: C(4,2)=6");
        System.out.println("quiz: 3^5%7=" + power(3, 5, 7) + " inv3mod7=" + modInverse(3, 7) + " 2^10%1000=" + power(2, 10, 1000)
            + " overflow=" + y + " (2-5)%7=" + ((2 - 5) % 7) + " zeros100!=" + trailingZeros(100) + " gcd48,18=" + gcd(48, 18)
            + " banana=" + distinctArrangements("banana") + " stars(5,3)=" + P[7][2] + " IE100=" + countDivisibleByAny(100, 2, 3, 3)
            + " blink(4,6,7)=" + kthBlink(4, 6, 7) + " 2^100%13=" + power(2, 100, 13));

        System.out.println("ALL PASS");
    }
}
