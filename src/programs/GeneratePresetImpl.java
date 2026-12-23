package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.List;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int ARMY_WIDTH = 3;
    private static final int FIELD_HEIGHT = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> sortedUnits = new ArrayList<>(unitList);
        List<Unit> armyUnits = new ArrayList<>();

        int totalPoints = 0;

        // Создаём список всех доступных клеток армии компьютера.
        List<Integer> positions = new ArrayList<>();

        for (int i = 0; i < ARMY_WIDTH * FIELD_HEIGHT; i++) {
            positions.add(i);
        }

        // Перемешиваем клетки для случайного размещения юнитов.
        Collections.shuffle(positions);

        // Сортируем типы юнитов по эффективности атаки,
        // при равенстве — по эффективности здоровья.
        sortedUnits.sort(
                Comparator.comparingDouble(
                        (Unit unit) -> (double) unit.getBaseAttack()
                                / unit.getCost()
                ).thenComparingDouble(
                        unit -> (double) unit.getHealth()
                                / unit.getCost()
                ).reversed()
        );

        // Формируем армию в пределах доступного бюджета.
        for (Unit template : sortedUnits) {
            if (template.getCost() <= 0) {
                continue;
            }

            int remainingPoints = maxPoints - totalPoints;

            int count = Math.min(
                    MAX_UNITS_PER_TYPE,
                    remainingPoints / template.getCost()
            );

            for (int i = 0; i < count; i++) {
                int position = armyUnits.size();

                if (position >= ARMY_WIDTH * FIELD_HEIGHT) {
                    break;
                }

                // Выбираем очередную свободную клетку из перемешанного списка.
                int cell = positions.get(position);

                int x = cell % ARMY_WIDTH;
                int y = cell / ARMY_WIDTH;

                Unit unit = new Unit(
                        template.getName() + " " + (i + 1),
                        template.getUnitType(),
                        template.getHealth(),
                        template.getBaseAttack(),
                        template.getCost(),
                        template.getAttackType(),
                        template.getAttackBonuses(),
                        template.getDefenceBonuses(),
                        x,
                        y
                );

                armyUnits.add(unit);
                totalPoints += unit.getCost();
            }
        }

        Army army = new Army();
        army.setUnits(armyUnits);
        army.setPoints(totalPoints);

        return army;
    }
}