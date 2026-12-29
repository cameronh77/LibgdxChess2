package io.github.chess_sequel.engine.pieces.factories.powers;

import io.github.chess_sequel.engine.interactables.ActivePowerEffect;
import io.github.chess_sequel.engine.interactables.PassivePowerEffect;
import io.github.chess_sequel.engine.interactables.PreGamePowerEffect;
import io.github.chess_sequel.engine.interactables.ShopEffect;
import io.github.chess_sequel.engine.pieces.Faction;
import io.github.chess_sequel.engine.pieces.factories.KingPowerFactory;
import io.github.chess_sequel.engine.player.Player;
import io.github.chess_sequel.engine.powers.kingPower.upper.BailOutPassive;
import io.github.chess_sequel.engine.powers.kingPower.upper.DogmaSpreadPassive;
import io.github.chess_sequel.engine.powers.kingPower.upper.HostileTakeoverActive;
import io.github.chess_sequel.engine.powers.kingPower.upper.SpreadDogmaActive;
import io.github.chess_sequel.engine.powers.kingPower.upper.TariffsPassive;
import io.github.chess_sequel.engine.powers.kingPower.upper.TaxEvasionPrePower;

public class UpperPowerFactory {

    public static void register() {
        KingPowerFactory.register(
            "power-hostile-takeover", Faction.UPPER,
            new ActivePowerEffect(HostileTakeoverActive::new, "Hostile Takeover",
                "kingPowers/hostile-takeover.png",
                "If you have more pieces than your opponent, possess one random enemy piece."),
            piece -> piece.addActivePower(new HostileTakeoverActive(piece)),
            HostileTakeoverActive.class
        );
        KingPowerFactory.register(
            "power-bail-out", Faction.UPPER,
            new PassivePowerEffect(BailOutPassive::new, "Bail Out",
                "kingPowers/bail-out.png",
                "At the end of your turn, if you have no other pieces, summon a random Castle, Horse, or Bishop."),
            piece -> piece.addPassivePower(new BailOutPassive(piece)),
            BailOutPassive.class
        );
        // Spread Dogma adds both an active and a passive, so it uses a custom ShopEffect.
        KingPowerFactory.register(
            "power-spread-dogma", Faction.UPPER,
            new ShopEffect() {
                @Override
                public void apply(Player player) {
                    io.github.chess_sequel.engine.pieces.classic.King k = player.getKing();
                    if (k == null) return;
                    k.addActivePower(new SpreadDogmaActive(k));
                    k.addPassivePower(new DogmaSpreadPassive(k));
                }
                @Override public boolean canPurchase(Player player) { return player.getKing() != null; }
                @Override public String getName()        { return "Spread Dogma"; }
                @Override public String getIconPath()    { return "kingPowers/spread-dogma.png"; }
                @Override public String getDescription() { return "Apply Dogma to an enemy piece. It spreads to adjacent enemies each turn and cannot be reapplied."; }
            },
            piece -> {
                piece.addActivePower(new SpreadDogmaActive(piece));
                piece.addPassivePower(new DogmaSpreadPassive(piece));
            },
            SpreadDogmaActive.class, DogmaSpreadPassive.class  // both classes resolve to this ID
        );
        KingPowerFactory.register(
            "power-tariffs", Faction.UPPER,
            new PassivePowerEffect(TariffsPassive::new, "Tariffs",
                "kingPowers/tariffs.png",
                "Each turn, steal a random opponent active power for use on your next turn."),
            piece -> piece.addPassivePower(new TariffsPassive(piece)),
            TariffsPassive.class
        );
        KingPowerFactory.register(
            "power-tax-evasion", Faction.UPPER,
            new PreGamePowerEffect(k -> new TaxEvasionPrePower(), "Tax Evasion",
                "kingPowers/tax-evasion.png",
                "Earn twice as much gold from victory rewards."),
            piece -> piece.addPreGamePower(new TaxEvasionPrePower()),
            TaxEvasionPrePower.class
        );
    }
}
