package industrialnexus.extremereactors;

/** Identifies a part block: which machine it belongs to, its grade and its job. */
public record Part(Kind kind, Tier tier, PartType type) {
}
