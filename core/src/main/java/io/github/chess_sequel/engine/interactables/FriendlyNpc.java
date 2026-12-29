package io.github.chess_sequel.engine.interactables;

import io.github.chess_sequel.engine.GameRun;
import io.github.chess_sequel.engine.jsonTypes.Dialogue;

import java.util.function.Supplier;

/** General-purpose friendly NPC. Pass a dialogue supplier — static or dynamic — no subclassing needed. */
public class FriendlyNpc extends NPCPiece {

    private final Supplier<Dialogue> dialogueBuilder;

    public FriendlyNpc(GameRun gameRun, int col, int row, String filePath, Supplier<Dialogue> dialogueBuilder) {
        super(gameRun, col, row, filePath);
        this.dialogueBuilder = dialogueBuilder;
    }

    @Override
    public void interaction() {
        gameRun.startHubDialogue(dialogueBuilder.get(), "root");
    }
}
