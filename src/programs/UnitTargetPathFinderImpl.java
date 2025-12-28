package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.UnitTargetPathFinder;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.EdgeDistance;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null) return Collections.emptyList();

        int sx = attackUnit.getxCoordinate();
        int sy = attackUnit.getyCoordinate();
        int tx = targetUnit.getxCoordinate();
        int ty = targetUnit.getyCoordinate();

        if (!inBounds(sx, sy) || !inBounds(tx, ty)) return Collections.emptyList();

        if (sx == tx && sy == ty) {
            return List.of(new Edge(sx, sy));
        }

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        if (existingUnitList != null) {
            for (Unit u : existingUnitList) {
                if (u == null || !u.isAlive()) continue;

                int x = u.getxCoordinate();
                int y = u.getyCoordinate();
                if (!inBounds(x, y)) continue;

                if ((x == sx && y == sy) || (x == tx && y == ty)) continue;
                blocked[x][y] = true;
            }
        }

        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        Prev[][] prev = new Prev[WIDTH][HEIGHT];

        ArrayDeque<Cell> q = new ArrayDeque<>();
        q.add(new Cell(sx, sy));
        visited[sx][sy] = true;

        // 8 направлений (включая диагонали)
        int[] dx = { 1, -1,  0,  0,  1,  1, -1, -1 };
        int[] dy = { 0,  0,  1, -1,  1, -1,  1, -1 };

        while (!q.isEmpty()) {
            Cell cur = q.poll();
            if (cur.x == tx && cur.y == ty) break;

            for (int k = 0; k < 8; k++) {
                int nx = cur.x + dx[k];
                int ny = cur.y + dy[k];

                if (!inBounds(nx, ny)) continue;
                if (visited[nx][ny]) continue;
                if (blocked[nx][ny]) continue;

                // Запрет "срезания углов":
                // если идём по диагонали, то обе соседние ортогональные клетки должны быть свободны
                boolean diagonal = (dx[k] != 0 && dy[k] != 0);
                if (diagonal) {
                    int adj1x = cur.x + dx[k]; // (nx, cur.y)
                    int adj1y = cur.y;
                    int adj2x = cur.x;         // (cur.x, ny)
                    int adj2y = cur.y + dy[k];

                    if (inBounds(adj1x, adj1y) && blocked[adj1x][adj1y]) continue;
                    if (inBounds(adj2x, adj2y) && blocked[adj2x][adj2y]) continue;
                }

                visited[nx][ny] = true;
                prev[nx][ny] = new Prev(cur.x, cur.y);
                q.add(new Cell(nx, ny));
            }
        }

        if (!visited[tx][ty]) {
            return Collections.emptyList();
        }

        LinkedList<Edge> path = new LinkedList<>();
        int cx = tx, cy = ty;
        path.addFirst(new Edge(cx, cy));

        while (!(cx == sx && cy == sy)) {
            Prev p = prev[cx][cy];
            if (p == null) return Collections.emptyList();
            cx = p.px;
            cy = p.py;
            path.addFirst(new Edge(cx, cy));
        }

        return path;
    }

    private boolean inBounds(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private static class Cell {
        final int x, y;
        Cell(int x, int y) { this.x = x; this.y = y; }
    }

    private static class Prev {
        final int px, py;
        Prev(int px, int py) { this.px = px; this.py = py; }
    }
}



