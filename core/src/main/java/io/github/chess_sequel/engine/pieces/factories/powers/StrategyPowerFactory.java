package io.github.chess_sequel.engine.pieces.factories.powers;

import io.github.chess_sequel.engine.interactables.ActivePowerEffect;
import io.github.chess_sequel.engine.interactables.PassivePowerEffect;
import io.github.chess_sequel.engine.interactables.PreGamePowerEffect;
import io.github.chess_sequel.engine.pieces.Faction;
import io.github.chess_sequel.engine.pieces.factories.KingPowerFactory;
import io.github.chess_sequel.engine.powers.kingPower.strategy.DeadfallPrePower;
import io.github.chess_sequel.engine.powers.kingPower.strategy.ForcedVariationPassive;
import io.github.chess_sequel.engine.powers.kingPower.strategy.FullCommandPassive;
import io.github.chess_sequel.engine.powers.kingPower.strategy.HydraTrapsPassive;
import io.github.chess_sequel.engine.powers.kingPower.strategy.KingSnareActive;
import io.github.chess_sequel.engine.powers.kingPower.strategy.OverwatchPassive;
import io.github.chess_sequel.engine.powers.kingPower.strategy.PersistencePassive;
import io.github.chess_sequel.engine.powers.kingPower.strategy.ProphylaxisPassive;
import io.github.chess_sequel.engine.powers.kingPower.strategy.StrongholdPassive;
import io.github.chess_sequel.engine.powers.kingPower.strategy.ZugzwangActive;

import java.util.Arrays;

public class StrategyPowerFactory {

    public static void register() {
        KingPowerFactory.register(
            "power-deadfall", Faction.STRATEGY,
            new PreGamePowerEffect(DeadfallPrePower::new, "Deadfall",
                "kingPowers/deadfall.png",
                "Each TrapPawn begins the match with a trap already set."),
            piece -> piece.addPreGamePower(new DeadfallPrePower(piece)),
            DeadfallPrePower.class
        );
        KingPowerFactory.register(
            "power-overwatch", Faction.STRATEGY,
            Arrays.asList("power-deadfall"),
            new PassivePowerEffect(OverwatchPassive::new, "Overwatch",
                "kingPowers/overwatch.png",
                "TrapPawns can place traps 2 squares diagonally forward if both squares are clear."),
            piece -> piece.addPassivePower(new OverwatchPassive(piece)),
            OverwatchPassive.class
        );
        KingPowerFactory.register(
            "power-persistence", Faction.STRATEGY,
            Arrays.asList("power-deadfall"),
            new PassivePowerEffect(PersistencePassive::new, "Persistence",
                "kingPowers/persistence.png",
                "TrapPawns keep their old trap when placing a new one, accumulating traps over time."),
            piece -> piece.addPassivePower(new PersistencePassive(piece)),
            PersistencePassive.class
        );
        KingPowerFactory.register(
            "power-hydra-traps", Faction.STRATEGY,
            Arrays.asList("power-persistence"),
            new PassivePowerEffect(HydraTrapsPassive::new, "Hydra Traps",
                "kingPowers/hydra-traps.png",
                "When a friendly trap is triggered, a new trap spawns at a random empty tile, owned by the same pawn."),
            piece -> piece.addPassivePower(new HydraTrapsPassive(piece)),
            HydraTrapsPassive.class
        );
        KingPowerFactory.register(
            "power-stronghold", Faction.STRATEGY,
            new PassivePowerEffect(StrongholdPassive::new, "Stronghold",
                "kingPowers/stronghold.png",
                "Ramparts project a full cross barrier — enemies cannot cross the column a Rampart occupies, in addition to its row."),
            piece -> piece.addPassivePower(new StrongholdPassive(piece)),
            StrongholdPassive.class
        );
        KingPowerFactory.register(
            "power-forced-variation", Faction.STRATEGY,
            new PassivePowerEffect(ForcedVariationPassive::new, "Forced Variation",
                "kingPowers/forced-variation.png",
                "Neither side can move the same piece twice in a row, unless it has no other legal moves."),
            piece -> piece.addPassivePower(new ForcedVariationPassive(piece)),
            ForcedVariationPassive.class
        );
        KingPowerFactory.register(
            "power-full-command", Faction.STRATEGY,
            new PassivePowerEffect(FullCommandPassive::new, "Full Command",
                "kingPowers/full-command.png",
                "The Commander's free-move aura extends to all adjacent friendly pieces, not just pawns."),
            piece -> piece.addPassivePower(new FullCommandPassive(piece)),
            FullCommandPassive.class
        );
        KingPowerFactory.register(
            "power-kings-snare", Faction.STRATEGY,
            new ActivePowerEffect(KingSnareActive::new, "King's Snare",
                "kingPowers/kings-snare.png",
                "Once per game, place a trap on any empty tile. When triggered, the king teleports there — a powerful capture that may leave the king dangerously exposed."),
            piece -> piece.addActivePower(new KingSnareActive(piece)),
            KingSnareActive.class
        );
        KingPowerFactory.register(
            "power-prophylaxis", Faction.STRATEGY,
            Arrays.asList("power-stronghold"),
            new PassivePowerEffect(ProphylaxisPassive::new, "Prophylaxis",
                "kingPowers/prophylaxis.png",
                "Squares covered by 2 or more friendly pieces are locked — enemy sliding pieces cannot move through them, only to them."),
            piece -> piece.addPassivePower(new ProphylaxisPassive(piece)),
            ProphylaxisPassive.class
        );
        KingPowerFactory.register(
            "power-zugzwang", Faction.STRATEGY,
            new ActivePowerEffect(ZugzwangActive::new, "Zugzwang",
                "kingPowers/zugzwang.png",
                "Once per game, force an enemy piece to move next turn — all other enemy pieces are frozen. If the chosen piece has no legal moves, the opponent loses their turn entirely."),
            piece -> piece.addActivePower(new ZugzwangActive(piece)),
            ZugzwangActive.class
        );
    }
}
