
package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SuitableForAttackUnitsFinderImplTest {

    private final SuitableForAttackUnitsFinderImpl finder =
            new SuitableForAttackUnitsFinderImpl();

    private Unit createUnit(String name, int x, int y) {
        return new Unit(
                name,
                "Swordsman",
                100,
                10,
                40,
                "melee",
                Map.of(),
                Map.of(),
                x,
                y
        );
    }

    @Test
    void shouldReturnEmptyListForEmptyRows() {
        List<List<Unit>> rows = List.of(
                List.of(),
                List.of(),
                List.of()
        );

        assertTrue(finder.getSuitableUnits(rows, true).isEmpty());
        assertTrue(finder.getSuitableUnits(rows, false).isEmpty());
    }

    @Test
    void shouldReturnSingleAliveUnit() {
        Unit unit = createUnit("S1", 0, 5);

        List<List<Unit>> rows = List.of(
                List.of(unit),
                List.of(),
                List.of()
        );

        assertEquals(
                List.of(unit),
                finder.getSuitableUnits(rows, true)
        );
    }

    @Test
    void shouldExcludeDeadUnits() {
        Unit unit = createUnit("S1", 0, 5);

        unit.setHealth(0);
        unit.setAlive(false);

        List<List<Unit>> rows = List.of(
                List.of(unit),
                List.of(),
                List.of()
        );

        assertTrue(finder.getSuitableUnits(rows, true).isEmpty());
    }

    @Test
    void shouldFindSuitableUnitsInLeftArmy() {
        Unit first = createUnit("S1", 0, 5);
        Unit second = createUnit("S2", 1, 5);
        Unit third = createUnit("S3", 2, 5);

        List<List<Unit>> rows = List.of(
                List.of(first),
                List.of(second),
                List.of(third)
        );

        assertEquals(
                List.of(third),
                finder.getSuitableUnits(rows, true)
        );
    }

    @Test
    void shouldFindSuitableUnitsInRightArmy() {
        Unit first = createUnit("S1", 24, 5);
        Unit second = createUnit("S2", 25, 5);
        Unit third = createUnit("S3", 26, 5);

        List<List<Unit>> rows = List.of(
                List.of(first),
                List.of(second),
                List.of(third)
        );

        assertEquals(
                List.of(first),
                finder.getSuitableUnits(rows, false)
        );
    }

    @Test
    void shouldAllowAttackWhenThereIsGap() {
        Unit first = createUnit("S1", 0, 5);
        Unit second = createUnit("S2", 2, 5);

        List<List<Unit>> rows = List.of(
                List.of(first),
                List.of(),
                List.of(second)
        );

        assertEquals(
                List.of(first, second),
                finder.getSuitableUnits(rows, true)
        );
    }

    @Test
    void shouldNotTreatDeadUnitAsObstacle() {
        Unit alive = createUnit("S1", 0, 5);
        Unit dead = createUnit("S2", 1, 5);

        dead.setHealth(0);
        dead.setAlive(false);

        List<List<Unit>> rows = List.of(
                List.of(alive),
                List.of(dead),
                List.of()
        );

        assertEquals(
                List.of(alive),
                finder.getSuitableUnits(rows, true)
        );
    }
}
