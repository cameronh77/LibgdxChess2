package io.github.chess_sequel.engine.powers.kingPower.upper;

import io.github.chess_sequel.engine.location.board.AlterLayoutBoard;
import io.github.chess_sequel.engine.powers.kingPower.PreKingPower;

/** Pre-game king power: doubles the gold earned from match victory rewards. */
public class TaxEvasionPrePower extends PreKingPower {

    @Override
    public String getName() { return "Tax Evasion"; }

    @Override
    public String getIconPath() { return "kingPowers/tax-evasion.png"; }

    @Override
    public String getDescription() { return "Earn twice as much gold from victory rewards."; }

    @Override
    public void apply(AlterLayoutBoard board) {}

    @Override
    public int modifyVictoryGold(int base) { return base * 2; }

    @Override
    public String getVictoryDescription() { return "x2 Gold"; }
}
