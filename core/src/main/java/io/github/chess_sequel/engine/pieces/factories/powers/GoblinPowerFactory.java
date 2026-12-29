package io.github.chess_sequel.engine.pieces.factories.powers;

import io.github.chess_sequel.engine.interactables.ActivePowerEffect;
import io.github.chess_sequel.engine.interactables.PassivePowerEffect;
import io.github.chess_sequel.engine.interactables.PreGamePowerEffect;
import io.github.chess_sequel.engine.pieces.Faction;
import io.github.chess_sequel.engine.pieces.factories.KingPowerFactory;
import io.github.chess_sequel.engine.powers.kingPower.goblin.BloodFrenzyPassive;
import io.github.chess_sequel.engine.powers.kingPower.goblin.CreateLifeActive;
import io.github.chess_sequel.engine.powers.kingPower.goblin.FortifyPassive;
import io.github.chess_sequel.engine.powers.kingPower.goblin.GoblinSwapActive;
import io.github.chess_sequel.engine.powers.kingPower.goblin.SlimeShieldPassive;
import io.github.chess_sequel.engine.powers.kingPower.goblin.StickySlimePassive;
import io.github.chess_sequel.engine.powers.kingPower.goblin.ToxicCatapultActive;
import io.github.chess_sequel.engine.powers.kingPower.goblin.ToxicSpillActive;
import io.github.chess_sequel.engine.powers.kingPower.goblin.WinBonus;

public class GoblinPowerFactory {

    public static void register() {
        KingPowerFactory.register(
            "power-win-bonus", Faction.GOBLIN,
            new PreGamePowerEffect(k -> new WinBonus(), "Victory Bonus",
                "kingPowers/win-bonus.png",
                "+5 Gold on victory."),
            piece -> piece.addPreGamePower(new WinBonus()),
            WinBonus.class
        );
        KingPowerFactory.register(
            "power-goblin-swap", Faction.GOBLIN,
            new ActivePowerEffect(GoblinSwapActive::new, "Goblin's Gambit",
                "kingPowers/goblin-surge.png",
                "Once per game, when you've lost 50%+ of your pieces, swap your King with any piece on the board."),
            piece -> piece.addActivePower(new GoblinSwapActive(piece)),
            GoblinSwapActive.class
        );
        KingPowerFactory.register(
            "power-toxic-spill", Faction.GOBLIN,
            new ActivePowerEffect(ToxicSpillActive::new, "Toxic Spill",
                "kingPowers/toxic-spill.png",
                "Once per game, scatter slime across the board — one tile per surviving friendly piece."),
            piece -> piece.addActivePower(new ToxicSpillActive(piece)),
            ToxicSpillActive.class
        );
        KingPowerFactory.register(
            "power-toxic-catapult", Faction.GOBLIN,
            new ActivePowerEffect(ToxicCatapultActive::new, "Toxic Catapult",
                "kingPowers/toxic-catapult.png",
                "Once per game, surround any piece with slime."),
            piece -> piece.addActivePower(new ToxicCatapultActive(piece)),
            ToxicCatapultActive.class
        );
        KingPowerFactory.register(
            "power-slime-shield", Faction.GOBLIN,
            new PassivePowerEffect(SlimeShieldPassive::new, "Slime Shield",
                "kingPowers/slime-shield.png",
                "When your King moves, slime appears on adjacent cardinal tiles."),
            piece -> piece.addPassivePower(new SlimeShieldPassive(piece)),
            SlimeShieldPassive.class
        );
        KingPowerFactory.register(
            "power-create-life", Faction.GOBLIN,
            new ActivePowerEffect(CreateLifeActive::new, "Create Life",
                "kingPowers/create-life.png",
                "Consume all slime to summon a goblin piece — the more slime, the stronger the piece."),
            piece -> piece.addActivePower(new CreateLifeActive(piece)),
            CreateLifeActive.class
        );
        KingPowerFactory.register(
            "power-stickier-slime", Faction.GOBLIN,
            new PassivePowerEffect(StickySlimePassive::new, "Stickier Slime",
                "kingPowers/stickier-slime.png",
                "Your slime stuns enemies for 2 turns instead of 1."),
            piece -> piece.addPassivePower(new StickySlimePassive(piece)),
            StickySlimePassive.class
        );
        KingPowerFactory.register(
            "power-fortify", Faction.GOBLIN,
            new PassivePowerEffect(FortifyPassive::new, "Fortify",
                "kingPowers/fortify.png",
                "Friendly pieces on a TollGate's row cannot be captured. Only the TollGate itself remains vulnerable."),
            piece -> piece.addPassivePower(new FortifyPassive(piece)),
            FortifyPassive.class
        );
        KingPowerFactory.register(
            "power-blood-frenzy", Faction.GOBLIN,
            new PassivePowerEffect(BloodFrenzyPassive::new, "Blood Frenzy",
                "kingPowers/blood-frenzy.png",
                "After any friendly capture, all other friendly pieces may each make one move. Capturing continues the chain; any other move ends it."),
            piece -> piece.addPassivePower(new BloodFrenzyPassive(piece)),
            BloodFrenzyPassive.class
        );
    }
}
