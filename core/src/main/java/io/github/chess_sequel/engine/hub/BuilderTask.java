package io.github.chess_sequel.engine.hub;

import io.github.chess_sequel.engine.GameRun;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public class BuilderTask {
    public final String id;
    public final String name;
    public final String description;
    public final List<String> requiredUnlocks;
    public final int runsRequired;
    public final Consumer<GameRun> onComplete;

    public BuilderTask(String id, String name, String description,
                       List<String> requiredUnlocks, int runsRequired,
                       Consumer<GameRun> onComplete) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.requiredUnlocks = requiredUnlocks;
        this.runsRequired = runsRequired;
        this.onComplete = onComplete;
    }

    public BuilderTask(String id, String name, String description,
                       int runsRequired, Consumer<GameRun> onComplete) {
        this(id, name, description, Collections.emptyList(), runsRequired, onComplete);
    }
}
