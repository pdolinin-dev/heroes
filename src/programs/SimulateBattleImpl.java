package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SimulateBattle;
import com.battle.heroes.army.programs.PrintBattleLog;

import java.util.*;
import java.util.stream.Collectors;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) {
        if (playerArmy == null || computerArmy == null) return;
        if (playerArmy.getUnits() == null || computerArmy.getUnits() == null) return;

        int round = 0;

        // Бой продолжается, пока у обеих армий есть живые юниты
        while (hasAlive(playerArmy) && hasAlive(computerArmy)) {
            round++;

            // Юниты, которые уже походили в текущем раунде
            Set<Unit> movedThisRound = new HashSet<>();

            // Строим очереди (по убыванию атаки) из живых, которые ещё не ходили
            PriorityQueue<Unit> playerQ = buildQueue(playerArmy, movedThisRound);
            PriorityQueue<Unit> computerQ = buildQueue(computerArmy, movedThisRound);

            // Внутри раунда ходы идут, пока обе очереди не опустеют
            while (!playerQ.isEmpty() || !computerQ.isEmpty()) {
                boolean recompute = false;

                // 1) Ход игрока (если есть кто ходит)
                if (!playerQ.isEmpty()) {
                    Unit attacker = playerQ.poll();

                    // если умер до своего хода — пропускаем
                    if (attacker != null && attacker.isAlive()) {
                        Unit target = unitAttack(attacker);
                        movedThisRound.add(attacker);

                        // Если цель умерла и ещё не ходила — пересчитываем очереди немедленно
                        if (target != null && !target.isAlive() && !movedThisRound.contains(target)) {
                            recompute = true;
                        }
                    } else if (attacker != null) {
                        movedThisRound.add(attacker); // считаем, что "ход потерян"
                    }
                }

                if (recompute) {
                    playerQ = buildQueue(playerArmy, movedThisRound);
                    computerQ = buildQueue(computerArmy, movedThisRound);
                    continue; // пересчёт "в момент смерти", как в ТЗ
                }

                // 2) Ход компьютера (если есть кто ходит)
                if (!computerQ.isEmpty()) {
                    Unit attacker = computerQ.poll();

                    if (attacker != null && attacker.isAlive()) {
                        Unit target = unitAttack(attacker);
                        movedThisRound.add(attacker);

                        if (target != null && !target.isAlive() && !movedThisRound.contains(target)) {
                            recompute = true;
                        }
                    } else if (attacker != null) {
                        movedThisRound.add(attacker);
                    }
                }

                if (recompute) {
                    playerQ = buildQueue(playerArmy, movedThisRound);
                    computerQ = buildQueue(computerArmy, movedThisRound);
                }

                // Требование "армия без юнитов ожидает завершения ходов противника":
                // мы НЕ выходим сразу, а даём доработать оставшимся очередям.
                // При этом unitAttack() может вернуть null — мы всё равно логируем ход (как в эталонном коде).
            }

            // Раунд завершён (все живые, кто мог, походили либо потеряли ход)
            // Если одна армия выбита — выходим (в начале следующей итерации while это поймётся)
        }
    }

    private PriorityQueue<Unit> buildQueue(Army army, Set<Unit> movedThisRound) {
        Comparator<Unit> byAttackDesc = Comparator.comparingInt(Unit::getBaseAttack).reversed();
        PriorityQueue<Unit> pq = new PriorityQueue<>(byAttackDesc);

        // Берём живых юнитов, которые ещё не ходили в этом раунде
        List<Unit> aliveNotMoved = army.getUnits().stream()
                .filter(Objects::nonNull)
                .filter(Unit::isAlive)
                .filter(u -> !movedThisRound.contains(u))
                .collect(Collectors.toList());

        pq.addAll(aliveNotMoved);
        return pq;
    }

    private boolean hasAlive(Army army) {
        for (Unit u : army.getUnits()) {
            if (u != null && u.isAlive()) return true;
        }
        return false;
    }

    private Unit unitAttack(Unit attacker) {
        Unit target = null;
        try {
            target = attacker.getProgram().attack();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.printf(
                "ATTACK: %s -> %s%n",
                attacker == null ? "null" : attacker.getName(),
                target == null ? "NULL" : (target.getName() + " hp=" + target.getHealth())
        );
        System.out.println("sameObject=" + (attacker == target)
                + " attacker@" + System.identityHashCode(attacker)
                + " target@" + (target == null ? "null" : System.identityHashCode(target)));


        printBattleLog.printBattleLog(attacker, target);
        return target;
    }


}

