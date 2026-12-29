package io.github.chess_sequel.engine.pieces.war.strategy;

import io.github.chess_sequel.engine.pieces.ChessClass;
import io.github.chess_sequel.engine.pieces.classic.King;

/**
 * Archives faction — king slot.
 *
 * Moves identically to a standard King but uses Archives-themed assets.
 * Its king powers are called "Pages" — zone-affecting abilities that emanate
 * outward from the Archivist's position (implemented via king power entries in the power system).
 */
public class Archivist extends King {

    public Archivist(int x, int y, boolean isBlack) {
        super(x, y, isBlack, "archivist", ChessClass.STRATEGY);
    }

    @Override
    public String getDescription() {
        return "Moves one square in any direction. Its Pages — powerful aura abilities — radiate from wherever it stands.";
    }
}
