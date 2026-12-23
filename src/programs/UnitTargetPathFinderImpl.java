package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    // Восемь возможных направлений движения.
    private static final int[][] DIRECTIONS = {
            {-1, 0}, {1, 0},
            {0, -1}, {0, 1},
            {-1, -1}, {-1, 1},
            {1, -1}, {1, 1}
    };

    @Override
    public List<Edge> getTargetPath(
            Unit attackUnit,
            Unit targetUnit,
            List<Unit> existingUnitList) {

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();

        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        if (!isInside(startX, startY)
                || !isInside(targetX, targetY)) {
            return Collections.emptyList();
        }

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        boolean[][] visited = new boolean[WIDTH][HEIGHT];

        Edge[][] previous = new Edge[WIDTH][HEIGHT];

        // Отмечаем клетки, занятые живыми юнитами.
        for (Unit unit : existingUnitList) {
            if (!unit.isAlive()
                    || unit == attackUnit
                    || unit == targetUnit) {
                continue;
            }

            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();

            if (isInside(x, y)) {
                blocked[x][y] = true;
            }
        }

        Queue<Edge> queue = new ArrayDeque<>();

        queue.add(new Edge(startX, startY));
        visited[startX][startY] = true;

        // Поиск кратчайшего пути в ширину.
        while (!queue.isEmpty()) {
            Edge current = queue.poll();

            int x = current.getX();
            int y = current.getY();

            if (x == targetX && y == targetY) {
                return restorePath(current, previous);
            }

            for (int[] direction : DIRECTIONS) {
                int nextX = x + direction[0];
                int nextY = y + direction[1];

                if (!isInside(nextX, nextY)
                        || blocked[nextX][nextY]
                        || visited[nextX][nextY]) {
                    continue;
                }

                visited[nextX][nextY] = true;
                previous[nextX][nextY] = current;

                queue.add(new Edge(nextX, nextY));
            }
        }

        // Если путь отсутствует.
        return Collections.emptyList();
    }

    private boolean isInside(int x, int y) {
        return x >= 0 && x < WIDTH
                && y >= 0 && y < HEIGHT;
    }

    private List<Edge> restorePath(
            Edge target,
            Edge[][] previous) {

        List<Edge> path = new ArrayList<>();

        Edge current = target;

        while (current != null) {
            path.add(current);

            current = previous[current.getX()][current.getY()];
        }

        Collections.reverse(path);

        return path;
    }
}