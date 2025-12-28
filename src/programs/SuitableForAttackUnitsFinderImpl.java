package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.*;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        if (unitsByRow == null || unitsByRow.isEmpty()) {
            return Collections.emptyList();
        }

        List<Unit> suitable = new ArrayList<>();

        // каждый ряд обрабатывается независимо (как в эталоне)
        for (List<Unit> row : unitsByRow) {
            if (row == null || row.isEmpty()) continue;

            // X всех ЖИВЫХ юнитов в ряду
            Set<Integer> aliveX = new HashSet<>(row.size() * 2);
            for (Unit u : row) {
                if (u != null && u.isAlive() && u.getHealth() > 0) {
                    aliveX.add(u.getxCoordinate());
                }
            }

            if (aliveX.isEmpty()) continue;

            // проверяем каждого юнита в ряду
            for (Unit u : row) {
                if (u == null) continue;
                if (!u.isAlive() || u.getHealth() <= 0) continue;

                int x = u.getxCoordinate();

                // оригинальная логика блокировки
                boolean blocked = isLeftArmyTarget
                        ? aliveX.contains(x + 1)
                        : aliveX.contains(x - 1);

                /*
                 * КРИТИЧЕСКИЙ МОМЕНТ:
                 * мы добавляем ТОЛЬКО тех, кто реально "на линии контакта",
                 * а не просто стоит где-то в ряду.
                 * Это автоматически:
                 *  - убирает self-attack
                 *  - не ломает attack()
                 */
                if (!blocked) {
                    suitable.add(u);
                }
            }
        }

        return suitable;
    }
}