package io.github.chess_sequel.gui.gameScreen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.chess_sequel.ProjectName;
import io.github.chess_sequel.engine.GameRun;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.roster.KingDef;
import io.github.chess_sequel.engine.roster.KingRoster;
import io.github.chess_sequel.engine.roster.PieceRegistry;
import io.github.chess_sequel.engine.save.PersistentData;
import io.github.chess_sequel.engine.save.SaveManager;
import io.github.chess_sequel.gui.TextureCache;

import java.util.*;

/**
 * Pre-run screen where the player assembles their team from recruited hub pieces.
 * Faction tabs along the top filter the piece list on the left; pieces are dragged
 * onto the board grid to slot them. The king occupies slot (0,0) and cannot be moved.
 * Confirming starts the pending section run with the assembled team.
 */
public class ArmyAssemblyScreen implements Screen {

    private static final int BOARD_COLS = 4;
    private static final int BOARD_ROWS = 2;
    private static final int MAX_PIECES = 5; // king + 4 others

    private final ProjectName game;
    private final GameRun gameRun;
    private final GameScreen returnScreen;

    private Stage stage;
    private BitmapFont font;
    private DragAndDrop dnd;

    // slot 0 = king (fixed). Other slots hold recruited piece IDs or null.
    private final String[] slots = new String[BOARD_COLS * BOARD_ROWS];

    private String selectedFaction;
    private List<String> factions;

    private Table pieceListTable;
    private Table boardTable;
    private String kingIconPath;

    public ArmyAssemblyScreen(ProjectName game, GameRun gameRun, GameScreen returnScreen) {
        this.game = game;
        this.gameRun = gameRun;
        this.returnScreen = returnScreen;
    }

    @Override
    public void show() {
        font = new BitmapFont();
        dnd = new DragAndDrop();
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        PersistentData pd = SaveManager.load();
        factions = buildFactionList(pd);
        selectedFaction = factions.isEmpty() ? null : factions.get(0);
        slots[0] = "__king__";

        int kingIdx = Math.max(0, Math.min(pd.selectedKingIndex, KingRoster.KINGS.size() - 1));
        kingIconPath = KingRoster.KINGS.get(kingIdx).buildKing().getFilePath();

        buildLayout(pd);
    }

    private List<String> buildFactionList(PersistentData pd) {
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        seen.add("classic"); // always present
        int idx = Math.max(0, Math.min(pd.selectedKingIndex, KingRoster.KINGS.size() - 1));
        seen.add(KingRoster.KINGS.get(idx).faction.name().toLowerCase());
        for (String id : pd.recruitedPieceIds) {
            PieceRegistry.Entry e = PieceRegistry.get(id);
            if (e != null) seen.add(e.faction);
        }
        return new ArrayList<>(seen);
    }

    private void buildLayout(PersistentData pd) {
        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        // Top: faction tabs
        Table topBar = new Table();
        topBar.setBackground(game.skin.getDrawable("blue"));
        topBar.left().pad(6);
        for (String faction : factions) {
            addFactionTab(topBar, faction, pd);
        }
        root.add(topBar).growX().height(52).colspan(2).row();

        // Left: piece list
        Table leftOuter = new Table();
        leftOuter.setBackground(game.skin.getDrawable("blue"));
        leftOuter.top().pad(8);
        pieceListTable = new Table();
        pieceListTable.top();
        ScrollPane pieceScrollPane = new ScrollPane(pieceListTable);
        pieceScrollPane.setFlickScroll(false);
        leftOuter.add(pieceScrollPane).grow();
        root.add(leftOuter).width(200).growY();

        // Right: board + confirm
        Table rightOuter = new Table();
        rightOuter.setBackground(game.skin.getDrawable("red"));
        rightOuter.pad(16);

        rightOuter.add(new Label("Assemble Your Team",
            new Label.LabelStyle(font, Color.WHITE))).padBottom(12).row();

        boardTable = new Table();
        rightOuter.add(boardTable).grow().row();

        TextButton.TextButtonStyle confirmStyle = new TextButton.TextButtonStyle();
        confirmStyle.font = font;
        confirmStyle.fontColor = Color.BLACK;
        confirmStyle.up = game.skin.getDrawable("yellow");
        TextButton confirmBtn = new TextButton("Head Out", confirmStyle);
        confirmBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) { confirm(); }
        });
        rightOuter.add(confirmBtn).height(48).width(160).padTop(12);

        root.add(rightOuter).grow();

        refreshPieceList(pd);
        refreshBoard(pd);
    }

    private void addFactionTab(Table topBar, String faction, PersistentData pd) {
        boolean active = faction.equals(selectedFaction);
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = font;
        style.fontColor = Color.BLACK;
        style.up = game.skin.getDrawable(active ? "yellow" : "white");
        TextButton tab = new TextButton(capitalize(faction), style);
        tab.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                selectedFaction = faction;
                refreshPieceList(pd);
            }
        });
        topBar.add(tab).height(40).minWidth(110).pad(4);
    }

    private void refreshPieceList(PersistentData pd) {
        pieceListTable.clear();
        if (selectedFaction == null) return;

        Set<String> inSlots = usedPieceIds();

        for (String id : pd.recruitedPieceIds) {
            PieceRegistry.Entry entry = PieceRegistry.get(id);
            if (entry == null || !entry.faction.equals(selectedFaction)) continue;
            boolean used = inSlots.contains(id);
            addPieceRow(entry, used, pd);
        }
    }

    // Payload: [pieceId, sourceSlot] — sourceSlot is -1 when dragging from the piece list
    private Object[] makeDragData(String pieceId, int sourceSlot) {
        return new Object[]{pieceId, sourceSlot};
    }

    private void addPieceRow(PieceRegistry.Entry entry, boolean used, PersistentData pd) {
        Table row = new Table();
        row.pad(6);
        row.setBackground(game.skin.getDrawable(used ? "blue" : "white"));
        try {
            row.add(new Image(TextureCache.get(entry.iconPath))).size(48).padRight(8);
        } catch (Exception ignored) {}
        row.add(new Label(entry.displayName, new Label.LabelStyle(font, Color.BLACK))).left().growX();
        pieceListTable.add(row).growX().height(66).pad(4).row();

        if (!used) {
            dnd.addSource(new DragAndDrop.Source(row) {
                @Override
                public DragAndDrop.Payload dragStart(InputEvent event, float x, float y, int pointer) {
                    DragAndDrop.Payload payload = new DragAndDrop.Payload();
                    payload.setObject(makeDragData(entry.id, -1));
                    try {
                        Image drag = new Image(TextureCache.get(entry.iconPath));
                        drag.setSize(56, 56);
                        payload.setDragActor(drag);
                        dnd.setDragActorPosition(drag.getWidth() / 2, -drag.getHeight() / 2);
                    } catch (Exception ignored) {}
                    return payload;
                }
            });
        }
    }

    private void refreshBoard(PersistentData pd) {
        boardTable.clear();
        dnd.clear();
        refreshPieceList(pd); // re-register list sources after dnd.clear()

        Texture light = TextureCache.get("tiles/caramel-tile.png");
        Texture dark  = TextureCache.get("tiles/brown-tile.png");
        float cellSize = 96;

        for (int r = BOARD_ROWS - 1; r >= 0; r--) {
            for (int c = 0; c < BOARD_COLS; c++) {
                final int slot = r * BOARD_COLS + c;
                String content = slots[slot];
                boolean isKing = "__king__".equals(content);

                Stack cell = new Stack();
                cell.add(new Image((c + r) % 2 == 0 ? light : dark));
                if (content != null) {
                    try {
                        String iconPath = isKing ? kingIconPath : PieceRegistry.get(content).iconPath;
                        cell.add(new Image(TextureCache.get(iconPath)));
                    } catch (Exception ignored) {}
                }

                boardTable.add(cell).size(cellSize);

                // All occupied cells are drag sources (king and regular pieces alike)
                if (content != null) {
                    final String pieceId = content;
                    dnd.addSource(new DragAndDrop.Source(cell) {
                        @Override
                        public DragAndDrop.Payload dragStart(InputEvent event, float x, float y, int pointer) {
                            DragAndDrop.Payload payload = new DragAndDrop.Payload();
                            payload.setObject(makeDragData(pieceId, slot));
                            try {
                                String iconPath = isKing ? kingIconPath : PieceRegistry.get(pieceId).iconPath;
                                Image drag = new Image(TextureCache.get(iconPath));
                                drag.setSize(56, 56);
                                payload.setDragActor(drag);
                                dnd.setDragActorPosition(drag.getWidth() / 2, -drag.getHeight() / 2);
                            } catch (Exception ignored) {}
                            return payload;
                        }
                    });
                }

                // All empty cells are drop targets
                if (content == null) {
                    dnd.addTarget(new DragAndDrop.Target(cell) {
                        @Override
                        public boolean drag(DragAndDrop.Source source, DragAndDrop.Payload payload,
                                            float x, float y, int pointer) {
                            Object[] data = (Object[]) payload.getObject();
                            int sourceSlot = (Integer) data[1];
                            // Board-to-board moves don't change the count; list-to-board does
                            return sourceSlot >= 0 || countPlaced() < MAX_PIECES;
                        }

                        @Override
                        public void drop(DragAndDrop.Source source, DragAndDrop.Payload payload,
                                         float x, float y, int pointer) {
                            Object[] data = (Object[]) payload.getObject();
                            String pieceId = (String) data[0];
                            int sourceSlot = (Integer) data[1];
                            if (sourceSlot >= 0) slots[sourceSlot] = null; // clear old board position
                            slots[slot] = pieceId;
                            refreshBoard(pd);
                        }
                    });
                }

                // Click non-king occupied slot to remove it back to the pool
                if (content != null && !isKing) {
                    cell.addListener(new ClickListener() {
                        @Override public void clicked(InputEvent event, float x, float y) {
                            slots[slot] = null;
                            refreshBoard(pd);
                        }
                    });
                }
            }
            boardTable.row();
        }
    }

    private void confirm() {
        PersistentData pd = SaveManager.load();
        int kingIdx = Math.max(0, Math.min(pd.selectedKingIndex, KingRoster.KINGS.size() - 1));

        // Find king's current slot to determine its starting position
        int kingSlot = 0;
        for (int i = 0; i < slots.length; i++) {
            if ("__king__".equals(slots[i])) { kingSlot = i; break; }
        }
        int kingCol = kingSlot % BOARD_COLS;
        int kingRow = kingSlot / BOARD_COLS;

        Piece king = KingRoster.KINGS.get(kingIdx).buildKing();
        king.setCol(kingCol);
        king.setRow(kingRow);
        king.updateStartCords();

        List<Piece> team = new ArrayList<>();
        team.add(king);

        for (int slot = 0; slot < slots.length; slot++) {
            if (slots[slot] == null || "__king__".equals(slots[slot])) continue;
            PieceRegistry.Entry entry = PieceRegistry.get(slots[slot]);
            if (entry == null) continue;
            team.add(entry.build(slot % BOARD_COLS, slot / BOARD_COLS));
        }

        gameRun.getPlayer().setTeam(team);
        gameRun.enterSection(gameRun.getPendingSectionId());
        game.setScreen(returnScreen);
    }

    private int countPlaced() {
        int n = 0;
        for (String s : slots) if (s != null) n++;
        return n;
    }

    private Set<String> usedPieceIds() {
        Set<String> used = new HashSet<>();
        for (int i = 1; i < slots.length; i++) {
            if (slots[i] != null) used.add(slots[i]);
        }
        return used;
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    @Override public void render(float delta) {
        ScreenUtils.clear(0.1f, 0.1f, 0.1f, 1f);
        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int w, int h) { stage.getViewport().update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() { dispose(); }
    @Override public void dispose() { stage.dispose(); font.dispose(); }
}
