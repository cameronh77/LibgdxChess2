package io.github.chess_sequel.engine.pieces.factories.powers;

import io.github.chess_sequel.engine.interactables.ActivePowerEffect;
import io.github.chess_sequel.engine.interactables.PassivePowerEffect;
import io.github.chess_sequel.engine.pieces.Faction;
import io.github.chess_sequel.engine.pieces.factories.KingPowerFactory;
import io.github.chess_sequel.engine.powers.kingPower.classic.AllPassantPassive;
import io.github.chess_sequel.engine.powers.kingPower.classic.BouncingBishopsPassive;
import io.github.chess_sequel.engine.powers.kingPower.classic.MeekInheritPower;
import io.github.chess_sequel.engine.powers.kingPower.classic.PanopticonPassive;
import io.github.chess_sequel.engine.powers.kingPower.classic.QueenlyMajestyPassive;
import io.github.chess_sequel.engine.powers.kingPower.classic.TwentyFourHourEnergyPassive;

public class ClassicPowerFactory {

    public static void register() {
        KingPowerFactory.register(
            "power-meek-inherit", Faction.CLASSIC,
            new ActivePowerEffect(MeekInheritPower::new, "The Meek Shall Inherit",
                "kingPowers/meek-inherit.png",
                "If all your pieces are pawns, swap one with your king."),
            piece -> piece.addActivePower(new MeekInheritPower(piece)),
            MeekInheritPower.class
        );
        KingPowerFactory.register(
            "power-bouncing-bishops", Faction.CLASSIC,
            new PassivePowerEffect(BouncingBishopsPassive::new, "Bouncing Bishops",
                "kingPowers/bouncing-bishops.png",
                "Bishops reflect off board edges to continue their diagonal."),
            piece -> piece.addPassivePower(new BouncingBishopsPassive(piece)),
            BouncingBishopsPassive.class
        );
        KingPowerFactory.register(
            "power-queenly-majesty", Faction.CLASSIC,
            new PassivePowerEffect(QueenlyMajestyPassive::new, "Queenly Majesty",
                "kingPowers/queenly-majesty.png",
                "Pieces adjacent to your Queen can move like a Queen."),
            piece -> piece.addPassivePower(new QueenlyMajestyPassive(piece)),
            QueenlyMajestyPassive.class
        );
        KingPowerFactory.register(
            "power-panopticon", Faction.CLASSIC,
            new PassivePowerEffect(PanopticonPassive::new, "Panopticon",
                "kingPowers/panopticon.png",
                "Your Pawns can move one square in any orthogonal direction (non-capturing)."),
            piece -> piece.addPassivePower(new PanopticonPassive(piece)),
            PanopticonPassive.class
        );
        KingPowerFactory.register(
            "power-24hr-energy", Faction.CLASSIC,
            new PassivePowerEffect(TwentyFourHourEnergyPassive::new, "24 Hour Energy",
                "kingPowers/24hr-energy.png",
                "Your Pawns can always advance 2 squares forward, not just on their first move."),
            piece -> piece.addPassivePower(new TwentyFourHourEnergyPassive(piece)),
            TwentyFourHourEnergyPassive.class  // shared with power-24hr-energy-pawn; registered once here
        );
        KingPowerFactory.register(
            "power-all-passant", Faction.CLASSIC,
            new PassivePowerEffect(AllPassantPassive::new, "All Passant",
                "kingPowers/all-passant.png",
                "Your Pawns can en passant any adjacent enemy Pawn, regardless of when it moved."),
            piece -> piece.addPassivePower(new AllPassantPassive(piece)),
            AllPassantPassive.class
        );
    }
}
