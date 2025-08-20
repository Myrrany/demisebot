import lombok.Data;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.TextChannel;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Data
public class DemiseSettings {
    private Duration deflectTime;
    private transient List<Role> adminRoles;
    private int lives;
    private transient TextChannel devChannel;
    private Long devChannelId;
    private transient TextChannel modChannel;
    private Long modChannelId;
    private transient TextChannel newsChannel;
    private Long newsChannelId;
    private transient TextChannel hewwoChannel;
    private Long hewwoChannelId;
    private String rules;
    private boolean deflect;
    private boolean attack;
    private int dailyDeflects;
    private int dailyAttacks;
    private int dailyKills;
    private boolean demiseActive;
    private LocalDateTime demiseStart;
    private LocalDateTime demiseStop;
    private int maxSuccessfulAttacks;
    private int maxTeamJoins;


    DemiseSettings(Duration duration, Role role) {
        this.deflectTime = duration;
        this.adminRoles = new ArrayList<>();
        this.adminRoles.add(role);
        this.lives = 3;
        this.devChannel = null;
        this.devChannelId = null;
        this.modChannel = null;
        this.modChannelId = null;
        this.newsChannel = null;
        this.newsChannelId = null;
        this.hewwoChannel = null;
        this.hewwoChannelId = null;
        this.rules = "No rules here. Hey, mods? Maybe add some rules...";
        this.deflect = true;
        this.dailyDeflects = 3;
        this.dailyKills = 1;
        this.demiseActive = false;
        this.attack = false;
        this.dailyAttacks = 3;
        this.maxSuccessfulAttacks = 1;
        this.maxTeamJoins = 9999;
    }

    @Override
    public String toString() {

        return "Demise is currently "+ (demiseActive ? "active. Demise started at " + demiseStart.truncatedTo(ChronoUnit.SECONDS) :
                "not active." ) +
                "\nDeflects: " + (deflect ? "Enabled" : "Disabled") +
                "\nDeflects per day: " + dailyDeflects +
                "\nDeflect time: " + deflectTime.toMinutes() + " minutes" +
                "\nLives: " + lives +
                "\nDaily attack limit: " + (attack ? dailyAttacks : "None") +
                "\nDaily limit of attacks on one person: " + dailyKills +
                "\nMaximum amount of successful attacks on one person: " + maxSuccessfulAttacks +
                "\nMaximum amount of teams per person: " + maxTeamJoins +
                "\nRules: " + rules +
                "\nAdmin roles: " + adminRoles.toString() +
                "\nDev Channel: "+ (devChannel == null ? "None set" : devChannel.getName()) +
                "\nMod Channel: " + (modChannel == null ? "None set" : modChannel.getName()) +
                "\nNews Channel: " + (newsChannel == null ? "None set" : newsChannel.getName()) +
                "\nHewwo Channel: " + (hewwoChannel == null ? "None set" : hewwoChannel.getName());
    }

    boolean hasNoAdminPermission(List<Role> roles) {
        for (Role role : roles) {
            if (adminRoles.contains(role)) {
                return false;
            }
        }
        return true;
    }

    void setDevChannel(TextChannel channel) {
        this.devChannel = channel;
        this.devChannelId = channel.getIdLong();
    }

    void setModChannel(TextChannel channel) {
        this.modChannel = channel;
        this.modChannelId = channel.getIdLong();
    }

    void setNewsChannel(TextChannel channel) {
        this.newsChannel = channel;
        this.newsChannelId = channel.getIdLong();
    }

    void setHewwoChannel(TextChannel channel) {
        this.hewwoChannel = channel;
        this.hewwoChannelId = channel.getIdLong();
    }

    void addAdminRole(Role role) {
        if (this.adminRoles == null) {
            this.adminRoles = new ArrayList<>();
        }
        adminRoles.add(role);
    }
}
