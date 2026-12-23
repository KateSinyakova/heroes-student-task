package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class GeneratePresetImplTest {

    private final GeneratePresetImpl generator =
            new GeneratePresetImpl();

    private Unit createUnit(String type, int health,
                            int attack, int cost) {
        return new Unit(
                type,
                type,
                health,
                attack,
                cost,
                "melee",
                Map.of(),
                Map.of(),
                0,
                0
        );
    }

    @Test
    void shouldNotExceedMaxPoints() {
        List<Unit> templates = List.of(
                createUnit("Swordsman", 30, 8, 40),
                createUnit("Pikeman", 20, 6, 30),
                createUnit("Archer", 15, 4, 20),
                createUnit("Knight", 40, 10, 50)
        );

        int maxPoints = 1500;

        Army army = generator.generate(templates, maxPoints);

        int totalCost = army.getUnits().stream()
                .mapToInt(Unit::getCost)
                .sum();

        assertFalse(army.getUnits().isEmpty());
        assertTrue(totalCost <= maxPoints);
        assertEquals(totalCost, army.getPoints());
    }

    @Test
    void shouldNotExceedUnitTypeLimit() {
        List<Unit> templates = List.of(
                createUnit("Knight", 40, 10, 50)
        );

        Army army = generator.generate(templates, 1500);

        assertEquals(11, army.getUnits().size());
    }

    @Test
    void shouldNotPlaceUnitsInSameCell() {
        List<Unit> templates = List.of(
                createUnit("Knight", 40, 10, 50),
                createUnit("Archer", 15, 4, 20)
        );

        Army army = generator.generate(templates, 1500);

        long uniquePositions = army.getUnits().stream()
                .map(unit -> unit.getxCoordinate()
                        + ":" + unit.getyCoordinate())
                .distinct()
                .count();

        assertEquals(army.getUnits().size(), uniquePositions);
    }

    @Test
    void shouldPlaceUnitsInComputerArea() {
        List<Unit> templates = List.of(
                createUnit("Knight", 40, 10, 50),
                createUnit("Archer", 15, 4, 20)
        );

        Army army = generator.generate(templates, 1500);

        for (Unit unit : army.getUnits()) {
            assertTrue(unit.getxCoordinate() >= 0);
            assertTrue(unit.getxCoordinate() < 3);

            assertTrue(unit.getyCoordinate() >= 0);
            assertTrue(unit.getyCoordinate() < 21);
        }
    }

    @Test
    void shouldReturnEmptyArmyWithZeroBudget() {
        List<Unit> templates = List.of(
                createUnit("Knight", 40, 10, 50)
        );

        Army army = generator.generate(templates, 0);

        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    void shouldPreferHigherAttackEfficiency() {
        List<Unit> templates = List.of(
                createUnit("Knight", 40, 10, 50),
                createUnit("Archer", 15, 8, 20)
        );

        Army army = generator.generate(templates, 100);

        assertEquals(5, army.getUnits().size());

        assertTrue(army.getUnits().stream()
                .allMatch(unit -> unit.getUnitType().equals("Archer")));
    }

    @Test
    void shouldPreferHigherHealthEfficiency() {
        List<Unit> templates = List.of(
                createUnit("Knight", 40, 10, 50),
                createUnit("Archer", 30, 4, 20)
        );

        Army army = generator.generate(templates, 100);

        assertEquals(5, army.getUnits().size());

        assertTrue(army.getUnits().stream()
                .allMatch(unit -> unit.getUnitType().equals("Archer")));
    }
}