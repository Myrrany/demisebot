import lombok.Data;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Role;

import java.util.ArrayList;
import java.util.Objects;

@Data
public class Team {
    private Long guildId;
    private Long roleId;
    private String teamName;
    private ArrayList<Long> members;

    Team(Guild guild, Role role) {
        this.guildId = guild.getIdLong();
        this.roleId = role.getIdLong();
        this.teamName = role.getName();
        this.members = new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Team team = (Team) o;
        return guildId.equals(team.guildId) &&
                roleId.equals(team.roleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(guildId, roleId);
    }
}
