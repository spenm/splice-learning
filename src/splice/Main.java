package splice;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * A practice project: read some made-up splicing data, pick out the events
 * that look worth aiming a drug at, and suggest a starting point for a
 * molecule that might shift them.
 *
 * I wrote this to learn the vocabulary of RNA splicing. The data is invented
 * and the "molecule design" is a lookup table, not chemistry.
 *
 *   javac -d out src/splice/*.java
 *   java -cp out splice.Main
 */
public class Main {

    /** Events scoring this high or above get a suggested molecule. */
    static final double THRESHOLD = 0.50;

    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length > 0 ? args[0] : "data/splice_events.csv");
        List<SpliceEvent> events = readFile(file);
        System.out.println("Read " + events.size() + " events from " + file);

        System.out.println();
        System.out.println("WHICH EVENTS LOOK WORTH TARGETING?");
        System.out.println("-".repeat(64));

        List<SpliceEvent> worthTargeting = new ArrayList<>();
        for (SpliceEvent event : events) {
            double score = score(event);
            boolean pass = score >= THRESHOLD;
            if (pass) {
                worthTargeting.add(event);
            }
            System.out.printf("%-8s %-17s score %.2f  %s%n",
                    event.gene(), event.eventType(), score, pass ? "yes" : "no");
        }

        System.out.println();
        System.out.println("STARTING POINTS FOR A MOLECULE");
        System.out.println("-".repeat(64));

        for (SpliceEvent event : worthTargeting) {
            System.out.printf("%s%n", event.gene());
            System.out.printf("   motif       %s%n", event.motif());
            System.out.printf("   goal        %s%n", event.goal());
            System.out.printf("   scaffold    %s%n", suggestScaffold(event.motif()));
            System.out.printf("   worry       %s%n", selectivityNote(event.lookAlikes()));
            System.out.println();
        }

        System.out.println("Remember: invented data, invented chemistry. This is a learning");
        System.out.println("exercise about how the pipeline is shaped, not a real design.");
    }

    /**
     * Reads the CSV into SpliceEvent objects, skipping comment lines and the
     * header row.
     */
    static List<SpliceEvent> readFile(Path file) throws IOException {
        List<SpliceEvent> events = new ArrayList<>();
        boolean headerSeen = false;

        for (String line : Files.readAllLines(file)) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (!headerSeen) {
                headerSeen = true;
                continue;
            }

            String[] c = line.split(",");
            events.add(new SpliceEvent(
                    c[0],
                    c[1],
                    Double.parseDouble(c[2]),
                    Double.parseDouble(c[3]),
                    Double.parseDouble(c[4]),
                    c[5],
                    Integer.parseInt(c[6])));
        }
        return events;
    }

    /**
     * A score from 0 to 1, built out of three things I can actually justify:
     * how far the splicing moved, how many patients share it, and how easy
     * that kind of event is to shift. The weights add up to 1.0 on purpose.
     *
     * A real pipeline would use a trained model here. This is a weighted sum
     * so that I can read off exactly why something scored what it did.
     */
    static double score(SpliceEvent event) {
        double moved = event.deltaPsi();
        double shared = event.recurrence();
        double tractable = typeWeight(event.eventType());

        double total = 0.40 * moved + 0.40 * shared + 0.20 * tractable;
        return Math.round(total * 100.0) / 100.0;
    }

    /**
     * Some kinds of event are much easier to shift with a small molecule.
     * A poison exon is the friendliest: nudging it in or out switches the
     * protein off or on. Repeat-driven intron retention is the hardest.
     */
    static double typeWeight(String eventType) {
        return switch (eventType) {
            case "POISON_EXON" -> 1.00;
            case "EXON_SKIPPING" -> 0.85;
            case "ALT_5SS" -> 0.65;
            case "ALT_3SS" -> 0.60;
            default -> 0.40;
        };
    }

    /**
     * Picks a chemical starting point by looking at the motif. Flat ring
     * systems stack against RNA bases, so each one here is matched to the
     * RNA pattern it is reported to prefer. This is a lookup, nothing more.
     */
    static String suggestScaffold(String motif) {
        if (motif.contains("GGUAAGU")) {
            return "pyridazine-amide  (likes the classic GGUAAGU cut site)";
        }
        if (motif.contains("CAGGU")) {
            return "coumarin-sulfonamide  (likes CAGGU)";
        }
        if (motif.contains("UUCCAG")) {
            return "quinazoline  (likes pyrimidine stretches)";
        }
        return "no good match in my small library yet";
    }

    /**
     * If the same motif appears thousands of times elsewhere in the genome,
     * a molecule that recognises it will hit all of those too.
     */
    static String selectivityNote(int lookAlikes) {
        if (lookAlikes < 500) {
            return lookAlikes + " look-alikes genome-wide, fairly clean";
        }
        if (lookAlikes < 3000) {
            return lookAlikes + " look-alikes, some off-target risk";
        }
        return lookAlikes + " look-alikes, probably too common to target safely";
    }
}
