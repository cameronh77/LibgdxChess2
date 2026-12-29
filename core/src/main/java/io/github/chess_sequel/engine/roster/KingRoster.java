package io.github.chess_sequel.engine.roster;

import io.github.chess_sequel.engine.pieces.classic.*;
import io.github.chess_sequel.engine.pieces.classPath.lower.PawnKing;
import io.github.chess_sequel.engine.pieces.classPath.upper.UpperKing;
import io.github.chess_sequel.engine.pieces.Faction;
import io.github.chess_sequel.engine.powers.kingPower.lower.MaintainThreePassive;
import io.github.chess_sequel.engine.powers.kingPower.upper.BailOutPassive;
import io.github.chess_sequel.engine.powers.kingPower.upper.HostileTakeoverActive;
import io.github.chess_sequel.engine.pieces.war.conflict.*;
import io.github.chess_sequel.engine.pieces.war.loss.*;
import io.github.chess_sequel.engine.pieces.war.strategy.*;
import io.github.chess_sequel.engine.pieces.war.strategy.oldstrategy.*;
import io.github.chess_sequel.engine.powers.kingPower.classic.BouncingBishopsPassive;
import io.github.chess_sequel.engine.powers.kingPower.classic.MeekInheritPower;
import io.github.chess_sequel.engine.powers.kingPower.goblin.WinBonus;

import java.util.ArrayList;

/**
 * Static registry of all playable king archetypes.
 * Each {@link KingDef} describes a king's identity and produces a fresh king piece instance.
 * Team assembly happens separately on the pre-run assembly screen.
 */
public class KingRoster {

    public static final ArrayList<KingDef> KINGS = new ArrayList<>();

    static {
        KINGS.add(new KingDef(
            "Classic King",
            "pieces/classic/white-king.png",
            Faction.CLASSIC,
            "The foundation. Commands familiar pieces and relies on proven strategy. Earns bonus gold from victories.\n\nMeek Inherit: Gain the movement of a captured enemy piece for one turn.\n\nBouncing Bishops: Bishops can chain captures across the board.",
            () -> {
                King k = new King(0, 0, false);
                k.addActivePower(new MeekInheritPower(k));
                k.addPassivePower(new BouncingBishopsPassive(k));
                k.addPreGamePower(new WinBonus());
                return k;
            }
        ));

        KINGS.add(new KingDef(
            "Strategy King",
            "pieces/goblin/white-strategy-king.png",
            Faction.STRATEGY,
            "A calculating commander who plans several moves ahead. Excels at setting traps and controlling the board before the enemy can react.",
            () -> new StrategyKing(0, 0, false)
        ));

        KINGS.add(new KingDef(
            "Conflict King",
            "pieces/conflict/white-conflict-king.png",
            Faction.CONFLICT,
            "Built for aggressive warfare. Commands soldiers who reward decisive action — take a piece, take another turn.",
            () -> new ConflictKing(0, 0, false)
        ));

        KINGS.add(new KingDef(
            "Loss King",
            "pieces/loss/white-loss-king.png",
            Faction.LOSS,
            "Undying and relentless. Pieces that fall may yet return. Attrition is a weapon.",
            () -> new LossKing(0, 0, false)
        ));

        KINGS.add(new KingDef(
            "Pawn King",
            "pieces/pawns/white-pawn-king.png",
            Faction.PAWN,
            "Starts alone and calls on the lowest ranks. Pawns answer in numbers when numbers are what's needed.\n\nMaintain 3: At the end of your turn, random pawns spawn until you have at least 3 pieces.\n\nDraws from the Pawn power pool.",
            () -> {
                PawnKing k = new PawnKing(0, 0, false);
                k.addPassivePower(new MaintainThreePassive(k));
                return k;
            }
        ));

        KINGS.add(new KingDef(
            "Upper King",
            "pieces/upper/white-upper-king.png",
            Faction.UPPER,
            "A corporate conqueror who takes from enemies and turns their strength against them. Never truly alone.\n\nHostile Takeover: Possess an enemy piece when you outnumber them.\n\nBail Out: If left alone, a piece answers the call.\n\nDraws from the Upper power pool.",
            () -> {
                UpperKing k = new UpperKing(0, 0, false);
                k.addPassivePower(new BailOutPassive(k));
                k.addActivePower(new HostileTakeoverActive(k));
                return k;
            }
        ));
    }
}
