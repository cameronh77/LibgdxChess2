package io.github.chess_sequel.gui.gameScreen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.chess_sequel.ProjectName;
import io.github.chess_sequel.engine.player.Player;
import io.github.chess_sequel.engine.roster.KingDef;
import io.github.chess_sequel.engine.roster.KingRoster;
import io.github.chess_sequel.engine.save.PersistentData;
import io.github.chess_sequel.engine.save.SaveManager;
import io.github.chess_sequel.gui.TextureCache;

/**
 * Character selection screen shown before the game begins. Displays the {@link io.github.chess_sequel.engine.roster.KingRoster}
 * as a scrollable king list on the left and a live team preview on the right. Confirming a
 * selection calls {@link io.github.chess_sequel.engine.player.Player#setTeam} and transitions
 * to {@link GameScreen}.
 */
public class KingSelectionScreen implements Screen {

    private final ProjectName game;
    private Stage stage;
    private BitmapFont font;

    private int selectedKing = 0;

    private Table kingListTable;
    private PreviewActor previewActor;

    public KingSelectionScreen(ProjectName game) {
        this.game = game;
    }

    @Override
    public void show() {
        PersistentData saved = SaveManager.load();
        selectedKing = Math.max(0, Math.min(saved.selectedKingIndex, KingRoster.KINGS.size() - 1));

        font = new BitmapFont();

        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        Table rootTable = new Table();
        rootTable.setFillParent(true);
        stage.addActor(rootTable);

        // Top bar — fixed height so the raw texture size of "blue" doesn't drive the row height
        Table topBar = new Table();
        topBar.setBackground(game.skin.getDrawable("blue"));
        topBar.left().pad(6);
        TextButton backBtn = textBtn("< Back", Color.WHITE);
        backBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });
        topBar.add(backBtn).height(36).minWidth(100);
        rootTable.add(topBar).growX().colspan(2).height(50).row();

        // King list (left)
        kingListTable = new Table();
        kingListTable.setBackground(game.skin.getDrawable("blue"));
        kingListTable.top().pad(8);
        rootTable.add(kingListTable).width(220).growY();

        // Right side
        Table rightTable = new Table();
        rightTable.setBackground(game.skin.getDrawable("red"));
        rightTable.pad(10);

        previewActor = new PreviewActor(font);
        rightTable.add(previewActor).grow().row();

        TextButton confirmBtn = textBtn("Confirm", Color.WHITE);
        confirmBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                confirm();
            }
        });
        rightTable.add(confirmBtn).height(50).width(180).padTop(10);

        rootTable.add(rightTable).grow();

        refreshKingList();
        refreshPreview();
    }

    private void refreshKingList() {
        kingListTable.clear();
        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.BLACK);

        for (int i = 0; i < KingRoster.KINGS.size(); i++) {
            final int idx = i;
            KingDef def = KingRoster.KINGS.get(i);
            boolean selected = i == selectedKing;

            // Use Button so ChangeListener fires reliably regardless of which child is clicked
            Button.ButtonStyle cardStyle = new Button.ButtonStyle();
            cardStyle.up = game.skin.getDrawable(selected ? "yellow" : "white");
            Button card = new Button(cardStyle);
            card.pad(8);

            try {
                Image icon = new Image(TextureCache.get(def.iconPath));
                card.add(icon).size(72, 72).padBottom(6).row();
            } catch (Exception ignored) {}

            card.add(new Label(def.displayName, labelStyle));

            card.addListener(new ChangeListener() {
                @Override public void changed(ChangeEvent event, Actor actor) {
                    selectedKing = idx;
                    refreshKingList();
                    refreshPreview();
                }
            });

            // Explicit height so the drawable's native pixel height doesn't drive the cell
            kingListTable.add(card).growX().height(130).pad(5).row();
        }
    }

    private void refreshPreview() {
        previewActor.setDescription(KingRoster.KINGS.get(selectedKing).description);
    }

    private void confirm() {
        PersistentData data = SaveManager.load();
        data.selectedKingIndex = selectedKing;
        SaveManager.save(data);

        KingDef def = KingRoster.KINGS.get(selectedKing);
        java.util.List<io.github.chess_sequel.engine.pieces.Piece> pieces = new java.util.ArrayList<>();
        pieces.add(def.buildKing());
        Player player = new Player();
        player.setTeam(pieces);
        player.setPlayerFaction(def.faction);
        game.setScreen(new GameScreen(game, player));
    }

    // Plain text button — no drawable background on the button itself; parent provides color context
    private TextButton textBtn(String text, Color color) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = font;
        style.fontColor = color;
        return new TextButton(text, style);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.13f, 0.13f, 0.13f, 1f);
        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() { dispose(); }
    @Override public void dispose() { stage.dispose(); font.dispose(); }

    // -------------------------------------------------------------------------

    private static class PreviewActor extends Actor {

        private String description;
        private final BitmapFont font;

        PreviewActor(BitmapFont font) {
            this.font = font;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            if (description == null) return;
            font.setColor(Color.WHITE);
            font.draw(batch, description,
                getX() + 16, getY() + getHeight() - 16,
                getWidth() - 32, Align.left, true);
        }
    }
}
