package io.github.chess_sequel.engine.roster;

import io.github.chess_sequel.engine.pieces.Piece;

import java.util.List;
import java.util.function.Supplier;

/**
 * A named starting team configuration. The piece list is lazily produced by a factory
 * so each call to {@link #build()} returns a fresh set of piece instances.
 *
 * If {@code description} is non-null the selection screen shows descriptive text instead
 * of a board preview — used for kings whose presets start without a visible team layout.
 */
public class TeamPreset {

    public final String name;
    public final String description;
    private final Supplier<List<Piece>> factory;

    public TeamPreset(String name, Supplier<List<Piece>> factory) {
        this(name, null, factory);
    }

    public TeamPreset(String name, String description, Supplier<List<Piece>> factory) {
        this.name = name;
        this.description = description;
        this.factory = factory;
    }

    public List<Piece> build() {
        return factory.get();
    }
}
