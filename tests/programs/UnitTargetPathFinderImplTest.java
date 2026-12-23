package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

public class UnitTargetPathFinderImplTest {

    private final UnitTargetPathFinderImpl pathFinder =
            new UnitTargetPathFinderImpl();

    private Unit createUnit(String name, int x, int y) {
        return new Unit(
                name,
                "Swordsman",
                100,
                10,
                40,
                "melee",
                new HashMap<>(),
                new HashMap<>(),
                x,
                y
        );
    }

    @Test
    void shouldFindPathOnEmptyField() {
        Unit attacker = createUnit("Attacker", 0, 0);
        Unit target = createUnit("Target", 4, 0);

        List<Edge> path = pathFinder.getTargetPath(
                attacker,
                target,
                List.of(attacker, target)
        );

        assertEquals(5, path.size());

        assertEquals(0, path.get(0).getX());
        assertEquals(0, path.get(0).getY());

        Edge last = path.get(path.size() - 1);

        assertEquals(4, last.getX());
        assertEquals(0, last.getY());
    }

    @Test
    void shouldAllowDiagonalMovement() {
        Unit attacker = createUnit("Attacker", 0, 0);
        Unit target = createUnit("Target", 3, 3);

        List<Edge> path = pathFinder.getTargetPath(
                attacker,
                target,
                List.of(attacker, target)
        );

        assertEquals(4, path.size());

        for (int i = 0; i < path.size(); i++) {
            assertEquals(i, path.get(i).getX());
            assertEquals(i, path.get(i).getY());
        }
    }

    @Test
    void shouldReturnSingleCellForSamePosition() {
        Unit unit = createUnit("Unit", 5, 5);

        List<Edge> path = pathFinder.getTargetPath(
                unit,
                unit,
                List.of(unit)
        );

        assertEquals(1, path.size());
        assertEquals(5, path.get(0).getX());
        assertEquals(5, path.get(0).getY());
    }

    @Test
    void shouldAvoidOccupiedCells() {
        Unit attacker = createUnit("Attacker", 0, 0);
        Unit target = createUnit("Target", 4, 0);
        Unit obstacle = createUnit("Obstacle", 2, 0);

        List<Edge> path = pathFinder.getTargetPath(
                attacker,
                target,
                List.of(attacker, target, obstacle)
        );

        assertEquals(5, path.size());

        assertFalse(path.stream().anyMatch(
                edge -> edge.getX() == 2 && edge.getY() == 0
        ));
    }

    @Test
    void shouldReturnEmptyPathWhenBlocked() {
        Unit attacker = createUnit("Attacker", 0, 0);
        Unit target = createUnit("Target", 4, 4);

        Unit obstacle1 = createUnit("Obstacle1", 1, 0);
        Unit obstacle2 = createUnit("Obstacle2", 0, 1);
        Unit obstacle3 = createUnit("Obstacle3", 1, 1);

        List<Edge> path = pathFinder.getTargetPath(
                attacker,
                target,
                List.of(attacker, target,
                        obstacle1, obstacle2, obstacle3)
        );

        assertTrue(path.isEmpty());
    }

    @Test
    void shouldReturnEmptyPathForInvalidCoordinates() {
        Unit attacker = createUnit("Attacker", 0, 0);
        Unit target = createUnit("Target", 27, 21);

        List<Edge> path = pathFinder.getTargetPath(
                attacker,
                target,
                List.of(attacker, target)
        );

        assertTrue(path.isEmpty());
    }

    @Test
    void shouldFindPathAcrossEntireField() {
        Unit attacker = createUnit("Attacker", 0, 0);
        Unit target = createUnit("Target", 26, 20);

        List<Edge> path = pathFinder.getTargetPath(
                attacker,
                target,
                List.of(attacker, target)
        );

        assertEquals(27, path.size());

        Edge last = path.get(path.size() - 1);

        assertEquals(26, last.getX());
        assertEquals(20, last.getY());
    }
}