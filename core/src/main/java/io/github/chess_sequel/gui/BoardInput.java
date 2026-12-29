package io.github.chess_sequel.gui;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import io.github.chess_sequel.engine.GameRun;
import io.github.chess_sequel.engine.GameState;
import io.github.chess_sequel.engine.interactables.Boulder;
import io.github.chess_sequel.engine.interactables.Interactable;
import io.github.chess_sequel.engine.location.board.AlterLayoutBoard;
import io.github.chess_sequel.engine.location.board.Board;
import io.github.chess_sequel.engine.location.board.MapBoard;
import io.github.chess_sequel.engine.location.board.MatchBoard;
import io.github.chess_sequel.engine.location.Tile;
import io.github.chess_sequel.engine.moves.Move;
import io.github.chess_sequel.engine.moves.TurnCondition;
import io.github.chess_sequel.engine.pieces.Piece;
import io.github.chess_sequel.engine.player.BotPlayer;
import io.github.chess_sequel.engine.powers.kingPower.ActiveKingPower;

import java.util.ArrayList;


/**
 * Handles all mouse/touch input on the board. Manages piece selection, move execution,
 * active king power targeting mode, and piece hover detection for tooltip display.
 * Delegates drag-and-drop from the inventory to {@link BoardActor}'s DragAndDrop target.
 */
public class BoardInput extends InputAdapter {

    private final GameBoard board;
    private GameRun gameRun;

    private Piece draggingPiece = null;
    private float dragX, dragY;
    private BoardActor boardActor;

    private ActiveKingPower selectedPower;
    private ArrayList<Move> pendingPowerMoves;

    private Piece hoveredPiece = null;
    private float hoverScreenX, hoverScreenY;

    private boolean showingMap = false;

    public BoardInput(GameBoard board, GameRun gameRun) {
        this.gameRun = gameRun;
        this.board = board;
    }

    public void setBoardActor(BoardActor boardActor){
        this.boardActor = boardActor;
    }

    /** Enters power-targeting mode: clears any selected piece and generates the power's candidate moves, filtered for check. Moves that don't require selection are auto-executed immediately. */
    public void selectPower(ActiveKingPower power) {
        gameRun.getCurrentBoard().setSelectedPiece(null);
        gameRun.getCurrentBoard().resetValidMoves();
        Board board = gameRun.getCurrentBoard();
        ArrayList<Move> raw = power.generateMoves(board);
        ArrayList<Move> safe = new ArrayList<>();
        for (Move m : raw) {
            if (!board.checkEvaluator(m)) safe.add(m);
        }

        boolean anyRequiresSelection = false;
        for (Move m : safe) {
            if (m.requiresSelection()) { anyRequiresSelection = true; break; }
        }

        if (!anyRequiresSelection) {
            for (Move m : safe) {
                executePowerMove(m, board);
            }
            gameRun.setGameState(GameState.BOARD_STATE_CHANGED);
        } else {
            this.selectedPower = power;
            this.pendingPowerMoves = safe;
        }
    }

    public void cancelPower() {
        selectedPower = null;
        pendingPowerMoves = null;
    }

    public boolean hasSelectedPower() { return selectedPower != null; }
    public ActiveKingPower getSelectedPower() { return selectedPower; }
    public ArrayList<Move> getPendingPowerMoves() { return pendingPowerMoves; }

    private Vector3 screenToBoard(int screenX, int screenY) {
        Vector2 stageCoords = new Vector2(screenX, screenY);
        boardActor.getStage().screenToStageCoordinates(stageCoords);
        Vector2 localCoords = boardActor.stageToLocalCoordinates(stageCoords);
        return new Vector3(localCoords.x, localCoords.y, 0);
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (gameRun.isDialogueActive()) return false;
        if (gameRun.hasPendingShopItem()) return false;
        if (button != Input.Buttons.LEFT) return false;
        Vector3 mouse = screenToBoard(screenX, screenY);
        System.out.println(mouse.x);
        System.out.println(mouse.y);
        if (mouse.x < 0 || mouse.y < 0 ||
            mouse.x >= board.getPixelWidth() ||
            mouse.y >= board.getPixelHeight()) {
            return false;
        }
        int row = (int) mouse.y / board.TILE_SIZE;
        int col = (int) mouse.x / board.TILE_SIZE;
        System.out.println("Clicked");

        Tile tile = gameRun.getCurrentBoard().getTiles().get(col).get(row);
        System.out.println("Col clicked: "+ col + " Row clicked: " + row);
        System.out.println("Tile X: " + tile.getXord() + " Tile Y: " + tile.getYord());
        System.out.println(tile.getPiece() == null ? "It contains no piece" : "At this instance it contains piece: " + tile.getPiece().getName());

        // Don't select pieces while in power targeting mode
        if (selectedPower == null && tile.getPiece() != null) {
            gameRun.getCurrentBoard().setSelectedPiece(tile.getPiece());
            System.out.println("Piece " + tile.getPiece().getName() + " has been selected from col: "+ tile.getPiece().getCol() + " row: " + tile.getPiece().getRow());
            gameRun.getCurrentBoard().generatePieceMoves();
            if(gameRun.getCurrentBoard().getSelectedPiece().getAlterMovePowers().size() > 0){
                System.out.println(gameRun.getCurrentBoard().getSelectedPiece().getAlterMovePowers().get(0).getDuration());
            }
        }

        dragX = mouse.x - board.TILE_SIZE / 2f;
        dragY = mouse.y - board.TILE_SIZE / 2f;

        return true;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (gameRun.isDialogueActive()) return false;
        if (gameRun.hasPendingShopItem()) return false;
        if(gameRun.getCurrentBoard().getSelectedPiece() != null){
            Vector3 worldCoords = screenToBoard(screenX, screenY);
            this.dragX = (worldCoords.x - board.TILE_SIZE / 2f);
            this.dragY = (worldCoords.y - board.TILE_SIZE / 2f);
        }
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {

        // Bomb targeting mode — destroy an orthogonally adjacent boulder
        if (gameRun.hasPendingBomb()) {
            Vector3 mouse = screenToBoard(screenX, screenY);
            if (mouse.x >= 0 && mouse.y >= 0 &&
                mouse.x < board.getPixelWidth() &&
                mouse.y < board.getPixelHeight()) {
                int clickRow = (int) mouse.y / board.TILE_SIZE;
                int clickCol = (int) mouse.x / board.TILE_SIZE;
                Piece king = gameRun.getPlayer().getLeadPiece();
                int dx = Math.abs(clickCol - king.getCol());
                int dy = Math.abs(clickRow - king.getRow());
                boolean orthogonallyAdjacent = (dx == 1 && dy == 0) || (dx == 0 && dy == 1);
                if (orthogonallyAdjacent) {
                    Tile t = gameRun.getCurrentBoard().getTiles().get(clickCol).get(clickRow);
                    Interactable interactable = t.getInteractable();
                    if (interactable instanceof Boulder) {
                        MapBoard mapBoard = (MapBoard) gameRun.getCurrentBoard();
                        t.setInteractable(null);
                        mapBoard.removeLocation(interactable);
                        gameRun.getPlayer().getConsumables().remove(gameRun.getPendingBomb());
                        mapBoard.tick();
                        gameRun.setGameState(GameState.BOARD_STATE_CHANGED);
                    }
                }
            }
            gameRun.cancelBomb();
            return true;
        }

        // Power targeting mode — match clicked tile to a pending power move
        if (selectedPower != null) {
            Vector3 mouse = screenToBoard(screenX, screenY);
            if (mouse.x >= 0 && mouse.y >= 0 &&
                mouse.x < board.getPixelWidth() &&
                mouse.y < board.getPixelHeight()) {
                int row = (int) mouse.y / board.TILE_SIZE;
                int col = (int) mouse.x / board.TILE_SIZE;
                for (Move move : pendingPowerMoves) {
                    if (move.getNewX() == col && move.getNewY() == row) {
                        executePowerMove(move, gameRun.getCurrentBoard());
                        if (gameRun.getGameState() != GameState.MATCH_WON) {
                            gameRun.setGameState(GameState.BOARD_STATE_CHANGED);
                        }
                        break;
                    }
                }
            }
            cancelPower();
            return true;
        }

        if(gameRun.getCurrentBoard().getSelectedPiece() != null){

            Vector3 mouse = screenToBoard(screenX, screenY);

            int row = (int) mouse.y / board.TILE_SIZE;
            int col = (int) mouse.x / board.TILE_SIZE;


            if (mouse.x < 0 || mouse.y < 0 ||
                mouse.x >= board.getPixelWidth() ||
                mouse.y >= board.getPixelHeight()) {
                if(gameRun.getCurrentBoard() instanceof AlterLayoutBoard && gameRun.getCurrentBoard().getSelectedPiece() != gameRun.getPlayer().getLeadPiece()){
                    gameRun.getPlayer().getPieceInventory().add(gameRun.getCurrentBoard().getSelectedPiece());
                    gameRun.getPlayer().getPieces().remove(gameRun.getCurrentBoard().getSelectedPiece());
                    gameRun.getCurrentBoard().getTiles().get(gameRun.getCurrentBoard().getSelectedPiece().getCol()).get(gameRun.getCurrentBoard().getSelectedPiece().getRow()).setPiece(null);
                    gameRun.getCurrentBoard().getPieces().remove(gameRun.getCurrentBoard().getSelectedPiece());
                    gameRun.setGameState(GameState.BOARD_STATE_CHANGED);
                } else {
                    gameRun.getCurrentBoard().getSelectedPiece().setCol(gameRun.getCurrentBoard().getSelectedPiece().getCol());
                    gameRun.getCurrentBoard().getSelectedPiece().setRow(gameRun.getCurrentBoard().getSelectedPiece().getRow());
                    System.out.println("Invalid action");
                }
                gameRun.getCurrentBoard().setSelectedPiece(null);
                gameRun.getCurrentBoard().resetValidMoves();
                return true;
            }
            Tile tile = gameRun.getCurrentBoard().getTiles().get(col).get(row);
            System.out.println("Col unClicked: "+ col + " Row unClicked: " + row);
            System.out.println("Tile X: " + tile.getXord() + " Tile Y: " + tile.getYord());
            System.out.println(tile.getPiece() == null ? "It contains no piece" : "At this instance it contains piece: " + tile.getPiece().getName());

            Move attemptedMove = new Move(gameRun.getCurrentBoard().getSelectedPiece(), col, row, board.gameRun.getCurrentBoard());
            Boolean executed = false;
            for(Move move: gameRun.getCurrentBoard().getValidMoves()){
                System.out.println("Move new X: "+move.getNewX() + " Move new Y: " + move.getNewY());
            }
            for(Move move: gameRun.getCurrentBoard().getValidMoves()){
                if(move.getNewX() == attemptedMove.getNewX() && move.getNewY() == attemptedMove.getNewY() && move.getMovingPiece() == attemptedMove.getMovingPiece()){
                    System.out.println("Action executed");
                    Board boardAtMove = gameRun.getCurrentBoard();
                    move.execute();
                    if (boardAtMove instanceof MatchBoard) {
                        TurnCondition moveCondition = boardAtMove.getTurnCondition();
                        boolean frenzyHasMoves = moveCondition != null && boardAtMove.hasFrenzyEligibleMoves();
                        if (moveCondition != null && !frenzyHasMoves) {
                            boardAtMove.setTurnCondition(null);
                            boardAtMove.setWhiteToMove(!boardAtMove.getWhiteToMove());
                        }
                        if (move.endsTurn() && !frenzyHasMoves) {
                            if (move.getCapturedPiece() != null && move.getCapturedPiece() == boardAtMove.getBotPlayer().getLeadPiece()) {
                                ((BotPlayer) boardAtMove.getBotPlayer()).onLeaderCaptured(boardAtMove);
                            } else {
                                resolveEndOfTurnEffects((MatchBoard) boardAtMove, move.getMovingPiece().isBlack());
                                boardAtMove.getBotPlayer().takeTurn(boardAtMove);
                                resolveStartOfTurnMoves((MatchBoard) boardAtMove);
                                checkIndirectLeaderCapture(boardAtMove);
                                checkPlayerKingCapture(boardAtMove);
                            }
                        }
                    }
                    if(boardAtMove instanceof MapBoard){
                        if(boardAtMove.getTiles().get(move.getNewX()).get(move.getNewY()).getInteractable() != null){
                            boardAtMove.getTiles().get(move.getNewX()).get(move.getNewY()).getInteractable().interaction();
                        }
                        if (gameRun.getGameState() == GameState.NEUTRAL) {
                            gameRun.setGameState(GameState.BOARD_STATE_CHANGED);
                        }
                    }
                    executed = true;
                    break;
                }
            }
            if(!executed){
                gameRun.getCurrentBoard().getSelectedPiece().setCol(gameRun.getCurrentBoard().getSelectedPiece().getCol());
                gameRun.getCurrentBoard().getSelectedPiece().setRow(gameRun.getCurrentBoard().getSelectedPiece().getRow());
                System.out.println("Invalid action");
            }
            gameRun.getCurrentBoard().setSelectedPiece(null);
            gameRun.getCurrentBoard().resetValidMoves();

        }
        return true;
    }

    public boolean isShowingMap() { return showingMap; }

    @Override
    public boolean keyDown(int keycode) {
        if (keycode == Input.Keys.TAB) {
            showingMap = true;
            return true;
        }

        if (keycode == Input.Keys.ENTER && gameRun.isDialogueActive()) {
            String line = gameRun.getCurrentDialogueLine();
            if (line != null) {
                gameRun.advanceLine();
            } else {
                java.util.List<io.github.chess_sequel.engine.jsonTypes.DialogueChoice> choices = gameRun.getCurrentChoices();
                if (choices != null && choices.size() == 1) {
                    gameRun.selectChoice(0);
                }
            }
            return true;
        }

        Board current = gameRun.getCurrentBoard();
        if (!(current instanceof MapBoard)) return false;

        int dc = 0, dr = 0;
        switch (keycode) {
            case Input.Keys.LEFT:  dc = -1; break;
            case Input.Keys.RIGHT: dc =  1; break;
            case Input.Keys.DOWN:  dr = -1; break;
            case Input.Keys.UP:    dr =  1; break;
            default: return false;
        }

        Piece lead = gameRun.getPlayer().getLeadPiece();
        int targetCol = lead.getCol() + dc;
        int targetRow = lead.getRow() + dr;

        if (targetCol < 0 || targetRow < 0 || targetCol >= current.boardX || targetRow >= current.boardY) return true;

        ArrayList<Move> moves = lead.generateMoves(current, true);
        for (Move move : moves) {
            if (move.getNewX() == targetCol && move.getNewY() == targetRow) {
                move.execute();
                if (current.getTiles().get(targetCol).get(targetRow).getInteractable() != null) {
                    current.getTiles().get(targetCol).get(targetRow).getInteractable().interaction();
                }
                if (gameRun.getGameState() == GameState.NEUTRAL) {
                    gameRun.setGameState(GameState.BOARD_STATE_CHANGED);
                }
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean keyUp(int keycode) {
        if (keycode == Input.Keys.TAB) {
            showingMap = false;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        if (boardActor == null) return false;
        Vector3 mouse = screenToBoard(screenX, screenY);
        if (mouse.x < 0 || mouse.y < 0 ||
            mouse.x >= board.getPixelWidth() || mouse.y >= board.getPixelHeight()) {
            hoveredPiece = null;
            return false;
        }
        int col = (int) mouse.x / board.TILE_SIZE;
        int row = (int) mouse.y / board.TILE_SIZE;
        if (col >= gameRun.getCurrentBoard().boardX || row >= gameRun.getCurrentBoard().boardY) {
            hoveredPiece = null;
            return false;
        }
        hoveredPiece = gameRun.getCurrentBoard().getTiles().get(col).get(row).getPiece();
        hoverScreenX = screenX;
        hoverScreenY = screenY;
        return false;
    }

    private void checkIndirectLeaderCapture(Board matchBoard) {
        if (gameRun.getGameState() == GameState.MATCH_WON) return;
        Piece leader = matchBoard.getBotPlayer().getLeadPiece();
        if (leader != null && !matchBoard.getPieces().contains(leader)) {
            ((BotPlayer) matchBoard.getBotPlayer()).onLeaderCaptured(matchBoard);
        }
    }

    private void checkPlayerKingCapture(Board matchBoard) {
        if (gameRun.getGameState() == GameState.MATCH_WON) return;
        if (gameRun.getGameState() == GameState.MATCH_LOST) return;
        Piece playerKing = gameRun.getPlayer().getLeadPiece();
        if (playerKing != null && !matchBoard.getPieces().contains(playerKing)) {
            gameRun.setGameState(GameState.MATCH_LOST);
        }
    }

    private void executePowerMove(Move move, Board boardAtPower) {
        move.execute();
        if (boardAtPower instanceof MatchBoard) {
            TurnCondition powerCondition = boardAtPower.getTurnCondition();
            boolean powerFrenzyHasMoves = powerCondition != null && boardAtPower.hasFrenzyEligibleMoves();
            if (powerCondition != null && !powerFrenzyHasMoves) {
                boardAtPower.setTurnCondition(null);
                boardAtPower.setWhiteToMove(!boardAtPower.getWhiteToMove());
            }
            if (move.endsTurn() && !powerFrenzyHasMoves) {
                if (move.getCapturedPiece() != null && move.getCapturedPiece() == boardAtPower.getBotPlayer().getLeadPiece()) {
                    ((BotPlayer) boardAtPower.getBotPlayer()).onLeaderCaptured(boardAtPower);
                } else {
                    resolveEndOfTurnEffects((MatchBoard) boardAtPower, move.getMovingPiece().isBlack());
                    boardAtPower.getBotPlayer().takeTurn(boardAtPower);
                    resolveStartOfTurnMoves((MatchBoard) boardAtPower);
                    checkIndirectLeaderCapture(boardAtPower);
                    checkPlayerKingCapture(boardAtPower);
                }
            }
        }
    }

    private void resolveEndOfTurnEffects(MatchBoard matchBoard, boolean playerIsBlack) {
        for (io.github.chess_sequel.engine.pieces.Piece p : new java.util.ArrayList<>(matchBoard.getPieces())) {
            if (p.isBlack() != playerIsBlack) continue;
            for (io.github.chess_sequel.engine.powers.kingPower.PassiveKingPower power : p.getPassivePowers()) {
                power.onTurnEnd(matchBoard);
            }
        }
    }

    private void resolveStartOfTurnMoves(MatchBoard matchBoard) {
        for (io.github.chess_sequel.engine.pieces.Piece p : new java.util.ArrayList<>(matchBoard.getPieces())) {
            if (p.isBlack() != matchBoard.getWhiteToMove()) continue;
            Move autoMove = p.onTurnStart(matchBoard);
            if (autoMove != null) {
                autoMove.execute();
                if (autoMove.endsTurn()) {
                    if (autoMove.getCapturedPiece() != null && autoMove.getCapturedPiece() == matchBoard.getBotPlayer().getLeadPiece()) {
                        ((BotPlayer) matchBoard.getBotPlayer()).onLeaderCaptured(matchBoard);
                    } else {
                        matchBoard.getBotPlayer().takeTurn(matchBoard);
                    }
                }
                break;
            }
        }
    }

    public Piece getHoveredPiece() { return hoveredPiece; }
    public float getHoverScreenX() { return hoverScreenX; }
    public float getHoverScreenY() { return hoverScreenY; }

    public Piece getDraggingPiece() {
        return draggingPiece;
    }

    public float getDragX() { return dragX; }
    public float getDragY() { return dragY; }

}
