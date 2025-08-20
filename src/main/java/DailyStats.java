import lombok.Data;

import java.text.DecimalFormat;
import java.util.*;


@Data
public class DailyStats {
    private static DecimalFormat df2 = new DecimalFormat("#.##");
    private int attacks;
    private int deflects;
    private int livesLost;
    private int deaths;
    private HashMap<Long, Integer> attacksPerPerson;
    private HashMap<Long, Integer> successfulDeflectsPerPerson;

    DailyStats() {
        this.attacks = 0;
        this.deflects = 0;
        this.deaths = 0;
        this.livesLost = 0;
        this.attacksPerPerson = new HashMap<>();
        this.successfulDeflectsPerPerson = new HashMap<>();
    }

    public String toString() {
        return "Attacks today: " + attacks + "\nDeflects today: " + deflects + "\nWhich meant " + livesLost + " lives" +
                " were lost and " + deaths + " participants met their Demise. " + df2.format(percentageHit()) + "% of" +
                " attacks was successful. Out of all " + (Datastuff.getInstance().participants.size() + 1) + " participants, a total of " +
                getLivingAmount() + " living " + (getLivingAmount() == 1 ? "person remains" : "people remain") +
                ".\n\n" + getMassMurderer() + "\n" + getLuckyMFer() + "\n\n" + teamMurder() + "\n\n" + leaderboard();
    }

    private String getMassMurderer() {
        ArrayList<String> murderer = new ArrayList<>();
        if (attacksPerPerson.size() == 0) {
            return "There have somehow not been any attacks.";
        }
        int murders = (Collections.max(attacksPerPerson.values()));
        for (Long id : attacksPerPerson.keySet()) {
            Participant p;
            if (Datastuff.getInstance().participants.containsKey(id)) {
                p = Datastuff.getInstance().participants.get(id);
            } else if (Datastuff.getInstance().droppedParticipants.containsKey(id)) {
                p = Datastuff.getInstance().droppedParticipants.get(id);
            } else {
                continue;
            }
            if (attacksPerPerson.get(id).equals(murders)) {
                murderer.add(p.getLastKnownNickname());
            }
        }
        if (murderer.size() == 1) {
            return "Today's mass murderer of the day is " + murderer.get(0) + " with a " +
                    "whopping " + murders + " attacks.";
        } else {
            String murderers = murderer.toString().replace("[", "").replace("]", "").replaceFirst(",([^,]+)$", " and$1");
            return "Today's mass murderers of the day are " + murderers + " with a " +
                    "whopping " + murders + " attacks.";
        }
    }

    private double percentageHit() {
        if (attacks == 0) {
            return 0;
        } else {
            return ((double) (attacks - deflects) / attacks) * 100;
        }
    }

    private String getLuckyMFer() {
        ArrayList<String> lucky = new ArrayList<>();
        if (successfulDeflectsPerPerson.size() == 0) {
            return "There have somehow not been any deflects.";
        }
        int deflects = (Collections.max(successfulDeflectsPerPerson.values()));
        for (Long id : successfulDeflectsPerPerson.keySet()) {
            Participant p;
            if (Datastuff.getInstance().participants.containsKey(id)) {
                p = Datastuff.getInstance().participants.get(id);
            } else if (Datastuff.getInstance().droppedParticipants.containsKey(id)) {
                p = Datastuff.getInstance().droppedParticipants.get(id);
            } else {
                continue;
            }
            if (successfulDeflectsPerPerson.get(id).equals(deflects)) {
                lucky.add(p.getLastKnownNickname());
            }
        }
        if (lucky.size() == 1) {
            return "Today's lucky motherfucker of the day is " + lucky.get(0) + " with a " +
                    "whopping " + deflects + " deflected attacks on their person.";
        } else {
            String lucksters = lucky.toString().replace("[", "").replace("]", "").replaceFirst(",([^,]+)$", " and$1");
            return "Today's lucky motherfuckers of the day are " + lucksters + " with a " +
                    "whopping " + deflects + " deflected attacks on their persons.";
        }
    }

    private String teamMurder() {
        HashMap<Team, int[]> murders = new HashMap<>();
        for (Participant p : Datastuff.getInstance().participants.values()) {
            for (Team team : p.getTeams()) {
                if (murders.containsKey(team)) {
                    murders.put(team, new int[]{murders.get(team)[0] + p.getAttackCount(),
                            murders.get(team)[1] + 1});
                } else {
                    murders.put(team, new int[]{p.getAttackCount(), 1});
                }
            }
        }
        HashMap<Team, Double> personalMurder = new HashMap<>();
        for (Map.Entry<Team, int[]> entry : murders.entrySet()) {
            personalMurder.put(entry.getKey(), (((double) entry.getValue()[0]) / entry.getValue()[1]));
        }
        if (personalMurder.size() == 0) {
            return "There are no teams yet. There is no most or least murderous team.";
        }
        double murderRate = (Collections.max(personalMurder.values()));
        double peaceRate = (Collections.min(personalMurder.values()));
        ArrayList<String> murderers = new ArrayList<>();
        ArrayList<String> peacers = new ArrayList<>();
        for (Team team : personalMurder.keySet()) {
            if (personalMurder.get(team).equals(murderRate)) {
                murderers.add(team.getTeamName());
            }
            if (personalMurder.get(team).equals(peaceRate)) {
                peacers.add(team.getTeamName());
            }
        }
        String moord;
        if (murderers.size() == 1) {
            moord = "Currently, the most murderous team is " + murderers.get(0) + " with an" +
                    " average murder rate of " + murderRate + " attacks per active member.";
        } else {
            String murdererers = murderers.toString().replace("[", "").replace("]", "").replaceFirst(",([^,]+)$", " " +
                    "and$1");
            moord = "Currently, the most murderous teams are " + murdererers + " with " +
                    "an average murder rate of " + murderRate + " attacks per active member.";
        }
        String vrede;
        if (peacers.size() == 1) {
            vrede = "Currently, the most peaceful team is " + peacers.get(0) + " with " +
                    "an average murder rate of " + peaceRate + " attacks per active member.";
        } else {
            String peacerers = peacers.toString().replace("[", "").replace("]", "").replaceFirst(",([^,]+)$", " " +
                    "and$1");
            vrede = "Currently, the most peaceful teams are " + peacerers + " with " +
                    "an average murder rate of " + peaceRate + " attacks per active member.";
        }

        return moord + "\n" + vrede;
    }

    private String leaderboard() {
        ArrayList<Participant> leaderboard = new ArrayList<>(Datastuff.getInstance().participants.values());
        leaderboard.sort(Comparator.comparing(Participant::getKillCount).reversed()
                .thenComparing(Participant::getAttackCount)
                .thenComparing(Participant::getLastKnownNickname));
        int lbSize = Integer.min(leaderboard.size(), 10);
        StringBuilder sb = new StringBuilder();
        sb.append("**Leaderboard**");
        for (int i = 0; i < lbSize; i++) {
            Participant p = leaderboard.get(i);
            if (p.getKillCount() == 0) {
                break;
            }
            sb.append("\n");
            sb.append(i + 1).append(": ");
            sb.append(p.getLastKnownNickname());
            sb.append(" *(").append(p.getKillCount());
            sb.append(" ").append(p.getKillCount() == 1 ? "kill" : "kills").append(" with ").append(p.getAttackCount());
            sb.append(" ").append(p.getAttackCount() == 1 ? "attack" : "attacks").append(")*");
        }
        return sb.toString();
    }

    private int getLivingAmount() {
        int living = 0;
        for (Participant p : Datastuff.getInstance().participants.values()) {
            if (p.getLives() > 0) {
                living++;
            }
        }
        return living;
    }

    void reset() {
        this.attacks = 0;
        this.deflects = 0;
        this.deaths = 0;
        this.livesLost = 0;
        this.attacksPerPerson = new HashMap<>();
        this.successfulDeflectsPerPerson = new HashMap<>();
    }

    void increaseAttacks(Participant participant) {
        if (attacksPerPerson.containsKey(participant.getParticipantId())) {
            attacksPerPerson.put(participant.getParticipantId(), attacksPerPerson.get(participant.getParticipantId()) + 1);
        } else {
            attacksPerPerson.put(participant.getParticipantId(), 1);
        }
        attacks++;
    }

    void decreaseAttacks(Participant participant) {
        if (participant == null) {
            return;
        }
        if (attacksPerPerson.get(participant.getParticipantId()) == 1) {
            attacksPerPerson.remove(participant.getParticipantId());
            attacks--;
            return;
        }
        attacksPerPerson.put(participant.getParticipantId(),
                attacksPerPerson.get(participant.getParticipantId()) - 1);
        attacks--;
    }

    void increaseDeflects(Participant participant) {
        if (successfulDeflectsPerPerson.containsKey(participant.getParticipantId())) {
            successfulDeflectsPerPerson.put(participant.getParticipantId(),
                    successfulDeflectsPerPerson.get(participant.getParticipantId()) + 1);
        } else {
            successfulDeflectsPerPerson.put(participant.getParticipantId(), 1);
        }
        deflects++;
    }

    private void decreaseDeflects(Participant participant) {
        if (participant == null) {
            return;
        }
        if (successfulDeflectsPerPerson.get(participant.getParticipantId()) == 1) {
            successfulDeflectsPerPerson.remove(participant.getParticipantId());
            deflects--;
            return;
        }
        successfulDeflectsPerPerson.put(participant.getParticipantId(),
                successfulDeflectsPerPerson.get(participant.getParticipantId()) - 1);
        deflects--;
    }

    void decreaseDeflects(long id) {
        Participant p = findParticipantById(id);
        decreaseDeflects(p);
    }

    void increaseLivesLost() {
        livesLost++;
    }

    void increaseDeaths() {
        deaths++;
    }

    void decreaseLivesLost() {
        livesLost--;
    }

    void decreaseDeaths() {
        deaths--;
    }

    private Participant findParticipantById(long id) {
        Participant p = Datastuff.getInstance().participants.get(id);
        if (p == null) {
            p = Datastuff.getInstance().droppedParticipants.get(id);
        }
        return p;
    }
}
