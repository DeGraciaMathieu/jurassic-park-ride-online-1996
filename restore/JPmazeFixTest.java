import java.net.URL;

// Run with: java -ea (see restore/test.sh)
public class JPmazeFixTest {
    public static void main(String[] args) throws Exception {
        URL base = new URL("https://x.github.io/repo/jpmaze/play.html");

        URL dead = new URL("http://jurassic.unicity.com/blank2.html");
        assert JPmazeFix.localize(base, dead).toString().equals("https://x.github.io/repo/blank2.html")
            : JPmazeFix.localize(base, dead);

        URL external = new URL("http://www.universalstudios.com/");
        assert JPmazeFix.localize(base, external) == external;
    }
}
