package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_PER_TYPE = 11;

    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        if (unitList == null || unitList.isEmpty() || maxPoints <= 0) {
            army.setPoints(0);
            army.setUnits(new ArrayList<>());
            return army;
        }

        Map<String, Unit> baseByType = new HashMap<>();
        for (Unit u : unitList) {
            if (u != null && u.getUnitType() != null) {
                baseByType.put(u.getUnitType(), u);
            }
        }

        Map<String, Integer> countByType = new HashMap<>();
        for (String type : baseByType.keySet()) countByType.put(type, 0);

        List<Unit> result = new ArrayList<>();
        int remaining = maxPoints;

        int m = baseByType.size() * MAX_PER_TYPE;

        for (int i = 0; i < m; i++) {
            Unit best = null;
            String bestType = null;

            for (Map.Entry<String, Unit> e : baseByType.entrySet()) {
                String type = e.getKey();
                Unit candidate = e.getValue();
                int taken = countByType.getOrDefault(type, 0);

                if (taken >= MAX_PER_TYPE) continue;
                if (candidate.getCost() > remaining) continue;

                if (best == null || better(candidate, best)) {
                    best = candidate;
                    bestType = type;
                }
            }

            if (best == null) break;

            Unit copy = copyUnit(best, countByType.get(bestType) + 1);
            result.add(copy);

            remaining -= best.getCost();
            countByType.put(bestType, countByType.get(bestType) + 1);
        }

        generatePositions(result);
        army.setUnits(result);
        army.setPoints(maxPoints - remaining);
        return army;
    }

    private boolean better(Unit a, Unit b) {
        long leftAtk = (long) a.getBaseAttack() * b.getCost();
        long rightAtk = (long) b.getBaseAttack() * a.getCost();
        if (leftAtk != rightAtk) return leftAtk > rightAtk;

        long leftHp = (long) a.getHealth() * b.getCost();
        long rightHp = (long) b.getHealth() * a.getCost();
        if (leftHp != rightHp) return leftHp > rightHp;

        return a.getCost() < b.getCost();
    }

    private Unit copyUnit(Unit base, int idx) {
        return new Unit(
                base.getName() + " " + idx,
                base.getUnitType(),
                base.getHealth(),
                base.getBaseAttack(),
                base.getCost(),
                base.getAttackType(),
                null,
                null,
                0,
                0
        );
    }

    private void generatePositions(List<Unit> units) {
        Random rnd = new Random();
        Set<String> used = new HashSet<>();

        for (Unit u : units) {
            int x, y;
            do {
                y = rnd.nextInt(21); // 0..20
                x = rnd.nextInt(3);  // 0..2
            } while (!used.add(x + ":" + y));

            u.setxCoordinate(x);
            u.setyCoordinate(y);
        }
    }
}
