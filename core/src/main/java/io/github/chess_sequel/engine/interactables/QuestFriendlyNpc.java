package io.github.chess_sequel.engine.interactables;

import io.github.chess_sequel.engine.GameRun;

/**
 * A hub-resident NPC that drives a questData.json questline.
 * On interaction, shows the pending or ready dialogue for the current quest step,
 * then calls resolveQuestDialogue to advance the step and claim rewards.
 */
public class QuestFriendlyNpc extends NPCPiece {

    private final String questNpcId;

    public QuestFriendlyNpc(GameRun gameRun, int col, int row, String filePath, String questNpcId) {
        super(gameRun, col, row, filePath);
        this.questNpcId = questNpcId;
    }

    @Override
    public void interaction() {
        gameRun.startQuestHubDialogue(questNpcId);
    }
}
