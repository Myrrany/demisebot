import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class DailyUpdates implements Runnable {

    DailyUpdates() {

    }

    public void run() {

        if (Datastuff.getInstance().settings.isDemiseActive()) {
            int dropCount = 0;
            for (Iterator<Map.Entry<Long, Participant>> iterator =
                 Datastuff.getInstance().participants.entrySet().iterator(); iterator.hasNext(); ) {
                Map.Entry<Long, Participant> entry = iterator.next();
                Participant p = entry.getValue();
                if (foundMember(p)) {
                    p.setDailyDeflectCount(0);
                    p.setDailyAttackCount(0);
                    p.setDailyKills(new HashMap<>());
                } else {
                    Datastuff.getInstance().droppedParticipants.put(p.getParticipantId(), p);
                    dropCount++;
                    iterator.remove();
                }
            }
            for (Participant p : Datastuff.getInstance().droppedParticipants.values()) {
                p.setDailyDeflectCount(0);
                p.setDailyAttackCount(0);
                p.setDailyKills(new HashMap<>());
            }
            Datastuff.getInstance().settings.getModChannel().sendMessage("Removed " + dropCount + " participants that" +
                    " have seemingly left the server. Once they rejoin, run `/forcejoin [their @ here] to` reinstate " +
                    "their roles.").queue();
            Datastuff.getInstance().settings.getNewsChannel().sendMessage("Daily deflects have been reset! You all have " + Datastuff.getInstance().settings.getDailyDeflects() + " deflects left today!").queue();
            Datastuff.getInstance().settings.getNewsChannel().sendMessage(Datastuff.getInstance().dailyStats.toString()).queue();
            Datastuff.getInstance().dailyStats.reset();
            Datastuff.getInstance().toFile();
        }
    }

    private boolean foundMember(Participant p) {
        return (Datastuff.getInstance().fps.getMemberById(p.getParticipantId()) != null || Datastuff.getInstance().hermitblr.getMemberById(p.getParticipantId()) != null);
    }
}
