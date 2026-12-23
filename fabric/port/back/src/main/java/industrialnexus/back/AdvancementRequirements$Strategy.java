package industrialnexus.back;

import java.util.Collection;
import java.util.List;

public interface AdvancementRequirements$Strategy {
    AdvancementRequirements$Strategy AND = all -> new AdvancementRequirements(all.stream().map(List::of).toList());
    AdvancementRequirements$Strategy OR = all -> new AdvancementRequirements(List.of(List.copyOf(all)));

    AdvancementRequirements create(Collection<String> all);
}
