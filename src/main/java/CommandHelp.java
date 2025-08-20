import lombok.Data;

@Data
class CommandHelp {

    private String name;
    private String shortDescription;
    private String longDescription;
    private String usage;
    private boolean hasSubCommand;
    private CommandCategory category;

    CommandHelp(String name, String sd, String ld, String use, boolean sc, CommandCategory cat) {
        this.name = name;
        this.shortDescription = sd;
        this.longDescription = ld;
        this.usage = use;
        this.hasSubCommand = sc;
        this.category = cat;
    }

    CommandHelp() {}
}
