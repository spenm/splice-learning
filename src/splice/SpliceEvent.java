package splice;

/**
 * One row of the data file: a place where a gene's RNA is cut differently
 * in tumour tissue than in healthy tissue.
 *
 * This is a "record", which is Java's short way of writing a class whose only
 * job is to hold values. The compiler writes the constructor and the getters.
 */
public record SpliceEvent(
        String gene,
        String eventType,
        double normalPsi,
        double tumorPsi,
        double recurrence,
        String motif,
        int lookAlikes) {

    /**
     * How far the splicing moved between healthy and tumour tissue.
     * Biologists call this "delta PSI". A big number means the tumour is
     * clearly doing something different, which is what we would aim at.
     */
    public double deltaPsi() {
        return Math.abs(tumorPsi - normalPsi);
    }

    /** Which way we would want a drug to push the splicing. */
    public String goal() {
        return tumorPsi > normalPsi ? "push inclusion DOWN" : "push inclusion UP";
    }
}
