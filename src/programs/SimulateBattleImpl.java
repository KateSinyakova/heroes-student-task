package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy)
            throws InterruptedException {

        while (hasAliveUnits(playerArmy)
                && hasAliveUnits(computerArmy)) {

            // Формируем очереди живых юнитов на текущий раунд.
            List<Unit> playerUnits = getSortedAliveUnits(playerArmy);
            List<Unit> computerUnits = getSortedAliveUnits(computerArmy);

            int playerIndex = 0;
            int computerIndex = 0;
            boolean attackPerformed = false;

            // Поочерёдно выполняем ходы обеих армий.
            while (playerIndex < playerUnits.size()
                    || computerIndex < computerUnits.size()) {

                // Пропускаем погибших юнитов игрока.
                while (playerIndex < playerUnits.size()
                        && !playerUnits.get(playerIndex).isAlive()) {
                    playerIndex++;
                }

                if (playerIndex < playerUnits.size()) {
                    Unit attacker = playerUnits.get(playerIndex++);
                    if (performAttack(attacker)) {
                        attackPerformed = true;
                    }
                }

                // Пропускаем погибших юнитов компьютера.
                while (computerIndex < computerUnits.size()
                        && !computerUnits.get(computerIndex).isAlive()) {
                    computerIndex++;
                }

                if (computerIndex < computerUnits.size()) {
                    Unit attacker = computerUnits.get(computerIndex++);
                    if (performAttack(attacker)) {
                        attackPerformed = true;
                    }
                }
            }

            // Предотвращаем бесконечный бой при отсутствии целей.
            if (!attackPerformed) {
                break;
            }
        }
    }

    private List<Unit> getSortedAliveUnits(Army army) {
        List<Unit> units = new ArrayList<>();

        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                units.add(unit);
            }
        }

        units.sort(
                Comparator.comparingInt(Unit::getBaseAttack)
                        .reversed()
        );

        return units;
    }

    private boolean hasAliveUnits(Army army) {
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                return true;
            }
        }

        return false;
    }

    private boolean performAttack(Unit attacker)
            throws InterruptedException {

        if (!attacker.isAlive() || attacker.getProgram() == null) {
            return false;
        }

        Unit target = attacker.getProgram().attack();

        if (target == null) {
            return false;
        }

        if (printBattleLog != null) {
            printBattleLog.printBattleLog(attacker, target);
        }

        return true;
    }
}