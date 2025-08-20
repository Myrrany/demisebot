import lombok.Data;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.TimeUnit;

import static java.time.temporal.ChronoUnit.MILLIS;

@Data
class Deflect {

    private Attack attack;
    private Participant deflecter;
    private LocalDateTime time;

    Deflect(Attack attack, Participant deflecter) {
        this.attack = attack;
        this.deflecter = deflecter;
        this.time = LocalDateTime.now(ZoneOffset.UTC);
    }

    long nullify(boolean sameDay, boolean attackNullified){
        if (sameDay) {
            deflecter.decreaseDailyDeflectCount();
            Datastuff.getInstance().dailyStats.decreaseDeflects(attack.getTargetId());
        }
        deflecter.decreaseDeflectCount();
        Datastuff.getInstance().pastDeflects.remove(this);
        Datastuff.getInstance().nullifiedDeflects.add(this);
        if (!attackNullified) {
            Datastuff.getInstance().pastAttacks.remove(attack);
            Datastuff.getInstance().attacks.add(attack);
            long diff = time.until(attack.getTime().plus(Datastuff.getInstance().settings.getDeflectTime()),
                            MILLIS);
            System.out.println(diff);
            if (diff > 0) {
                attack.setTask(new DemiseTimerTask(attack) {
                    public void run() {
                        attack.sendAttackSuccess(attack);
                    }
                });
                attack.setAttackHandle(Datastuff.SCHEDULER.schedule(attack.getTask(), diff, TimeUnit.MILLISECONDS));
                System.out.println(attack.getAttackHandle().toString());
            } else {
                attack.sendAttackSuccess(attack);
            }
            return diff;
        }
        return -1;
    }
}
