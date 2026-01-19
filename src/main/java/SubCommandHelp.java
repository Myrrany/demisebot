import lombok.Data;
import lombok.EqualsAndHashCode;
@Data
@EqualsAndHashCode(callSuper = false)
public class SubCommandHelp extends CommandHelp {

    private CommandHelp topCommand;

    SubCommandHelp(String name, String sd, String ld, String use, CommandHelp tc) {
        super(name, sd,ld, use, false, CommandCategory.MOD);
        this.topCommand = tc;
    }

    SubCommandHelp() {
        super();
    }
}
