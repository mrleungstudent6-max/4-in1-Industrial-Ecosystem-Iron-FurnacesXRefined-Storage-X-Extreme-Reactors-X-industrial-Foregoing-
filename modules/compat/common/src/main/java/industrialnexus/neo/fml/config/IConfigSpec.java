package industrialnexus.neo.fml.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import org.jetbrains.annotations.Nullable;

public interface IConfigSpec {
    boolean isEmpty();

    void validateSpec(ModConfig config);

    boolean isCorrect(CommentedConfig config);

    void correct(CommentedConfig config);

    void acceptConfig(@Nullable ILoadedConfig config);

    interface ILoadedConfig {
        CommentedConfig config();

        void save();
    }
}
