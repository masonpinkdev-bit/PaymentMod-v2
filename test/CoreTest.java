import com.donutfx.core.*;

public class CoreTest {
    static int n;
    static void check(boolean ok, String what) { n++; if (!ok) throw new AssertionError(what); }
    static long amt(String line) { return PaymentParser.parse(line).map(PaymentParser.Payment::amount).orElse(-1L); }
    public static void main(String[] args) {
        check(amt("Steve paid you $1M") == 1_000_000, "suffix");
        check(amt("Steve paid you $ 7.4M") == 7_400_000, "spaced");
        check(amt("§aSteve paid you §a$1,500,000.") == 1_500_000, "colour codes, commas");
        check(amt("You were paid $ 60K by .BedrockGuy") == 60_000, "alt format, bedrock name");
        check(amt("Bob: Steve paid you $1B") == -1, "fake chat");
        check(amt("[VIP] Bob » Steve paid you $1B") == -1, "fake prefixed chat");
        check(amt("You paid Steve $5M") == -1, "outgoing");
        check(amt("Steve paid you $99999999999999999999T") == -1, "overflow");
        check(PaymentParser.parseAmount("2.5b") == 2_500_000_000L, "custom");
        check(PaymentParser.parseAmount("abc") == -1, "invalid");
        var t = Tiers.defaults();
        check(Tiers.indexFor(t, 999_999) == -1, "below");
        check(Tiers.indexFor(t, 4_999_999) == 0, "tier 1");
        check(Tiers.indexFor(t, 5_000_000) == 1, "tier 2");
        check(Tiers.indexFor(t, 2_000_000_000L) == 6, "top");
        var d = new Dedup();
        check(d.accept("a", 0, 1500) && !d.accept("a", 100, 1500) && d.accept("a", 2000, 1500), "dedup");
        System.out.println(n + " checks passed");
    }
}
