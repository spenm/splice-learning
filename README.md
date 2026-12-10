# splice-learning

A small Java project I wrote to teach myself how RNA splicing works and why
anyone would try to drug it.

Two files, one CSV, no libraries or build tools:

```bash
javac -d out src/splice/*.java
java -cp out splice.Main
```

**The data is made up and the chemistry is a lookup table.** I built this to
understand the shape of the problem, not to design anything. The parts that
would be hard in real life — predicting whether a molecule actually binds — are
exactly the parts I replaced with arithmetic.

## What I was trying to understand

Genes are not read straight through. The cell cuts chunks out of the RNA and
pastes the rest together, and it can make that cut in more than one place.
Tumours often cut differently from healthy tissue, which gives you something to
aim at that healthy cells do not have.

So the pipeline has three questions in it, and I wanted to see them as code:

1. **Where is the splicing different?** Compare how often a piece is kept in
   healthy tissue versus tumour tissue. The gap is called delta PSI.
2. **Which differences are worth chasing?** A big gap in one patient is not a
   drug programme. `score()` combines the gap, how many patients share it, and
   how easy that kind of event is to shift.
3. **What would you even build?** `suggestScaffold()` matches the RNA letters at
   the cut site to a flat ring system reported to like that pattern, and
   `selectivityNote()` warns when the same letters appear thousands of times
   elsewhere in the genome.

## The scoring

```
score = 0.40 * how far the splicing moved
      + 0.40 * how many patients share it
      + 0.20 * how tractable that event type is
```

The weights sum to 1.0 so the score stays between 0 and 1. A real pipeline would
use a trained model here; I used a weighted sum so I could read off exactly why
each gene scored what it did. With the shipped data, 5 of 8 events clear 0.50.

Poison exons get the highest tractability weight because nudging one in or out
switches a protein off or on cleanly. Repeat-driven intron retention gets the
lowest.

## What I know is missing

- No real binding prediction. Whether a molecule sticks to a stretch of RNA is
  the actual hard problem and I have not touched it.
- The scaffold library has three entries chosen by hand.
- Nothing here accounts for whether a molecule could get into a cell.
- `score()` has no validation behind the weights. I picked them because they
  seemed reasonable, which is not the same as them being right.

## Things to try next

- Make the score read its weights from a file, so they can be changed without
  recompiling.
- Add expression level as a fourth signal — a gene the tumour barely transcribes
  is a poor target even if the splicing shift is dramatic.
- Replace the `contains()` motif matching with a real sequence alignment.
- Write the results out as CSV instead of printing them.
