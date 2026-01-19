import lombok.Data;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@Data
class Attack {


    transient ScheduledFuture<?> attackHandle;
    private transient Member target;
    private transient Member attacker;
    private Long targetId;
    private Long attackerId;
    private LocalDateTime time;
    private LocalDateTime successTime;
    private transient MessageChannel channel;
    private Long channelId;
    private transient DemiseTimerTask task;
    private transient Guild guild;
    private Long guildId;
    private boolean tookLife;
    private Duration deflectTimerAtAttackTime;

    Attack(@NotNull Member target, @NotNull Member attacker, @NotNull MessageChannel channel, @NotNull Guild guild) {
        this.target = target;
        this.targetId = target.getIdLong();
        this.attacker = attacker;
        this.attackerId = attacker.getIdLong();
        this.channel = channel;
        this.channelId = channel.getIdLong();
        this.guild = guild;
        this.guildId = guild.getIdLong();
        this.tookLife = false;
        this.time = LocalDateTime.now(ZoneOffset.UTC);
        this.successTime = LocalDateTime.now(ZoneOffset.UTC);
    }

    Attack(@NotNull Member target, @NotNull Member attacker, @NotNull Guild guild, @NotNull MessageChannel channel) {
        this.target = target;
        this.attacker = attacker;
        this.time = LocalDateTime.now(ZoneOffset.UTC);
        this.channel = channel;
        this.targetId = target.getIdLong();
        this.attackerId = attacker.getIdLong();
        this.channelId = channel.getIdLong();
        this.guild = guild;
        this.guildId = guild.getIdLong();
        this.tookLife = false;
        this.task = new DemiseTimerTask(this) {
            public void run() {
                sendAttackSuccess(this.timerAttack);
            }
        };

        deflectTimerAtAttackTime = Datastuff.getInstance().settings.getDeflectTime();
        attackHandle = Datastuff.SCHEDULER.schedule(task, deflectTimerAtAttackTime.toMillis(), TimeUnit.MILLISECONDS);
    }


    void sendAttackSuccess(Attack attack) {
        this.successTime = LocalDateTime.now(ZoneOffset.UTC);
        Datastuff.getInstance().pastAttacks.add(attack);
        Datastuff.getInstance().attacks.remove(attack);
        Participant p;
        Participant att;
        boolean alreadyDead;
        if (Datastuff.getInstance().participants.containsKey(attackerId)) {
            att = Datastuff.getInstance().participants.get(attackerId);
        } else if (Datastuff.getInstance().droppedParticipants.containsKey(attackerId)) {
            att = Datastuff.getInstance().droppedParticipants.get(attackerId);
        } else {
            Datastuff.getInstance().settings.getModChannel().sendMessage("An attack from " + attacker.getAsMention() +
                    " failed due to them no longer being a participant.").queue();
            return;
        }
        boolean dropped = false;

        if (guild.getMemberById(targetId) == null && Datastuff.getInstance().participants.containsKey(targetId)) {
            dropped = true;
            Participant par = Datastuff.getInstance().participants.get(targetId);
            Datastuff.getInstance().participants.remove(targetId);
            Datastuff.getInstance().droppedParticipants.put(targetId, par);
        }
        if (Datastuff.getInstance().participants.containsKey(targetId)) {
            p = Datastuff.getInstance().participants.get(targetId);
            alreadyDead = p.getLives() == 0;
            guild.removeRoleFromMember(target,
                    Datastuff.getInstance().roles.get(p.getLives())).queue();
            Datastuff.getInstance().participants.get(targetId).decreaseLives();
            guild.addRoleToMember(target,
                    Datastuff.getInstance().roles.get(p.getLives())).queue();
        } else if (Datastuff.getInstance().droppedParticipants.containsKey(targetId) || dropped) {
            p = Datastuff.getInstance().droppedParticipants.get(targetId);
            alreadyDead = p.getLives() == 0;
            Datastuff.getInstance().droppedParticipants.get(targetId).decreaseLives();
            dropped = true;
        } else {
            Datastuff.getInstance().settings.getModChannel().sendMessage("An attack on " + target.getAsMention() + " " +
                    "failed due to them no longer being a participant.").queue();
            return;
        }
        att.addSuccessfulAttack(targetId);
        att.increaseKillCount();
        if (!alreadyDead) {
            Datastuff.getInstance().settings.getNewsChannel().sendMessage((dropped ? p.getLastKnownNickname() :
                    target.getAsMention()) + " did not deflect " + attacker.getEffectiveName() +
                    "'s attack in time, and lost a life! They're now on " + p.getLives() + (p.getLives() == 1 ? " life." : " lives.")).queue();
            attack.setTookLife(true);
            Datastuff.getInstance().dailyStats.increaseLivesLost();
        } else {
            Datastuff.getInstance().settings.getNewsChannel().sendMessage(target.getAsMention() + " died between the start and end of " + attacker.getEffectiveName() + "'s " +
                    "attack, so their corpse is getting stabbed some more.").queue();
        }
        Datastuff.getInstance().toFile();

    }

    @Override
    public String toString() {
        return "";
    }
}
