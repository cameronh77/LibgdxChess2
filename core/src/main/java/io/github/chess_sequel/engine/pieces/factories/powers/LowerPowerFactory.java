package io.github.chess_sequel.engine.pieces.factories.powers;

import io.github.chess_sequel.engine.interactables.ActivePowerEffect;
import io.github.chess_sequel.engine.interactables.PassivePowerEffect;
import io.github.chess_sequel.engine.pieces.Faction;
import io.github.chess_sequel.engine.pieces.factories.KingPowerFactory;
import io.github.chess_sequel.engine.powers.kingPower.lower.EyesOnFrontPassive;
import io.github.chess_sequel.engine.powers.kingPower.lower.MightOfMeekActive;
import io.github.chess_sequel.engine.powers.kingPower.lower.NeverEndingJourneyPassive;
import io.github.chess_sequel.engine.powers.kingPower.lower.The99Passive;
import io.github.chess_sequel.engine.powers.kingPower.classic.TwentyFourHourEnergyPassive;

public class LowerPowerFactory {

    public static void register() {
        KingPowerFactory.register(
            "power-might-of-meek", Faction.PAWN,
            new ActivePowerEffect(MightOfMeekActive::new, "Might of the Meek",
                "kingPowers/might-of-meek.png",
                "If all your pieces are Pawns, promote one to a Queen."),
            piece -> piece.addActivePower(new MightOfMeekActive(piece)),
            MightOfMeekActive.class
        );
        // TwentyFourHourEnergyPassive is shared with power-24hr-energy (CLASSIC).
        // That registration owns the class→id mapping; no class is registered here to avoid overwriting it.
        KingPowerFactory.register(
            "power-24hr-energy-pawn", Faction.PAWN,
            new PassivePowerEffect(TwentyFourHourEnergyPassive::new, "24 Hour Energy",
                "kingPowers/24hr-energy.png",
                "Your Pawns can always advance 2 squares forward, not just on their first move."),
            piece -> piece.addPassivePower(new TwentyFourHourEnergyPassive(piece))
            // no Class<?>: TwentyFourHourEnergyPassive already maps to "power-24hr-energy"
        );
        KingPowerFactory.register(
            "power-eyes-on-front", Faction.PAWN,
            new PassivePowerEffect(EyesOnFrontPassive::new, "Eyes on the Front",
                "kingPowers/eyes-on-front.png",
                "Your Pawns can capture the piece directly in front of them."),
            piece -> piece.addPassivePower(new EyesOnFrontPassive(piece)),
            EyesOnFrontPassive.class
        );
        KingPowerFactory.register(
            "power-the-99", Faction.PAWN,
            new PassivePowerEffect(The99Passive::new, "The 99%",
                "kingPowers/the-99.png",
                "Each pawn can move to any square that any other friendly pawn could currently reach."),
            piece -> piece.addPassivePower(new The99Passive(piece)),
            The99Passive.class
        );
        KingPowerFactory.register(
            "power-never-ending-journey", Faction.PAWN,
            new PassivePowerEffect(NeverEndingJourneyPassive::new, "Never Ending Journey",
                "kingPowers/never-ending-journey.png",
                "Pawns at the far rank cycle back to your back row instead of promoting, removing the weakest enemy piece."),
            piece -> piece.addPassivePower(new NeverEndingJourneyPassive(piece)),
            NeverEndingJourneyPassive.class
        );
    }
}
