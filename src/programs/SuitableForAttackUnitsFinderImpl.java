
package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SuitableForAttackUnitsFinderImpl
        implements SuitableForAttackUnitsFinder {

    private static final int FIELD_HEIGHT = 21;

    @Override
    public List<Unit> getSuitableUnits(
            List<List<Unit>> unitsByRow,
            boolean isLeftArmyTarget) {

        List<Unit> suitableUnits = new ArrayList<>();
        Set<Integer> occupiedPositions = new HashSet<>();

        // Определяем направление проверки по оси X.
        int direction = isLeftArmyTarget ? 1 : -1;

        // Запоминаем координаты всех живых юнитов противника.
        for (List<Unit> row : unitsByRow) {

            if (row == null || row.isEmpty()) {
                continue;
            }

            for (Unit unit : row) {
                if (unit.isAlive()) {
                    occupiedPositions.add(
                            getPosition(
                                    unit.getxCoordinate(),
                                    unit.getyCoordinate()
                            )
                    );
                }
            }
        }

        // Проверяем доступность каждого живого юнита.
        for (List<Unit> row : unitsByRow) {

            if (row == null || row.isEmpty()) {
                continue;
            }

            for (Unit unit : row) {

                if (!unit.isAlive()) {
                    continue;
                }

                int neighborX =
                        unit.getxCoordinate() + direction;

                int neighborPosition = getPosition(
                        neighborX,
                        unit.getyCoordinate()
                );

                // Если соседняя клетка свободна,
                // юнит доступен для атаки.
                if (!occupiedPositions.contains(neighborPosition)) {
                    suitableUnits.add(unit);
                }
            }
        }

        return suitableUnits;
    }

    // Преобразуем координаты клетки в уникальное число.
    private int getPosition(int x, int y) {
        return x * FIELD_HEIGHT + y;
    }
}
