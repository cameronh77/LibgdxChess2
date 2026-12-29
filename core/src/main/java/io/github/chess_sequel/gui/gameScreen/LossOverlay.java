package io.github.chess_sequel.gui.gameScreen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import io.github.chess_sequel.ProjectName;

/** Full-screen overlay shown when the player's king is captured. OK returns to the throne room. */
public class LossOverlay extends Table {

    public LossOverlay(ProjectName game, Runnable onOk) {
        setFillParent(true);
        setBackground(game.skin.getDrawable("blue"));

        BitmapFont font = new BitmapFont();
        Label.LabelStyle titleStyle   = new Label.LabelStyle(font, Color.RED);
        Label.LabelStyle messageStyle = new Label.LabelStyle(font, Color.WHITE);

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font = font;
        btnStyle.fontColor = Color.BLACK;
        btnStyle.up = game.skin.getDrawable("white");

        Table card = new Table();
        card.setBackground(game.skin.getDrawable("red"));
        card.pad(24);

        card.add(new Label("Defeated", titleStyle)).padBottom(12);
        card.row();
        card.add(new Label("Your king was captured.", messageStyle)).padBottom(20);
        card.row();

        TextButton okBtn = new TextButton("OK", btnStyle);
        okBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                onOk.run();
            }
        });
        card.add(okBtn).width(120).height(50);

        add(card);
    }
}
