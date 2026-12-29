package io.github.chess_sequel.engine.interactables;

import io.github.chess_sequel.engine.GameRun;
import io.github.chess_sequel.engine.hub.BuilderTask;
import io.github.chess_sequel.engine.jsonTypes.Dialogue;
import io.github.chess_sequel.engine.jsonTypes.DialogueChoice;
import io.github.chess_sequel.engine.jsonTypes.DialogueNode;
import io.github.chess_sequel.engine.save.PersistentData;

import java.util.ArrayList;
import java.util.List;

/** Friendly hub NPC that manages construction tasks. Dialogue is built dynamically from task state. */
public class BuilderNpc extends NPCPiece {

    private final List<BuilderTask> tasks;

    public BuilderNpc(GameRun gameRun, int col, int row, List<BuilderTask> tasks) {
        super(gameRun, col, row, "pieces/classic/white-king.png"); // placeholder sprite
        this.tasks = tasks;
    }

    @Override
    public void interaction() {
        gameRun.startHubDialogue(buildDialogue(), "root");
    }

    private Dialogue buildDialogue() {
        PersistentData pd = gameRun.getPersistentData();
        Dialogue d = new Dialogue();
        d.nodes = new ArrayList<>();
        d.entry = "root";

        String activeId = pd.activeBuilderTaskId;

        if (activeId != null) {
            BuilderTask active = findTask(activeId);
            String name = active != null ? active.name : activeId;
            int remaining = pd.builderTaskRunsRemaining;
            DialogueNode root = node("root",
                "I'm working on the " + name + ". "
                + remaining + " run" + (remaining == 1 ? "" : "s") + " to go. Keep heading out there.");
            root.choices = choices(choice("Got it.", "end"));
            d.nodes.add(root);
        } else {
            List<BuilderTask> available = availableTasks(pd);
            String greeting = available.isEmpty()
                ? "Nothing more I can build right now. You let me know when you need something."
                : "There's work to be done here. What do you need built?";
            DialogueNode root = node("root", greeting);
            root.choices = new ArrayList<>();
            for (BuilderTask task : available) {
                String offerId = "offer-" + task.id;
                String label = task.name + " — " + task.description
                    + " (" + task.runsRequired + " run" + (task.runsRequired == 1 ? "" : "s") + ")";
                root.choices.add(choice(label, offerId));
                final BuilderTask t = task;
                DialogueNode confirm = node(offerId,
                    "I'll get started. Come back after "
                    + t.runsRequired + " run" + (t.runsRequired == 1 ? "" : "s") + ".");
                confirm.onResolve = () -> {
                    pd.activeBuilderTaskId = t.id;
                    pd.builderTaskRunsRemaining = t.runsRequired;
                    gameRun.saveProgress();
                };
                d.nodes.add(confirm);
            }
            root.choices.add(choice("Maybe later.", "end"));
            d.nodes.add(root);
        }

        d.nodes.add(node("end", null));
        return d;
    }

    private List<BuilderTask> availableTasks(PersistentData pd) {
        List<BuilderTask> result = new ArrayList<>();
        for (BuilderTask task : tasks) {
            if (pd.hasUnlock("built-" + task.id)) continue;
            if (task.id.equals(pd.activeBuilderTaskId)) continue;
            boolean prereqsMet = task.requiredUnlocks.stream().allMatch(pd::hasUnlock);
            if (prereqsMet) result.add(task);
        }
        return result;
    }

    private BuilderTask findTask(String id) {
        for (BuilderTask t : tasks) {
            if (t.id.equals(id)) return t;
        }
        return null;
    }

    private static DialogueNode node(String id, String line) {
        DialogueNode n = new DialogueNode();
        n.id = id;
        if (line != null) {
            n.lines = new ArrayList<>();
            n.lines.add(line);
        }
        return n;
    }

    private static DialogueChoice choice(String text, String next) {
        DialogueChoice c = new DialogueChoice();
        c.text = text;
        c.next = next;
        return c;
    }

    @SafeVarargs
    private static ArrayList<DialogueChoice> choices(DialogueChoice... items) {
        ArrayList<DialogueChoice> list = new ArrayList<>();
        for (DialogueChoice c : items) list.add(c);
        return list;
    }
}
