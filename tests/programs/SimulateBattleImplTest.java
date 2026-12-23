package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Program;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SimulateBattleImplTest {

    private final SimulateBattleImpl simulator =
            new SimulateBattleImpl();

    private Unit createUnit(String name, int attack) {
        return new Unit(
                name,
                "Swordsman",
                100,
                attack,
                40,
                "melee",
                Map.of(),
                Map.of(),
                0,
                0
        );
    }

    private Army createArmy(Unit... units) {
        return new Army(new ArrayList<>(List.of(units)));
    }

    @Test
    void shouldFinishWhenOneArmyIsEmpty() {
        Army playerArmy = createArmy();
        Army computerArmy = createArmy(
                createUnit("Computer", 10)
        );

        assertDoesNotThrow(() ->
                simulator.simulate(playerArmy, computerArmy)
        );
    }

    @Test
    void shouldFinishWhenNoTargetsAvailable() {
        Unit player = createUnit("Player", 10);
        Unit computer = createUnit("Computer", 10);

        Army playerArmy = createArmy(player);
        Army computerArmy = createArmy(computer);

        player.setProgram(
                new Program(player, playerArmy, computerArmy, null) {
                    @Override
                    public Unit attack() {
                        return null;
                    }
                }
        );

        computer.setProgram(
                new Program(computer, computerArmy, playerArmy, null) {
                    @Override
                    public Unit attack() {
                        return null;
                    }
                }
        );

        assertDoesNotThrow(() ->
                simulator.simulate(playerArmy, computerArmy)
        );

        assertTrue(player.isAlive());
        assertTrue(computer.isAlive());
    }


    @Test
    void shouldAlternateTurnsInAttackOrder() throws InterruptedException {
        Unit playerWeak = createUnit("PlayerWeak", 5);
        Unit playerStrong = createUnit("PlayerStrong", 20);

        Unit computerWeak = createUnit("ComputerWeak", 3);
        Unit computerStrong = createUnit("ComputerStrong", 15);

        Army playerArmy = createArmy(playerWeak, playerStrong);
        Army computerArmy = createArmy(computerWeak, computerStrong);

        List<String> attackOrder = new ArrayList<>();

        for (Unit unit : playerArmy.getUnits()) {
            setRecordingProgram(unit, playerArmy,
                    computerArmy, attackOrder);
        }

        for (Unit unit : computerArmy.getUnits()) {
            setRecordingProgram(unit, computerArmy,
                    playerArmy, attackOrder);
        }

        simulator.simulate(playerArmy, computerArmy);

        assertEquals(
                List.of("PlayerStrong", "ComputerStrong",
                        "PlayerWeak", "ComputerWeak"),
                attackOrder
        );
    }

    @Test
    void shouldHandleDifferentArmySizes() throws InterruptedException {
        Unit player = createUnit("Player", 10);

        Unit computer1 = createUnit("Computer1", 30);
        Unit computer2 = createUnit("Computer2", 20);
        Unit computer3 = createUnit("Computer3", 10);

        Army playerArmy = createArmy(player);
        Army computerArmy = createArmy(
                computer1, computer2, computer3
        );

        List<String> attackOrder = new ArrayList<>();

        setRecordingProgram(player, playerArmy,
                computerArmy, attackOrder);

        for (Unit unit : computerArmy.getUnits()) {
            setRecordingProgram(unit, computerArmy,
                    playerArmy, attackOrder);
        }

        simulator.simulate(playerArmy, computerArmy);

        assertEquals(
                List.of("Player", "Computer1",
                        "Computer2", "Computer3"),
                attackOrder
        );
    }

    @Test
    void shouldSkipUnitKilledBeforeItsTurn()
            throws InterruptedException {

        Unit player = createUnit("Player", 20);
        Unit computer = createUnit("Computer", 10);

        Army playerArmy = createArmy(player);
        Army computerArmy = createArmy(computer);

        List<String> attackOrder = new ArrayList<>();

        player.setProgram(
                new Program(player, playerArmy, computerArmy, null) {
                    @Override
                    public Unit attack() {
                        attackOrder.add(player.getName());

                        computer.setHealth(0);
                        computer.setAlive(false);

                        return computer;
                    }
                }
        );

        setRecordingProgram(computer, computerArmy,
                playerArmy, attackOrder);

        simulator.simulate(playerArmy, computerArmy);

        assertEquals(List.of("Player"), attackOrder);
        assertFalse(computer.isAlive());
        assertTrue(player.isAlive());
    }

    @Test
    void shouldContinueBattleForMultipleRounds()
            throws InterruptedException {

        Unit player = createUnit("Player", 20);
        Unit computer = createUnit("Computer", 10);

        Army playerArmy = createArmy(player);
        Army computerArmy = createArmy(computer);

        List<String> attackOrder = new ArrayList<>();

        player.setProgram(
                new Program(player, playerArmy, computerArmy, null) {
                    @Override
                    public Unit attack() {
                        attackOrder.add(player.getName());

                        computer.setHealth(computer.getHealth() - 40);

                        if (computer.getHealth() <= 0) {
                            computer.setAlive(false);
                        }

                        return computer;
                    }
                }
        );

        setRecordingProgram(computer, computerArmy,
                playerArmy, attackOrder);

        simulator.simulate(playerArmy, computerArmy);

        assertEquals(
                List.of("Player", "Computer",
                        "Player", "Computer", "Player"),
                attackOrder
        );

        assertFalse(computer.isAlive());
        assertTrue(player.isAlive());
    }

    private void setRecordingProgram(
            Unit unit,
            Army allyArmy,
            Army enemyArmy,
            List<String> attackOrder) {

        unit.setProgram(
                new Program(unit, allyArmy, enemyArmy, null) {
                    @Override
                    public Unit attack() {
                        attackOrder.add(unit.getName());
                        return null;
                    }
                }
        );
    }
}