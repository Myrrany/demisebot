import lombok.Data;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

@Data
class Participant {

    private Long participantId;
    private String lastKnownNickname;
    private boolean isHermitblr;
    private int lives;
    private int attackCount;
    private int killCount;
    private int deflectCount;
    private boolean hasClaimableLife;
    private int dailyDeflectCount;
    private int dailyAttackCount;
    private HashMap<Long, Integer> dailyKills;
    private HashMap<Long, Integer> kills;
    private boolean isDead;
    private ArrayList<Team> teams;
    private int timesAttacked;
    private int timesDefended;

    Participant(Member member) {
        Guild guild = member.getGuild();
        this.participantId = member.getIdLong();
        this.lives = Datastuff.getInstance().settings.getLives();
        this.isHermitblr = guild.equals(Datastuff.getInstance().hermitblr);
        this.lastKnownNickname = member.getEffectiveName();
        if (isHermitblr) {
            Datastuff.getInstance().hermitblr.addRoleToMember(member, Datastuff.getInstance().roles.get(lives)).queue();
            Datastuff.getInstance().hermitblr.addRoleToMember(member, Datastuff.getInstance().roles.get(lives + 1)).queue();
        } else {
            Datastuff.getInstance().fps.addRoleToMember(member, Datastuff.getInstance().roles.get(lives)).queue();
            Datastuff.getInstance().fps.addRoleToMember(member, Datastuff.getInstance().roles.get(lives + 1)).queue();
        }
        this.attackCount = 0;
        this.killCount = 0;
        this.deflectCount = 0;
        this.hasClaimableLife = false;
        this.dailyKills = new HashMap<>();
        this.kills = new HashMap<>();
        this.dailyDeflectCount = 0;
        this.dailyAttackCount = 0;
        this.isDead = false;
        this.teams = new ArrayList<>();
        this.timesDefended = 0;
        this.timesAttacked = 0;
    }

    void decreaseLives() {
        if (isDead && this.lives == 0) {
            return;
        } else {
            isDead = false;
        }
        if (this.lives != 0) {
            this.lives -= 1;
        }
        if (this.lives == 0) {
            isDead = true;
            this.hitZeroLives();
        }
    }

    void increaseKillCount() {
        this.killCount += 1;
    }

    void increaseDeflectCount() {
        this.deflectCount += 1;
    }

    void decreaseDeflectCount() {
        this.deflectCount -= 1;
    }

    void increaseAttackCount() {
        this.attackCount += 1;
    }

    void decreaseAttackCount() {
        this.attackCount -= 1;
    }

    void increaseLives() {
        if (isDead) {
            isDead = false;
            Datastuff.getInstance().dailyStats.decreaseDeaths();
            Datastuff.getInstance().settings.getNewsChannel().sendMessage(lastKnownNickname +
                    " somehow managed to get resurrected!").queue();
        }
        this.lives += 1;
    }

    void increaseDailyDeflectCount() {
        this.dailyDeflectCount += 1;
    }

    void increaseDailyAttackCount() {
        this.dailyAttackCount += 1;
    }

    void decreaseDailyDeflectCount() {
        this.dailyDeflectCount -= 1;
    }

    void decreaseDailyAttackCount() {
        this.dailyAttackCount -= 1;
    }

    private void hitZeroLives() {
        Datastuff.getInstance().dailyStats.increaseDeaths();
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        Duration timeAlive = Duration.between(Datastuff.getInstance().settings.getDemiseStart(), now);
        if (participantId.equals(Datastuff.LUCKY)) {
            Datastuff.getInstance().settings.getNewsChannel().sendMessage(lastKnownNickname +
                    " has finally died! They *somehow* managed to stay alive for " + Datastuff.humanReadableFormat(timeAlive.withNanos(0)) + ", despite everyone's best efforts.").queue();
        } else if (participantId.equals(Datastuff.EMRYS)) {
            Datastuff.getInstance().settings.getNewsChannel().sendMessage(lastKnownNickname +
                    " was incinerated by firewall! They burnt to a crisp after " + Datastuff.humanReadableFormat(timeAlive.withNanos(0)) + " of Demise.").queue();
        } else {
            Datastuff.getInstance().settings.getNewsChannel().sendMessage(lastKnownNickname +
                    " has died! They managed to stay alive for " + Datastuff.humanReadableFormat(timeAlive.withNanos(0))).queue();
        }

    }

    void addSuccessfulAttack(Long targetId) {
        if (kills.containsKey(targetId)) {
            kills.put(targetId, kills.get(targetId) + 1);
        } else {
            kills.put(targetId, 1);
        }
        if (dailyKills.containsKey(targetId)) {
            dailyKills.put(targetId, dailyKills.get(targetId) + 1);
        } else {
            dailyKills.put(targetId, 1);
        }
    }

    void takeKill(Long targetId) {
        kills.put(targetId, kills.get(targetId) - 1);
    }

    void takeDailyKill(Long targetId) {
        dailyKills.put(targetId, dailyKills.get(targetId) - 1);
    }

    void reset() {
        kills = new HashMap<>();
        killCount = 0;
        attackCount = 0;
        deflectCount = 0;
        dailyDeflectCount = 0;
        dailyAttackCount = 0;
        lives = Datastuff.getInstance().settings.getLives();
        isDead = false;
        hasClaimableLife = false;
        timesAttacked = 0;
        timesDefended = 0;
    }

    String stats() {
        return "Lives left: " + this.lives + "\nAttacks made: " + this.attackCount + " (" + this.killCount + " " +
                "successful)\nDeflects made: " + this.deflectCount;
    }

    String lifeString() {
        if (this.lives > 1) {
            return this.lastKnownNickname + " has " + this.lives + " lives remaining.";
        } else if (this.lives == 1) {
            return this.lastKnownNickname + " has " + this.lives + " life remaining.";
        } else {
            return this.lastKnownNickname + " is dead.";
        }
    }

    String getAsMention() {
        return "<@" + this.participantId + ">";
    }

    void setLastKnownNickname(String name) {
        this.lastKnownNickname = name.replace("*", "\\*").replace("|", "\\|").replace("~", "\\~");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Participant that = (Participant) o;
        return Objects.equals(participantId, that.participantId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(participantId);
    }
}
