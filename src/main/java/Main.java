import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.*;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.entities.channel.concrete.PrivateChannel;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent;
import net.dv8tion.jda.api.events.guild.member.update.GuildMemberUpdateNicknameEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.role.update.RoleUpdateNameEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.Command;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.FileUpload;
import net.dv8tion.jda.api.utils.MemberCachePolicy;
import net.dv8tion.jda.api.utils.cache.CacheFlag;

import org.apache.commons.collections4.Bag;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import lombok.NonNull;

import javax.management.relation.RoleNotFoundException;
import javax.security.auth.login.LoginException;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static java.time.temporal.ChronoUnit.MILLIS;

public class Main extends ListenerAdapter {


    public static void main(String[] args) throws LoginException, InterruptedException {
        if (args.length == 0) {
            System.err.println("Error! No bot token was found!");
            return;
        }
        String token = args[0];
        JDABuilder builder = JDABuilder.create(token, GatewayIntent.GUILD_MESSAGES,
                GatewayIntent.DIRECT_MESSAGES, GatewayIntent.GUILD_MEMBERS, GatewayIntent.GUILD_PRESENCES);
        builder.setActivity(Activity.playing("Demise"));
        builder.setMemberCachePolicy(MemberCachePolicy.ALL);
        builder.addEventListeners(new Main());
        builder.disableCache(CacheFlag.VOICE_STATE, CacheFlag.EMOJI, CacheFlag.STICKER, CacheFlag.SCHEDULED_EVENTS);
        JDA jda = builder.build();
        jda.awaitReady();

//        for (Command command : jda.retrieveCommands().complete()) {
//            command.delete().queue();
//        }
        Guild hermitblr = jda.getGuildById(Datastuff.DEMISESERVER);
        Guild fps = jda.getGuildById(Datastuff.FPS);
        Datastuff.getInstance().fps = fps;
        Datastuff.getInstance().hermitblr = hermitblr;
        List<Guild> guilds = new ArrayList<>();
        TextChannel hermitblrSys = null;
        TextChannel fpsSys = null;
        if (hermitblr != null) {
            guilds.add(hermitblr);
            hermitblrSys = hermitblr.getSystemChannel();
//            for (Command command : hermitblr.retrieveCommands().complete()) {
//                command.delete().queue();
//            }
        }
        if (fps != null) {
            guilds.add(fps);
            fps.upsertCommand("purge", "Purge all participants, both old and new, teams, and attacks.").queue();
            fpsSys = fps.getSystemChannel();
            if (fpsSys != null) {
                fpsSys.sendMessage("HEWWO [redacted] TIME TO DIE").queue();
            }
//            for (Command command : fps.retrieveCommands().complete()) {
//                command.delete().queue();
//            }
        }
        if (guilds.size() == 0) {
            System.err.println("Watch out! No guilds found!");
            System.err.println("Turning bot off...");
            System.exit(0);
        }
        Guild guildTemp;
        if (hermitblr != null) {
            guildTemp = hermitblr;
        } else {
            guildTemp = fps;
        }
        guildTemp.upsertCommand("forceleave", "Make someone leave the game of Demise. Mod only")
                .addOption(OptionType.USER, "volunteer", "The person that completely voluntarily will leave.",
                        true).queue();
        guildTemp.upsertCommand("join", "Join the game of Demise.").queue();
        guildTemp.upsertCommand("forcejoin", "Make someone join the game of Demise. Mod only.")
                .addOption(OptionType.USER, "volunteer", "The person that completely voluntarily will join.",
                        true).queue();
        guildTemp.upsertCommand("leave", "Leave the game of Demise.").queue();
        guildTemp.upsertCommand("attack", "Register a Demise attack. Please send your actual attack in a separate " +
                        "message.")
                .addOption(OptionType.USER, "target", "The target to attack.", true)
                .addOption(OptionType.USER, "attacker", "The target you're placing the attack for. Defaults to " +
                                "the person calling the command.",
                        false)
                .addOption(OptionType.BOOLEAN, "autohit", "Bypass any possibility to deflect. Mod only.", false)
                .queue();
        guildTemp.upsertCommand("deflect", "Register a Demise deflect. Please send your actual deflect in a separate " +
                        "message.")
                .addOption(OptionType.USER, "attacker", "The target you deflect.", true)
                .addOption(OptionType.USER, "defendee", "The target you're deflecting for. Defaults to the person" +
                                " calling the command.",
                        false)
                .addOption(OptionType.USER, "proxy", "The person you're proxying as. Mod only.", false)
                .queue();

        for (Guild guild : guilds) {
            guild.upsertCommand("attackcheck", "Check whether you can currently attack a specific target.")
                    .addOption(OptionType.USER, "target", "The target you have in mind.", true).queue();

            guild.upsertCommand("rules", "Display the rules of Demise.").queue();
            guild.upsertCommand("lives", "Display the amount of lives you or someone else has.").
                    addOption(OptionType.USER, "target", "The person you want to look up. Defaults to the person " +
                            "calling the command.").queue();
            guild.upsertCommand("settings", "Adjust the settings of this Demise game. Mod only.")
                    .addSubcommands(new SubcommandData("deflecttimer", "Change the time players have to" +
                            " deflect. Does NOT update attacks in progress")
                            .addOption(OptionType.STRING, "deflecttime", "Based on the ISO-8601 duration format " +
                                    "PnDTnHnMn.nS. Let Sol know if you need help with this.", true)
                            .addOption(OptionType.BOOLEAN, "force", "Setting this to true will force this updated deflecttime" +
                                    " to all attacks currently in progress."))
                    .addSubcommands(new SubcommandData("lives", "Change the amount of lives a target starts with.")
                            .addOption(OptionType.INTEGER, "lives", "How many lives the players will have.", true))
                    .addSubcommands(new SubcommandData("dailydeflects", "Change the amount of deflects participants " +
                            "have each day.")
                            .addOption(OptionType.INTEGER, "deflects", "How many deflects the participants will have.",
                                    true))
                    .addSubcommands(new SubcommandData("dailyattacks", "Change the amount of attacks participants " +
                            "have each day.")
                            .addOption(OptionType.INTEGER, "attacks", "How many attacks the participants will have.",
                                    true))
                    .addSubcommands(new SubcommandData("modchannel",
                            "Set the channel this command is sent to as mod channel."))
                    .addSubcommands(new SubcommandData("devchannel", "Set the channel this command is sent to as dev " +
                            "channel."))
                    .addSubcommands(new SubcommandData("newschannel", "Set the channel this command is sent to as " +
                            "news channel."))
                    .addSubcommands(new SubcommandData("hewwo", "Set the channel this command is sent to as " +
                            "channel for the bootup hewwo."))
                    .addSubcommands(new SubcommandData("ruleschannel", "Set the channel this command is sent to as " +
                            "the channel the rules are in."))
                    .addSubcommands(new SubcommandData("deflect", "Toggle the ability to deflect attacks")
                            .addOption(OptionType.BOOLEAN, "toggle", "'True' if deflect should be on, 'False' if off"
                                    , true))
                    .addSubcommands(new SubcommandData("attack", "Toggle limited daily attacks.")
                            .addOption(OptionType.BOOLEAN, "toggle", "'True' if attacks should be limited, 'False' if" +
                                    " unlimited", true))
                    .addSubcommands(new SubcommandData("show", "Shows the current settings."))
                    .addSubcommands(new SubcommandData("rules",
                            "Edit the message shown via /rules.")
                            .addOption(OptionType.STRING, "message", "The message you want to set.", true))
                    .addSubcommands(new SubcommandData("maxattacks",
                            "Set the total amount of successful attacks a participant can have on the same person.")
                            .addOption(OptionType.INTEGER, "max", "The maximum amount", true))
                    .addSubcommands(new SubcommandData("dailykills",
                            "Set the daily amount of successful attacks a participant can have on the same person.")
                            .addOption(OptionType.INTEGER, "max", "The maximum amount", true))
                    .addSubcommands(new SubcommandData("maxteams", "Set the maximum number of teams a participant may" +
                            " join.")
                            .addOption(OptionType.INTEGER, "max", "Maximum value", true))
                    .addSubcommands(new SubcommandData("fix", "Gives all Demise participants the Participated in Demise 4 role.")).queue();
            guild.upsertCommand("harm", "Take a life from a Demise participant. Mod only.")
                    .addOption(OptionType.USER, "target", "The person to take a life from", true).queue();
            guild.upsertCommand("heal", "Give a life to a Demise participant. Mod only.")
                    .addOption(OptionType.USER, "target", "The person to give a life to", true).queue();
            guild.upsertCommand("massattack", "Attack multiple participants at once.")
                    .addOption(OptionType.STRING, "targets",
                            "The people to attack. @ all of them separately.", true).queue();
            guild.upsertCommand("massdeflect", "Deflect multiple attacks at once.")
                    .addOption(OptionType.STRING, "attackers",
                            "The attackers to deflect. @ all of them separately.", true).queue();
            guild.upsertCommand("massheal", "Give lives to multiple participants at once. Mod only.")
                    .addOption(OptionType.STRING, "targets",
                            "The people to give a life to. @ all of them separately.", true).queue();
            guild.upsertCommand("massharm", "Take lives from multiple participants at once. Mod only.")
                    .addOption(OptionType.STRING, "targets",
                            "The people to take a life from. @ all of them separately.", true).queue();
            guild.upsertCommand("demise", "Controls the flow of Demise. Mod only.")
                    .addSubcommands(new SubcommandData("start", "Start Demise."))
                    .addSubcommands(new SubcommandData("stop", "Stop Demise.")).queue();
            guild.upsertCommand("team", "Everything to do with team administration. Mod only.")
                    .addSubcommands(new SubcommandData("register", "Add a team to the roster.")
                            .addOption(OptionType.ROLE, "team", "The role associated with the team.", true))
                    .addSubcommands(new SubcommandData("assign", "Assign a team to a participant.")
                            .addOption(OptionType.USER, "participant", "The participant", true)
                            .addOption(OptionType.ROLE, "team", "The role associated with the team", true))
                    .addSubcommands(new SubcommandData("unassign", "Remove a participant from a team.")
                            .addOption(OptionType.USER, "participant", "The participant", true)
                            .addOption(OptionType.ROLE, "team", "The role associated with the team", true))
                    .addSubcommands(new SubcommandData("disband", "Remove a team from the roster, and take away " +
                            "the role from all team members.")
                            .addOption(OptionType.ROLE, "team", "The role associated with the team.", true))
                    .addSubcommands(new SubcommandData("massassign", "Assign multiple participants to a team.")
                            .addOption(OptionType.ROLE, "team", "The role associated with the team.", true)
                            .addOption(OptionType.STRING, "participants", "The participants to add. @ all of them separately.", true))
                    .addSubcommands(new SubcommandData("fix", "A fix for teams being broken.")
                            .addOption(OptionType.ROLE, "team", "The role associated with the team", true)).queue();
            guild.upsertCommand("target", "Pulls up a random target for you.")
                    .addOption(OptionType.BOOLEAN, "friendlyfire", "When this is set to 'true', you might also get a " +
                            "teammate. Default is 'false'")
                    .addOption(OptionType.BOOLEAN, "teamless", "When this is set to 'true', you will only get a teamless person. Default is 'false'")
                    .addOption(OptionType.BOOLEAN, "onlyfriendlyfire", "When this is set to 'true', you will only get a teammate. Default is 'false'")
                    .addOption(OptionType.BOOLEAN, "onlyvalidnow", "Whenset to 'true', you will only get targets you aren't already attacking. Default is 'false'")
                    .addOption(OptionType.INTEGER, "amount", "The amount of targets to pull up. Default is 1.").queue();
            guild.upsertCommand("teamtarget", "Pulls up a random target from a specific team for you.")
                    .addOption(OptionType.ROLE, "team", "The role associated with the team", true)
                    .addOption(OptionType.INTEGER, "amount", "The amount of targets to pull up. Default is 1.").queue();
            guild.upsertCommand("nullify", "Allows the nullification of the last attack/deflect that fits the given " +
                            "parameters. Mod only.")
                    .addSubcommands(new SubcommandData("attack", "Allows nullification of attacks.")
                            .addOption(OptionType.USER, "attacker", "The attacker associated with the attack.", true)
                            .addOption(OptionType.USER, "target", "The target of the attack.", true))
                    .addSubcommands(new SubcommandData("deflect", "Allows nullification of deflects.")
                            .addOption(OptionType.USER, "attacker", "The attacker the deflect was against.", true)
                            .addOption(OptionType.USER, "defendee", "The participant defended by the deflect.", true)
                            .addOption(OptionType.USER, "defender",
                                    "The participant executing the deflect. Defaults to the defendee if left blank.")).queue();
            guild.upsertCommand("dailies",
                    "Look up how close to the daily attack and deflect limits you are.")
                    .addOption(OptionType.USER, "target", "The participant to target.", true).queue();
            guild.upsertCommand("stats", "Retrieves the stats of a participant.")
                    .addOption(OptionType.USER, "participant", "The participant you want to check the stats of.",
                            false).queue();
            guild.upsertCommand("teamstats", "Retrieves the stats of a team.")
                    .addOption(OptionType.ROLE, "team", "The team you want to check the stats of.",
                            true).queue();
            guild.upsertCommand("teammates", "Retrieves the amount of unique living teammates a participant has.")
                    .addOption(OptionType.USER, "target", "The participant to target.", true).queue();
            guild.upsertCommand("teamlookup", "Retrieves members of a specific team.")
                    .addOption(OptionType.ROLE, "team", "The team you want information of.", true).queue();
            guild.upsertCommand("lifelookup", "Retrieves participants with a specific amount of lives.")
                    .addOption(OptionType.ROLE, "lives", "The life amount you want to look up.", true).queue();
            guild.upsertCommand("teamlist", "Displays a list of all teams.").queue();
            guild.upsertCommand("leaderboard", "Shows the leaderboard of most successful attackers.").queue();
            guild.upsertCommand("kiss", "Gives a little smooch to another person.")
                    .addOption(OptionType.USER, "target", "The person you want to kiss.", true)
                    .addOption(OptionType.BOOLEAN, "platonic", "Whether I should add /p to the end.", true).queue();
            guild.upsertCommand("kick", "Gives a kick to another person.")
                    .addOption(OptionType.USER, "target", "The person you want to kick.", true)
                    .addOption(OptionType.BOOLEAN, "derogatory", "Whether I should add (derogatory) to the end.", true).queue();
            guild.upsertCommand("bite", "Bite another person.")
                    .addOption(OptionType.USER, "target", "The person you want to bite.", true)
                    .addOption(OptionType.BOOLEAN, "derogatory", "Whether I should add (derogatory) to the end.", true).queue();
            guild.upsertCommand("gaymeter", "Calculates how gay a user is.")
                    .addOption(OptionType.USER, "target", "The user you want to target. If not given, defaults to you.").queue();
            guild.upsertCommand("openattacks", "Displays a list of all ongoing attacks against a participant.")
                    .addOption(OptionType.MENTIONABLE, "target", "The participant or team you want to check. Defaults to the user if left blank.").queue();
            guild.upsertCommand("fridgecheck", "Check Luke's fridge.").queue();
            guild.upsertCommand("myattacks", "Displays a list of all a participant's ongoing attacks.")
                    .addOption(OptionType.MENTIONABLE, "target", "The participant or team you want to check. Defaults to the user if left blank.").queue();
            guild.upsertCommand("allopenattacks", "Displays a list of all ongoing attacks.").queue();
            guild.upsertCommand("nextattacks", "Displays a list of the next ten people to lose a life.").queue();
            guild.upsertCommand("state", "Retrieves a state for a participant.").queue();
            guild.upsertCommand("stateadd", "Add a state to the list of states.")
                    .addOption(OptionType.STRING, "state", "The state to add.", true).queue();
            guild.upsertCommand("fridgestuff", "Add something to the contents of Luke's fridge.")
                    .addOption(OptionType.STRING, "content", "The content to add", true).queue();
            guild.upsertCommand("stateedit", "Edit a state.")
                    .addOption(OptionType.INTEGER, "statenumber", "The number of the state to edit.", true)
                    .addOption(OptionType.STRING, "state", "The new text for the state.", true).queue();
            guild.upsertCommand("stateremove", "Remove a state.")
                    .addOption(OptionType.INTEGER, "statenumber", "The number of the state to remove.", true).queue();
            guild.upsertCommand("liststates", "List all possible states.").queue();
            for (Command command : guild.retrieveCommands().complete()) {
                Datastuff.getInstance().guildCommands.put(command.getIdLong(), command);
            }
        }
        jda.upsertCommand("bug", "For when you want to let the devs know of a bug you encountered. This is NOT " +
                        "anonymous.")
                .addOption(OptionType.STRING, "bugreport", "Any and all information about the bug, such as " +
                        "how you encountered it, what it looks like, etc.", true).queue();
        jda.upsertCommand("feature", "For when you want to request a new feature for the bot. This is NOT " +
                        "anonymous.")
                .addOption(OptionType.STRING, "feature", "A description of the feature you'd like to see. Detailed feature requests make devs happy!", true).queue();
        jda.upsertCommand("credits", "Tells you who made this bot.").queue();
        jda.upsertCommand("help", "Sends a help message to your DM's.")
                .addOption(OptionType.STRING, "command", "To specify the command you want help with.").queue();
        jda.upsertCommand("ping", "Calculate ping of the bot.").queue();
        Datastuff.getInstance();
        if (Datastuff.getInstance().settings == null && fps != null) {
            Role admin = fps.getRolesByName(Datastuff.CYBER, false).get(0);
            Datastuff.getInstance().settings = new DemiseSettings(Duration.parse("PT2H"), admin);
            Datastuff.getInstance().settings.addAdminRole(fps.getRolesByName(Datastuff.DEMMOD, false).get(0));
            addHermitblrAdmins(hermitblr);
        } else if (fps != null) {
            Datastuff.getInstance().settings.addAdminRole(fps.getRolesByName(Datastuff.CYBER, false).get(0));
            Datastuff.getInstance().settings.addAdminRole(fps.getRolesByName(Datastuff.DEMMOD, false).get(0));
            addHermitblrAdmins(hermitblr);
        } else if (Datastuff.getInstance().settings == null) {
            Role admin = hermitblr.getRolesByName(Datastuff.HOST, false).get(0);
            Datastuff.getInstance().settings = new DemiseSettings(Duration.parse("PT2H"), admin);
        }

        if (Datastuff.getInstance().settings.getModChannelId() != null) {
            TextChannel mod = jda.getTextChannelById(Datastuff.getInstance().settings.getModChannelId());
            if (mod != null) {
                Datastuff.getInstance().settings.setModChannel(mod);
            }
        } else {
            if (fpsSys != null) {
                fpsSys.sendMessage("Warning! No mod channel set! Please set one by using `/settings modchannel`.").queue();
            }
            if (hermitblrSys != null) {
                hermitblrSys.sendMessage("Warning! No mod channel set! Please set one by using `/settings modchannel`.").queue();
            }
        }
        boolean hewwo = false;
        if (Datastuff.getInstance().settings.getHewwoChannelId() != null) {
            TextChannel hewwoHewwo = jda.getTextChannelById(Datastuff.getInstance().settings.getHewwoChannelId());
            if (hewwoHewwo != null) {
                Datastuff.getInstance().settings.setHewwoChannel(hewwoHewwo);
                hewwo = true;
            }
        } else {
            if (fpsSys != null) {
                fpsSys.sendMessage("Warning! No hewwo channel set! Please set one by using `/settings hewwo`.").queue();
            }
            if (hermitblrSys != null) {
                hermitblrSys.sendMessage("Warning! No hewwo channel set! Please set one by using `/settings hewwo`.").queue();
            }
        }
        if (Datastuff.getInstance().settings.getDevChannelId() != null) {
            TextChannel dev = jda.getTextChannelById(Datastuff.getInstance().settings.getDevChannelId());
            if (dev != null) {
                Datastuff.getInstance().settings.setDevChannel(dev);
            }
        } else {
            if (fpsSys != null) {
                fpsSys.sendMessage("Warning! No dev channel set! Please set one by using `/settings devchannel`.").queue();
            }
            if (hermitblrSys != null) {
                hermitblrSys.sendMessage("Warning! No dev channel set! Please set one by using `/settings devchannel`.").queue();
            }
        }
        if (Datastuff.getInstance().settings.getNewsChannelId() != null) {
            TextChannel news = jda.getTextChannelById(Datastuff.getInstance().settings.getNewsChannelId());
            if (news != null) {
                Datastuff.getInstance().settings.setNewsChannel(news);
            }
        } else {
            if (fpsSys != null) {
                fpsSys.sendMessage("Warning! No news channel set! Please set one by using `/settings newschannel`.").queue();
            }
            if (hermitblrSys != null) {
                hermitblrSys.sendMessage("Warning! No news channel set! Please set one by using `/settings newschannel`.").queue();
            }
        }
        if (Datastuff.getInstance().settings.getRulesChannelId() != null) {
            TextChannel dev = jda.getTextChannelById(Datastuff.getInstance().settings.getRulesChannelId());
            if (dev != null) {
                Datastuff.getInstance().settings.setRulesChannel(dev);
            }
        } else {
            if (fpsSys != null) {
                fpsSys.sendMessage("Warning! No rules channel set! Please set one by using `/settings ruleschannel`.").queue();
            }
            if (hermitblrSys != null) {
                hermitblrSys.sendMessage("Warning! No rules channel set! Please set one by using `/settings ruleschannel`.").queue();
            }
        }
        if (Datastuff.getInstance().dailyStats == null) {
            Datastuff.getInstance().dailyStats = new DailyStats();
        }
        if (Datastuff.getInstance().teams == null) {
            Datastuff.getInstance().teams = new HashMap<>();
        }
        if (Datastuff.getInstance().pastDeflects == null) {
            Datastuff.getInstance().pastDeflects = new ArrayList<>();
        }
        if (Datastuff.getInstance().states == null) {
            Datastuff.getInstance().states = new ArrayList<>();
        }
        if (Datastuff.getInstance().fridgeContents == null) {
            Datastuff.getInstance().fridgeContents = new ArrayList<>();
        }
        boolean update = true;
        if (hermitblr != null) {
            try {
                updateRolesHermitblr();
            } catch (RoleNotFoundException e) {
                Datastuff.getInstance().settings.getModChannel().sendMessage("I experienced issues during startup because of missing roles. Please resolve this, then kick Sol for a restart: \n" + e.getMessage()).queue();
                update = false;
            }
        } else {
            updateRoles();
        }
        Datastuff.getInstance().toFile();
        System.out.println(Datastuff.getInstance().settings.toString());
        for (int i = 0; i < Datastuff.getInstance().attacks.size(); i++) {
            Attack a = Datastuff.getInstance().attacks.get(i);
            long diff =
                    LocalDateTime.now(ZoneOffset.UTC).until(a.getTime().plus(a.getDeflectTimerAtAttackTime()),
                            MILLIS);
            a.setGuild(jda.getGuildById(a.getGuildId()));
            a.setAttacker(a.getGuild().getMemberById(a.getAttackerId()));
            a.setTarget(a.getGuild().getMemberById(a.getTargetId()));
            a.setChannel(jda.getTextChannelById(a.getChannelId()));
            resetDeflectTimer(a, diff);
        }
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        LocalDateTime nextRun = now.withHour(0).withMinute(0).withSecond(0);
        if (now.compareTo(nextRun) > 0)
            nextRun = nextRun.plusDays(1);

        Duration duration = Duration.between(now, nextRun);
        long initialDelay = duration.getSeconds();


        Datastuff.SCHEDULER = Executors.newScheduledThreadPool(1);
        Datastuff.SCHEDULER.scheduleAtFixedRate(new DailyUpdates(),
                initialDelay,
                TimeUnit.DAYS.toSeconds(1),
                TimeUnit.SECONDS);

        HelpText.loadHelpText();
        if (update) {
            for (Participant p : Datastuff.getInstance().participants.values()) {
                if (p.getDailyKills() == null) {
                    p.setDailyKills(new HashMap<>());
                }
                Member m = Datastuff.getInstance().hermitblr.getMemberById(p.getParticipantId());
                if (m != null) {
                    if (!p.getLastKnownNickname().equals(m.getEffectiveName())) {
                        p.setLastKnownNickname(m.getEffectiveName());
                    }
                    for (int i = 0; i <= Datastuff.getInstance().settings.getLives(); i++) {
                        Role role = Datastuff.getInstance().roles.get(i);
                        if (m.getRoles().contains(role) && p.getLives() != i) {
                            Datastuff.getInstance().hermitblr.removeRoleFromMember(m, role).queue();
                        } else if (p.getLives() == i && !m.getRoles().contains(role)) {
                            Datastuff.getInstance().hermitblr.addRoleToMember(m, role).queue();
                        }
                    }
                }
            }
        }

        for (Team team : Datastuff.getInstance().teams.values()) {
            Role role = Datastuff.getInstance().hermitblr.getRoleById(team.getRoleId());
            if (role != null) {
                team.setTeamName(role.getName());
            } else {
                Datastuff.getInstance().settings.getModChannel().sendMessage("Could not find the role for team " + team.getTeamName() + ", did it get removed?").queue();
            }
        }

        System.out.println(Datastuff.getInstance().dailyStats.toString());
        System.out.println("Successfully started bot!");
        if (hewwo) {
            Datastuff.getInstance().settings.getHewwoChannel().sendMessage("HEWWO [REDACTED] TIME TO DIE! :D").queue();
        }

    }

    private static void resetDeflectTimer(Attack a, long diff) {
        if (diff > 0) {
            if (a.getTask() != null) {
                a.getTask().cancel();
            }
            a.setTask(new DemiseTimerTask(a) {
                public void run() {
                    a.sendAttackSuccess(a);
                }
            });
            a.attackHandle = Datastuff.SCHEDULER.schedule(a.getTask(), diff, TimeUnit.MILLISECONDS);
        } else {
            a.sendAttackSuccess(a);
        }
    }

    private static void addHermitblrAdmins(Guild hermitblr) {
        if (hermitblr != null) {
            Datastuff.getInstance().settings.addAdminRole(hermitblr.getRolesByName(Datastuff.HOST, false).get(0));
        }
    }

    private static void updateRoles() {
        Datastuff.getInstance().roles = new ArrayList<>();
        Datastuff.getInstance().roles.add(Datastuff.getInstance().fps.getRolesByName("Dead", false).get(0));
        for (int i = 1; i <= Datastuff.getInstance().settings.getLives(); i++) {
            String role = i + " lives";
            if (i == 1) {
                role = "1 life";
            }
            Datastuff.getInstance().roles.add(Datastuff.getInstance().fps.getRolesByName(role, false).get(0));
        }
        Datastuff.getInstance().roles.add(Datastuff.getInstance().fps.getRolesByName("The Brave",
                true).get(0));
        Datastuff.getInstance().toFile();
    }

    private static void updateRolesHermitblr() throws RoleNotFoundException {
        Datastuff.getInstance().roles = new ArrayList<>();
        Role temp;
        try {
            temp = Datastuff.getInstance().hermitblr.getRolesByName("Dead", false).get(0);
        } catch (IndexOutOfBoundsException e) {
            throw new RoleNotFoundException("Could not find role 'Dead'. Did it get removed or renamed?");
        }
        Datastuff.getInstance().roles.add(temp);
        for (int i = 1; i <= Datastuff.getInstance().settings.getLives(); i++) {
            String role = i + " lives";
            if (i == 1) {
                role = "1 life";
            }
            try {
                temp = Datastuff.getInstance().hermitblr.getRolesByName(role, false).get(0);
            } catch (IndexOutOfBoundsException e) {
                throw new RoleNotFoundException("Could not find role '" + role + "'. Did it get removed or renamed?");
            }
            Datastuff.getInstance().roles.add(temp);
        }
        try {
            temp = Datastuff.getInstance().hermitblr.getRolesByName("The Brave", true).get(0);
        } catch (IndexOutOfBoundsException e) {
            throw new RoleNotFoundException("Could not find role 'The Brave'. Did it get removed or renamed?");
        }
        Datastuff.getInstance().roles.add(temp);
        Datastuff.getInstance().toFile();
    }

    private static List<LocalDate> getDatesBetween(
            LocalDateTime startDate, LocalDateTime endDate) {

        long numOfDaysBetween = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate()) + 1;
        return IntStream.iterate(0, i -> i + 1)
                .limit(numOfDaysBetween)
                .mapToObj(i -> startDate.toLocalDate().plusDays(i))
                .collect(Collectors.toList());
    }

    private MessageEmbed embedWrapper(String message, String title, String url) {
        EmbedBuilder eb = new EmbedBuilder();
        eb.setAuthor("Solimar", url, "https://cdn.discordapp" +
                ".com/attachments/701715560810938420/884192345829036082/fluid_pfp.png");
        eb.setColor(Color.GREEN);
        eb.setTitle(title);
        eb.setDescription(message);
        return eb.build();
    }

    @Override
    public void onSlashCommandInteraction(@NonNull SlashCommandInteractionEvent event) {
        System.out.println("[" + LocalDateTime.now(ZoneOffset.UTC) + "] - " + event.getUser().getName() + " in " + event.getChannel().getName() +
                ": " + event.getFullCommandName() + " " + event.getOptions());
        event.deferReply().queue();
        if (event.getName().equals("ping")) {
            long time = System.currentTimeMillis();
            event.getHook().editOriginal("Pong!")
                    .flatMap(v ->
                            event.getHook().editOriginalFormat("Pong: %d ms", System.currentTimeMillis() - time) //
                    ).queue();
        } else if (event.getName().equals("credits")) {
            String embedText = "This bot was made by Solimar <@!230421956657283082>. They " +
                    "have a Ko-Fi, which can be found [here](https://ko-fi.com/fluidquartz).";
            String embedTitle = "Credits";
            String url = "https://ko-fi.com/fluidquartz";
            event.getHook().editOriginalEmbeds(embedWrapper(embedText, embedTitle, url)).queue();
        } else if (event.getName().equals("help")) {
            Guild guild = event.getGuild();
            boolean dms = guild == null;
            EmbedBuilder eb = new EmbedBuilder();
            eb.setAuthor("Solimar", Datastuff.RICK, "https://cdn.discordapp" +
                    ".com/attachments/701715560810938420/884192345829036082/fluid_pfp.png");
            eb.setColor(Color.GREEN);
            eb.setTitle("Here to Help");
            eb.setDescription(HelpText.HEADER);
            eb.setFooter(HelpText.FOOTER);
            TreeMap<String, CommandHelp> sortedHelp = new TreeMap<>(Datastuff.getInstance().helpText);
            if (event.getOptions().size() == 0) {
                StringBuilder general = new StringBuilder();
                StringBuilder overflow = new StringBuilder();
                boolean overflowed = false;
                for (CommandHelp ch : sortedHelp.values()) {
                    if (ch.getCategory().equals(CommandCategory.GENERAL)) {
                        if (general.length() < 900) {
                            general.append(ch.getShortDescription());
                        } else {
                            overflowed = true;
                            overflow.append(ch.getShortDescription());
                        }
                    }
                }
                eb.addField("General commands", general.toString(), false);
                if (overflowed) {
                    eb.addField("", overflow.toString(), false);
                }
                StringBuilder player = new StringBuilder();
                overflow = new StringBuilder();
                overflowed = false;
                for (CommandHelp ch : sortedHelp.values()) {
                    if (ch.getCategory().equals(CommandCategory.PLAYER)) {
                        if (player.length() < 900) {
                            player.append(ch.getShortDescription());
                        } else {
                            overflowed = true;
                            overflow.append(ch.getShortDescription());
                        }
                    }
                }
                eb.addField("Player commands", player.toString(), false);
                if (overflowed) {
                    eb.addField("", overflow.toString(), false);
                }
                StringBuilder mod = new StringBuilder();
                overflow = new StringBuilder();
                overflowed = false;
                for (CommandHelp ch : sortedHelp.values()) {
                    if (ch.getCategory().equals(CommandCategory.MOD) && !ch.getClass().equals(SubCommandHelp.class)) {
                        if (mod.length() < 900) {
                            mod.append(ch.getShortDescription());
                        } else {
                            overflowed = true;
                            overflow.append(ch.getShortDescription());
                        }
                    }
                }
                eb.addField("Mod-only commands", mod.toString(), false);
                if (overflowed) {
                    eb.addField("", overflow.toString(), false);
                }
                eb.addField("More help", HelpText.MORE_HELP, false);
            } else {
                String findMe = event.getOptions().get(0).getAsString();
                findMe = findMe.toLowerCase();
                CommandHelp ch = sortedHelp.get(findMe);
                if (ch == null) {
                    eb.setDescription("Could not find command " + findMe + ". Please check your spelling and try " +
                            "again.");
                } else {
                    eb.setAuthor(null);
                    eb.setTitle(ch.getUsage());
                    eb.setDescription(ch.getLongDescription());
                    if (ch.isHasSubCommand()) {
                        StringBuilder subs = new StringBuilder();
                        StringBuilder overflow = new StringBuilder();
                        for (CommandHelp temp : sortedHelp.values()) {
                            if (temp.getClass().equals(SubCommandHelp.class) && ((SubCommandHelp) temp).getTopCommand().equals(ch)) {
                                if (subs.length() < 850) {
                                    subs.append(temp.getShortDescription());
                                } else {
                                    overflow.append(temp.getShortDescription());
                                }
                            }
                        }
                        eb.addField("Subcommands", subs.toString(), false);
                        eb.addField("", overflow.toString(), false);
                    }
                }

            }
            if (dms) {
                event.getHook().editOriginalEmbeds(eb.build()).queue();
            } else {
                event.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessageEmbeds(eb.build())).queue();
                event.getHook().editOriginal("Sending help to your DM's.").queue();
            }
        } else if (event.getName().equals("bug")) {
            String bugtext = event.getOptions().get(0).getAsString();
            if (Datastuff.getInstance().settings.getDevChannel() != null) {
                Datastuff.getInstance().settings.getDevChannel().sendMessage("The following bug was reported by *" + event.getUser().getName() + "*: " + bugtext).queue();
            } else {
                PrivateChannel channel = null;
                User sol = event.getJDA().getUserById(Datastuff.SOL);
                if (sol != null) {
                    channel = sol.openPrivateChannel().complete();
                }
                if (channel == null) {
                    sendEventReply(event, "I could not find a dev to send your bugreport to. Sorry.");
                    return;
                }

                sendChannelMessage(channel, "The following bug was reported by *" + event.getUser().getName() +
                        "*: \n" + bugtext + ".\n Also, go set a devchannel you numbnut.");
            }
            sendEventReply(event, "Successfully sent the following bugreport along with your name straight into the dev " +
                    "channel:\n" + bugtext);
        }  else if (event.getName().equals("feature")) {
            String featureText = event.getOptions().get(0).getAsString();
            if (Datastuff.getInstance().settings.getDevChannel() != null) {
                Datastuff.getInstance().settings.getDevChannel().sendMessage("The following feature was requested by *" + event.getUser().getName() + "*: " + featureText).queue();
            } else {
                PrivateChannel channel = null;
                User sol = event.getJDA().getUserById(Datastuff.SOL);
                if (sol != null) {
                    channel = sol.openPrivateChannel().complete();
                }
                if (channel == null) {
                    sendEventReply(event, "I could not find a dev to send your feature request to. Sorry.");
                    return;
                }

                sendChannelMessage(channel, "The following feature was requested by *" + event.getUser().getName() +
                        "*: \n" + featureText + ".\n Also, go set a devchannel you numbnut.");
            }
            sendEventReply(event, "Successfully sent the following feature request along with your name straight into the dev " +
                    "channel:\n" + featureText);
                
        } else if (Datastuff.getInstance().guildCommands.containsKey(event.getCommandIdLong())) {
            Guild guild = event.getGuild();
            if (guild == null) {
                event.getHook().editOriginal("Something went seriously wrong. Yo, Solimar, get your ass over here and fix it!").queue();
                return;
            }
            Member member = event.getMember();
            if (member == null) {
                System.err.println("Warning! Someone tried to call Demise commands without being a member.");
                event.getHook().editOriginal("Something went wrong. Please try again later.").queue();
                return;
            } else if (member.getIdLong() == Datastuff.SAEGA) {
                int chance = Datastuff.getInstance().random.nextInt(100);
                if (chance < 5) {
                    event.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage("I'd like to " +
                            "interrupt your Demise experience by letting you know that ***THIS" +
                            " BOT WAS SPONSORED BY RAID SHADOW LEGENDS!!!!1!!***")).queue();
                }
            }
            if (event.getName().equals("join")) {
                if (Datastuff.getInstance().settings.isDemiseActive()) {
                    event.getHook().editOriginal("You cannot join Demise because it has already started. Try asking a mod, though.").queue();
                } else if (Datastuff.getInstance().participants.containsKey(member.getIdLong())) {
                    event.getHook().editOriginal("You are already playing Demise, go and attack someone.").queue();
                } else if (Datastuff.getInstance().droppedParticipants.containsKey(member.getIdLong())) {
                    Participant participant = rejoin(member, event.getGuild());
                    event.getHook().editOriginal("Welcome back, " + (participant.getLives() == 0 ? "Coldblood! Get ready to kill some " +
                            "more!" : "Warmblood! You have " + participant.getLives() + " lives remaining!")).queue();
                } else {
                    Datastuff.getInstance().participants.put(member.getIdLong(),
                            new Participant(member));
                    event.getHook().editOriginal("Welcome, Warmblood! You have " + Datastuff.getInstance().settings.getLives() + " lives remaining.").queue();
                    Datastuff.getInstance().toFile();
                }
            } else if (event.getName().equals("forcejoin")) {
                if (Datastuff.getInstance().settings.hasNoAdminPermission(event.getMember().getRoles())) {
                    warnAdmins(event);
                } else {
                    Member volunteer = event.getOptions().get(0).getAsMember();
                    if (volunteer == null) {
                        event.getHook().editOriginal("This is not a valid target for this command").queue();
                        return;
                    }
                    if (Datastuff.getInstance().participants.containsKey(volunteer.getIdLong())) {
                        event.getHook().editOriginal(volunteer.getEffectiveName() + " is already playing Demise").queue();
                    } else if (Datastuff.getInstance().droppedParticipants.containsKey(volunteer.getIdLong())) {
                        Participant participant = rejoin(volunteer, event.getGuild());
                        event.getHook().editOriginal("Back sooner than expected, aren't ya " + volunteer.getAsMention() + (participant.getLives() == 0 ? "? Get " +
                                "ready to kill some more!" : "? You have " + participant.getLives() + " lives " +
                                "remaining!")).queue();
                        Datastuff.getInstance().toFile();
                    } else {
                        Participant participant = new Participant(volunteer);
                        Datastuff.getInstance().participants.put(volunteer.getIdLong(), participant);
                        updateLives(event, participant.getLives(), participant);
                        event.getHook().editOriginal("Warmblood " + volunteer.getAsMention() + " has completely voluntarily joined " +
                                "Demise! They have " + Datastuff.getInstance().settings.getLives() +
                                " lives remaining.").queue();
                        Datastuff.getInstance().toFile();
                    }
                }

            } else if (event.getName().equals("leave")) {
                if (Datastuff.getInstance().participants.containsKey(member.getIdLong())) {
                    removeParticipant(event, member);
                    event.getHook().editOriginal("It's sad to see you go, Warmblood.").queue();
                    Datastuff.getInstance().toFile();
                } else {
                    event.getHook().editOriginal("You can't leave something you didn't join.").queue();
                }
            } else if (event.getName().equals("forceleave")) {
                Member volunteer = event.getOptions().get(0).getAsMember();
                if (volunteer == null) {
                    event.getHook().editOriginal("This is not a valid target for this command").queue();
                    return;
                }
                if (Datastuff.getInstance().participants.containsKey(volunteer.getIdLong())) {
                    removeParticipant(event, volunteer);
                    event.getHook().editOriginal("See ya, " + volunteer.getAsMention() + "!").queue();
                    Datastuff.getInstance().toFile();
                } else {
                    event.getHook().editOriginal("This target can't be forced to leave because they didn't join.").queue();
                }
            } else if (event.getName().equals("attack")) {
                if (!Datastuff.getInstance().settings.isDemiseActive()) {
                    event.getHook().editOriginal("Hold your horses, pal. Demise either hasn't started yet or is over.").queue();
                    return;
                }
                Member target;
                Member attacker;
                boolean autohit;
                if (event.getOptionsByName("target").size() > 0) {
                    target = event.getOptionsByName("target").get(0).getAsMember();
                } else {
                    event.getHook().editOriginal("Uh-oh, you didn't fill in who attacked who... Try again please!").queue();
                    return;
                }
                if (event.getOptionsByName("attacker").size() > 0) {
                    attacker = event.getOptionsByName("attacker").get(0).getAsMember();
                } else {
                    attacker = member;
                }
                if (event.getOptionsByName("autohit").size() > 0) {
                    if (Datastuff.getInstance().settings.hasNoAdminPermission(event.getMember().getRoles())) {
                        warnAdmins(event);
                        return;
                    }
                    autohit = event.getOptionsByName("autohit").get(0).getAsBoolean();
                } else {
                    autohit = false;
                }
                if (attacker == null) {
                    event.getHook().editOriginal("You didn't fill in the attacker correctly. Please try again.").queue();
                    return;
                } else if (target == null) {
                    event.getHook().editOriginal("You didn't fill in the target correctly. Please try again.").queue();
                    return;
                } else if (!Datastuff.getInstance().participants.containsKey(attacker.getIdLong())) {
                    event.getHook().editOriginal("You can't participate in Demise without joining. Please use /join to do so.").queue();
                    return;
                } else if (!Datastuff.getInstance().participants.containsKey(target.getIdLong())) {
                    event.getHook().editOriginal("Your target isn't participating in Demise. Try a different target.").queue();
                    return;
                } else if (findInAttacks(target, attacker)) {
                    if (attacker.equals(member)) {
                        event.getHook().editOriginal("You can't attack this target, because you already have an outstanding attack against" +
                                " them.").queue();
                    } else {
                        event.getHook().editOriginal(attacker.getEffectiveName() + " can't attack this target, because they already have an" +
                                " outstanding attack against them.").queue();
                    }
                    return;
                } else if (Datastuff.getInstance().settings.isAttack() && Datastuff.getInstance().participants.get(attacker.getIdLong()).getDailyAttackCount() >= Datastuff.getInstance().settings.getDailyAttacks()) {
                    event.getHook().editOriginal("You don't have attacks left today. Try again later.").queue();
                    return;
                } else if (Datastuff.getInstance().participants.get(target.getIdLong()).isDead()) {
                    Datastuff.getInstance().pastAttacks.add(new Attack(target, attacker, event.getChannel(),
                            guild));
                    if (Datastuff.getInstance().settings.isAttack()) {
                        Datastuff.getInstance().participants.get(attacker.getIdLong()).increaseDailyAttackCount();
                    }
                    if (target.getIdLong() == Datastuff.SPHOR) {
                        Datastuff.getInstance().participants.get(attacker.getIdLong()).increaseAttackCount();
                        Datastuff.getInstance().participants.get(attacker.getIdLong()).addSuccessfulAttack(target.getIdLong());
                        event.getHook().editOriginal("YES PLEASE CONTINUE KILLING SPHOR DEADER! \n\n" + attacker.getAsMention() +
                                " does the world as a whole a service and continues stabbing " + target.getAsMention() +
                                "'s lifeless corpse :D").queue();
                        Datastuff.getInstance().dailyStats.increaseAttacks(Datastuff.getInstance().participants.get(attacker.getIdLong()));
                        Datastuff.getInstance().toFile();
                        return;
                    } else {
                        Datastuff.getInstance().participants.get(attacker.getIdLong()).increaseAttackCount();
                        Datastuff.getInstance().participants.get(attacker.getIdLong()).addSuccessfulAttack(target.getIdLong());
                        event.getHook().editOriginal("For some reason, " + attacker.getAsMention() + " continues stabbing " + target.getAsMention() + "'s lifeless corpse...").queue();
                        Datastuff.getInstance().dailyStats.increaseAttacks(Datastuff.getInstance().participants.get(attacker.getIdLong()));
                        Datastuff.getInstance().toFile();
                        return;
                    }
                } else if (Datastuff.getInstance().participants.get(attacker.getIdLong()).getKills().get(target.getIdLong()) != null
                        && Datastuff.getInstance().participants.get(attacker.getIdLong()).getKills().get(target.getIdLong()) == Datastuff.getInstance().settings.getMaxSuccessfulAttacks()) {
                    event.getHook().editOriginal("You have already taken the maximal amount of lives from this target. Try " +
                            "attacking someone else.").queue();
                    return;
                } else if (Datastuff.getInstance().participants.get(attacker.getIdLong()).getDailyKills().get(target.getIdLong()) != null
                        && Datastuff.getInstance().participants.get(attacker.getIdLong()).getDailyKills().get(target.getIdLong()) == Datastuff.getInstance().settings.getDailyKills()) {
                    event.getHook().editOriginal("You have already taken the maximal amount of lives from this target today. Try " +
                            "attacking someone else.").queue();
                    return;
                }
                Datastuff.getInstance().participants.get(attacker.getIdLong()).increaseAttackCount();
                if (Datastuff.getInstance().settings.isAttack()) {
                    Datastuff.getInstance().participants.get(attacker.getIdLong()).increaseDailyAttackCount();
                }
                if (Datastuff.getInstance().settings.isDeflect() && !autohit) {
                    Datastuff.getInstance().attacks.add(new Attack(target, attacker, guild, event.getChannel()));
                    event.getHook().editOriginal(attacker.getAsMention() + " placed an attack on " + target.getAsMention() + "!").queue();
                    Datastuff.getInstance().dailyStats.increaseAttacks(Datastuff.getInstance().participants.get(attacker.getIdLong()));
                } else {
                    Attack a = new Attack(target, attacker, event.getChannel(), guild);
                    a.setTookLife(true);
                    Datastuff.getInstance().pastAttacks.add(a);
                    guild.removeRoleFromMember(target,
                            Datastuff.getInstance().roles.get(Datastuff.getInstance().participants.get(target.getIdLong()).getLives())).queue();
                    Datastuff.getInstance().participants.get(target.getIdLong()).decreaseLives();
                    guild.addRoleToMember(target,
                            Datastuff.getInstance().roles.get(Datastuff.getInstance().participants.get(target.getIdLong()).getLives())).queue();
                    Datastuff.getInstance().participants.get(attacker.getIdLong()).increaseKillCount();
                    Datastuff.getInstance().participants.get(attacker.getIdLong()).addSuccessfulAttack(target.getIdLong());
                    Datastuff.getInstance().dailyStats.increaseAttacks(Datastuff.getInstance().participants.get(attacker.getIdLong()));
                    Datastuff.getInstance().dailyStats.increaseLivesLost();
                    event.getHook().editOriginal(attacker.getAsMention() + " placed an attack on " + target.getAsMention() + "! " + target.getAsMention() + " can't deflect, and lost a life! They're now at " + Datastuff.getInstance().participants.get(target.getIdLong()).getLives() + " lives!").queue();
                    Participant p = Datastuff.getInstance().participants.get(target.getIdLong());
                    p.setLastKnownNickname(target.getEffectiveName());
                }
                Datastuff.getInstance().toFile();
            } else if (event.getName().equals("massattack")) {
                if (!Datastuff.getInstance().settings.isDemiseActive()) {
                    event.getHook().editOriginal("Hold your horses, pal. Demise either hasn't started yet or is over.").queue();
                    return;
                }
                Member attacker = member;
                if (!Datastuff.getInstance().participants.containsKey(attacker.getIdLong())) {
                    event.getHook().editOriginal("You can't participate in Demise without joining. Please use /join to do so.").queue();
                    return;
                }
                Bag<Member> mapping = event.getOption("targets").getMentions().getMembersBag();
                if (mapping == null || mapping.size() == 0) {
                    event.getHook().editOriginal("Please supply targets and try again.").queue();
                    return;
                }
                if (Datastuff.getInstance().settings.isAttack() && Datastuff.getInstance().participants.get(attacker.getIdLong()).getDailyAttackCount() + mapping.size() > Datastuff.getInstance().settings.getDailyAttacks()) {
                    event.getHook().editOriginal("You don't have enough attacks left today. Try again later, or make a smaller mass attack.").queue();
                    return;
                } 
                int success = 0;
                int fail = 0;
                for (Member s : mapping) {
                    Long id = s.getIdLong();
                    Member target = guild.getMemberById(id);
                    if (target == null) {
                        event.getChannel().sendMessage(s.getAsMention() + " is not in the server.").queue();
                        fail++;
                        continue;
                    } else if (!Datastuff.getInstance().participants.containsKey(id)) {
                        event.getChannel().sendMessage(s.getAsMention() + " is not a Demise participant.").queue();
                        fail++;
                        continue;
                    }

                    if (findInAttacks(target, attacker)) {
                        event.getChannel().sendMessage("You can't attack " + target.getEffectiveName() + ", because you already have an outstanding attack against" +
                                " them.").queue();
                        fail++;
                        continue;
                    }
                    if (Datastuff.getInstance().participants.get(target.getIdLong()).isDead()) {
                        Datastuff.getInstance().pastAttacks.add(new Attack(target, attacker, event.getChannel(),
                                guild));
                        if (Datastuff.getInstance().settings.isAttack()) {
                            Datastuff.getInstance().participants.get(attacker.getIdLong()).increaseDailyAttackCount();
                        }
                        if (target.getIdLong() == Datastuff.SPHOR) {
                            Datastuff.getInstance().participants.get(attacker.getIdLong()).increaseAttackCount();
                            Datastuff.getInstance().participants.get(attacker.getIdLong()).addSuccessfulAttack(target.getIdLong());
                            event.getChannel().sendMessage("YES PLEASE CONTINUE KILLING SPHOR DEADER! \n\n" + attacker.getAsMention() +
                                    " does the world as a whole a service and continues stabbing " + target.getAsMention() +
                                    "'s lifeless corpse :D").queue();
                            Datastuff.getInstance().dailyStats.increaseAttacks(Datastuff.getInstance().participants.get(attacker.getIdLong()));
                            success++;
                            continue;
                        } else {
                            Datastuff.getInstance().participants.get(attacker.getIdLong()).increaseAttackCount();
                            Datastuff.getInstance().participants.get(attacker.getIdLong()).addSuccessfulAttack(target.getIdLong());
                            event.getChannel().sendMessage("For some reason, " + attacker.getAsMention() + " continues stabbing " + target.getAsMention() + "'s lifeless corpse...").queue();
                            Datastuff.getInstance().dailyStats.increaseAttacks(Datastuff.getInstance().participants.get(attacker.getIdLong()));
                            success++;
                            continue;
                        }
                    } else if (Datastuff.getInstance().participants.get(attacker.getIdLong()).getKills().get(target.getIdLong()) != null
                            && Datastuff.getInstance().participants.get(attacker.getIdLong()).getKills().get(target.getIdLong()) == Datastuff.getInstance().settings.getMaxSuccessfulAttacks()) {
                        event.getChannel().sendMessage("You have already taken the maximal amount of lives from this target. Try " +
                                "attacking someone else.").queue();
                        fail++;
                        continue;
                    } else if (Datastuff.getInstance().participants.get(attacker.getIdLong()).getDailyKills().get(target.getIdLong()) != null
                            && Datastuff.getInstance().participants.get(attacker.getIdLong()).getDailyKills().get(target.getIdLong()) == Datastuff.getInstance().settings.getDailyKills()) {
                        event.getChannel().sendMessage("You have already taken the maximal amount of lives from this target today. Try " +
                                "attacking someone else.").queue();
                        fail++;
                        continue;
                    }
                    Datastuff.getInstance().participants.get(attacker.getIdLong()).increaseAttackCount();
                    if (Datastuff.getInstance().settings.isAttack()) {
                        Datastuff.getInstance().participants.get(attacker.getIdLong()).increaseDailyAttackCount();
                    }
                    if (Datastuff.getInstance().settings.isDeflect()) {
                        Datastuff.getInstance().attacks.add(new Attack(target, attacker, guild, event.getChannel()));
                        event.getChannel().sendMessage(attacker.getAsMention() + " placed an attack on " + target.getAsMention() + "!").queue();
                        Datastuff.getInstance().dailyStats.increaseAttacks(Datastuff.getInstance().participants.get(attacker.getIdLong()));
                        success++;
                    } else {
                        Attack a = new Attack(target, attacker, event.getChannel(), guild);
                        a.setTookLife(true);
                        Datastuff.getInstance().pastAttacks.add(a);
                        guild.removeRoleFromMember(target,
                                Datastuff.getInstance().roles.get(Datastuff.getInstance().participants.get(target.getIdLong()).getLives())).queue();
                        Datastuff.getInstance().participants.get(target.getIdLong()).decreaseLives();
                        guild.addRoleToMember(target,
                                Datastuff.getInstance().roles.get(Datastuff.getInstance().participants.get(target.getIdLong()).getLives())).queue();
                        Datastuff.getInstance().participants.get(attacker.getIdLong()).increaseKillCount();
                        Datastuff.getInstance().participants.get(attacker.getIdLong()).addSuccessfulAttack(target.getIdLong());
                        Datastuff.getInstance().dailyStats.increaseAttacks(Datastuff.getInstance().participants.get(attacker.getIdLong()));
                        Datastuff.getInstance().dailyStats.increaseLivesLost();
                        event.getChannel().sendMessage(attacker.getAsMention() + " placed an attack on " + target.getAsMention() + "! " + target.getAsMention() + " can't deflect, and lost a life! They're now at " + Datastuff.getInstance().participants.get(target.getIdLong()).getLives() + " lives!").queue();
                        Participant part = Datastuff.getInstance().participants.get(target.getIdLong());
                        part.setLastKnownNickname(target.getEffectiveName());
                        success++;
                    }
                }
                Datastuff.getInstance().toFile();
                event.getHook().editOriginal("Successfully placed attacks on " + success + " participants. Failed to attack " + fail +
                            " participants.").queue();
                return;
            } else if (event.getName().equals("attackcheck")) {
                if (!Datastuff.getInstance().settings.isDemiseActive()) {
                    event.getHook().editOriginal("You can't attack your target because Demise is currently not underway.").queue();
                    return;
                }
                Member target = event.getOptions().get(0).getAsMember();
                if (target == null) {
                    event.getHook().editOriginal("You didn't fill in the target correctly. Please try again.").queue();
                    return;
                } else if (!Datastuff.getInstance().participants.containsKey(member.getIdLong())) {
                    event.getHook().editOriginal("You can't attack this target because you are not participating in Demise. Use /join " +
                            "to participate.").queue();
                    return;
                } else if (!Datastuff.getInstance().participants.containsKey(target.getIdLong())) {
                    event.getHook().editOriginal("Your target isn't participating in Demise. Try a different target.").queue();
                    return;
                } else if (findInAttacks(target, member)) {
                    event.getHook().editOriginal("You can't attack this target, because you already have an outstanding attack against" +
                            " them.").queue();
                    return;
                } else if (Datastuff.getInstance().participants.get(member.getIdLong()).getKills().get(target.getIdLong()) != null
                        && Datastuff.getInstance().participants.get(member.getIdLong()).getKills().get(target.getIdLong()) == Datastuff.getInstance().settings.getMaxSuccessfulAttacks()) {
                    event.getHook().editOriginal("You have already taken the maximal amount of lives from this target. Try " +
                            "attacking someone else.").queue();
                    return;
                } else if (Datastuff.getInstance().participants.get(member.getIdLong()).getDailyKills().get(target.getIdLong()) != null
                        && Datastuff.getInstance().participants.get(member.getIdLong()).getDailyKills().get(target.getIdLong()) == Datastuff.getInstance().settings.getDailyKills()) {
                    event.getHook().editOriginal("You have already taken the maximal amount of lives from this target today. Try " +
                            "attacking someone else.").queue();
                    return;
                } else if (Datastuff.getInstance().participants.get(target.getIdLong()).isDead()) {
                    if (target.getIdLong() == Datastuff.SPHOR) {
                        event.getHook().editOriginal("YES PLEASE CONTINUE KILLING SPHOR DEADER! You'd be doing the world a service if " +
                                "you stabbed them some more.").queue();
                    } else {
                        event.getHook().editOriginal("Attacking your target now would mean stabbing a lifeless corpse, but you do you...").queue();

                    }
                    return;
                } else if (Datastuff.getInstance().settings.isAttack() && Datastuff.getInstance().participants.get(member.getIdLong()).getDailyAttackCount() >= Datastuff.getInstance().settings.getDailyAttacks()) {
                    event.getHook().editOriginal("You can't attack this target, because you have no attacks left today.").queue();
                } else if (Datastuff.getInstance().settings.isDeflect()) {
                    event.getHook().editOriginal("Yes! You can stab your target, but they might go and deflect...").queue();
                    return;
                } else {
                    event.getHook().editOriginal("Yes! You can stab your target, and they can't do anything to stop you.").queue();
                    return;
                }
            } else if (event.getName().equals("deflect")) {
                if (!Datastuff.getInstance().settings.isDemiseActive()) {
                    event.getHook().editOriginal("Hold your horses, pal. Demise either hasn't started yet or is over.").queue();
                    return;
                }
                if (Datastuff.getInstance().settings.isDeflect()) {
                    Member attacker;
                    Member defendee;
                    Member defender;
                    boolean isSelfdefense;
                    boolean isProxy = false;
                    if (event.getOptionsByName("attacker").size() > 0) {
                        attacker = event.getOptionsByName("attacker").get(0).getAsMember();
                    } else {
                        event.getHook().editOriginal("Uh-oh, you didn't fill in who attacked who... Try again please!").queue();
                        return;
                    }
                    if (attacker == null) {
                        event.getHook().editOriginal("You didn't fill in the attacker correctly. Please try again.").queue();
                        return;
                    }

                    if (event.getOptionsByName("proxy").size() > 0) {
                        if (Datastuff.getInstance().settings.hasNoAdminPermission(event.getMember().getRoles())) {
                            warnAdmins(event);
                            return;
                        }
                        defender = event.getOptionsByName("proxy").get(0).getAsMember();
                        isProxy = true;
                    } else {
                        defender = member;
                    }
                    if (defender == null) {
                        event.getHook().editOriginal("You didn't fill in the deflecter correctly. Please try again.").queue();
                        return;
                    }
                    if (event.getOptionsByName("defendee").size() > 0) {
                        defendee = event.getOptionsByName("defendee").get(0).getAsMember();
                    } else {
                        defendee = defender;
                    }
                    if (defendee == null) {
                        event.getHook().editOriginal("You didn't fill in the defendee correctly. Please try again.").queue();
                        return;
                    }
                    isSelfdefense = defendee.equals(defender);

                    if (!Datastuff.getInstance().participants.containsKey(defendee.getIdLong()) && !Datastuff.getInstance().droppedParticipants.containsKey(defendee.getIdLong()) && !isSelfdefense) {
                        event.getHook().editOriginal((isProxy ? "Proxied: " : "") + "The person you're trying to deflect for is not a Demise participant.").queue();
                        return;
                    } else if (!Datastuff.getInstance().participants.containsKey(defender.getIdLong())) {
                        event.getHook().editOriginal((isProxy ? "Proxied: " : "") + "You cannot deflect, because you are not a Demise participant.").queue();
                        return;
                    } else if (Datastuff.getInstance().participants.get(defender.getIdLong()).getLives() <= 0 && !isProxy) {
                        event.getHook().editOriginal("The dead don't help the living. You can't deflect.").queue();
                        return;
                    } else if (Datastuff.getInstance().participants.get(defender.getIdLong()).getDailyDeflectCount() >= Datastuff.getInstance().settings.getDailyDeflects()) {
                        event.getHook().editOriginal((isProxy ? "Proxied: " : "") + "You don't have deflects left today. Try again tomorrow.").queue();
                        return;
                    } else if (!isSelfdefense && !teamcheck(defender, defendee)) {
                        event.getHook().editOriginal((isProxy ? "Proxied: " : "") + "You cannot deflect for " + defendee.getEffectiveName() + " because you don't " +
                                "share a team with them.").queue();
                        return;
                    }
                    Participant def = Datastuff.getInstance().participants.get(defender.getIdLong());
                    boolean attackerFound = false;
                    boolean targetFound = false;
                    boolean comboFound = false;
                    Attack attack = null;
                    for (Attack a : Datastuff.getInstance().attacks) {
                        if (a.getAttacker() == attacker && a.getTarget() == defendee) {
                            comboFound = true;
                            attack = a;
                            break;
                        } else if (a.getAttacker() == attacker) {
                            attackerFound = true;
                        } else if (a.getTarget() == defendee) {
                            targetFound = true;
                        }
                    }
                    if (comboFound) {
                        attack.getAttackHandle().cancel(true);
                        Datastuff.getInstance().pastAttacks.add(attack);
                        Datastuff.getInstance().attacks.remove(attack);
                        Datastuff.getInstance().pastDeflects.add(new Deflect(attack,
                                Datastuff.getInstance().participants.get(defender.getIdLong())));
                        if (isSelfdefense) {
                            event.getHook().editOriginal((isProxy ? "Proxied: " : "") + defender.getAsMention() + " successfully deflected against " + attacker.getAsMention() +
                                    "'s attack!").queue();
                        } else {
                            event.getHook().editOriginal((isProxy ? "Proxied: " : "") + defender.getAsMention() + " successfully deflected " + attacker.getAsMention() + "'s " +
                                    "attack on " + defendee.getAsMention() + "!").queue();
                        }
                        Datastuff.getInstance().dailyStats.increaseDeflects(Datastuff.getInstance().participants.get(defendee.getIdLong()));
                        def.increaseDailyDeflectCount();
                        def.increaseDeflectCount();
                        Datastuff.getInstance().toFile();
                        return;
                    }
                    if (attackerFound && targetFound) {
                        event.getHook().editOriginal(attacker.getEffectiveName() + " doesn't have open attacks against " + defendee.getEffectiveName() + ". Also, " + defendee.getEffectiveName() + " needs to be defended against other people than " + defendee.getEffectiveName() + ".").queue();
                    } else if (attackerFound) {
                        event.getHook().editOriginal(attacker.getEffectiveName() + " doesn't have open attacks against " + defendee.getEffectiveName() + ". Check `/openattacks <participant> to see who does.").queue();
                    } else if (targetFound) {
                        event.getHook().editOriginal(defendee.getEffectiveName() + " needs to be defended against other people than " + attacker.getEffectiveName() + ". Check `/openattacks <participant> to see who.").queue();
                    } else {
                        if (isSelfdefense) {
                            event.getHook().editOriginal("Neither you nor " + attacker.getEffectiveName() + " are " +
                                    "currently involved in open attacks.").queue();
                        } else {
                            event.getHook().editOriginal("Neither " + defendee.getEffectiveName() + " nor " + attacker.getEffectiveName() + " are " +
                                    "currently involved in open attacks.").queue();
                        }
                    }
                } else {
                    event.getHook().editOriginal("Deflects have been disabled, no god can save you now.").queue();
                }
            } else if (event.getName().equals("massdeflect")) {
                if (!Datastuff.getInstance().settings.isDemiseActive()) {
                    event.getHook().editOriginal("Hold your horses, pal. Demise either hasn't started yet or is over.").queue();
                    return;
                }
                if (Datastuff.getInstance().settings.isDeflect()) {
                    Member defender = member;

                    if (!Datastuff.getInstance().participants.containsKey(defender.getIdLong())) {
                        event.getHook().editOriginal("You cannot deflect, because you are not a Demise participant.").queue();
                        return;
                    } else if (Datastuff.getInstance().participants.get(defender.getIdLong()).getLives() <= 0) {
                        event.getHook().editOriginal("The dead don't help the living. You can't deflect.").queue();
                        return;
                    }

                    Bag<Member> mapping = event.getOption("attackers").getMentions().getMembersBag();
                    if (mapping == null || mapping.size() == 0) {
                        event.getHook().editOriginal("Please supply attackers and try again.").queue();
                        return;
                    }
                    if (Datastuff.getInstance().participants.get(defender.getIdLong()).getDailyDeflectCount() + mapping.size() > Datastuff.getInstance().settings.getDailyDeflects()) {
                        event.getHook().editOriginal("You don't have enough deflects left today. I hope the deflect timer is long enough, or you're gonna have to choose...").queue();
                        return;
                    }
                    Participant def = Datastuff.getInstance().participants.get(defender.getIdLong());
                    int success = 0;
                    int fail = 0;
                    for (Member m : mapping) {
                        Member attacker = guild.getMemberById(m.getIdLong());
                        if (attacker == null) {
                            event.getChannel().sendMessage(m.getAsMention() + " is not in the server.").queue();
                            fail++;
                            continue;
                        } else if (!Datastuff.getInstance().participants.containsKey(m.getIdLong())) {
                            event.getChannel().sendMessage(m.getAsMention() + " is not a Demise participant.").queue();
                            fail++;
                            continue;
                        }
                        boolean attackerFound = false;
                        boolean targetFound = false;
                        boolean comboFound = false;
                        Attack attack = null;
                        for (Attack a : Datastuff.getInstance().attacks) {
                            if (a.getAttacker() == attacker && a.getTarget() == defender) {
                                comboFound = true;
                                attack = a;
                                break;
                            } else if (a.getAttacker() == attacker) {
                                attackerFound = true;
                            } else if (a.getTarget() == defender) {
                                targetFound = true;
                            }
                        }
                        if (comboFound) {
                            attack.getAttackHandle().cancel(true);
                            Datastuff.getInstance().pastAttacks.add(attack);
                            Datastuff.getInstance().attacks.remove(attack);
                            Datastuff.getInstance().pastDeflects.add(new Deflect(attack,
                                    Datastuff.getInstance().participants.get(defender.getIdLong())));
                            event.getChannel().sendMessage(defender.getAsMention() + " successfully deflected " + attacker.getAsMention() + "'s attack!").queue();
                            Datastuff.getInstance().dailyStats.increaseDeflects(Datastuff.getInstance().participants.get(defender.getIdLong()));
                            def.increaseDailyDeflectCount();
                            def.increaseDeflectCount();
                            success++;
                            continue;
                        }
                        if (attackerFound && targetFound) {
                            event.getChannel().sendMessage(attacker.getEffectiveName() + " doesn't have open attacks against you. Also, you need to be defended against other people than " + attacker.getEffectiveName() + ".").queue();
                        } else if (attackerFound) {
                            event.getChannel().sendMessage(attacker.getEffectiveName() + " doesn't have open attacks against you. Check `/openattacks <participant> to see who does.").queue();
                        } else if (targetFound) {
                            event.getChannel().sendMessage("You need to be defended against other people than " + attacker.getEffectiveName() + ". Check `/openattacks <participant> to see who.").queue();
                        } else {
                            event.getChannel().sendMessage("Neither you nor " + attacker.getEffectiveName() + " are currently involved in open attacks.").queue();
                        }
                    }
                    
                    Datastuff.getInstance().toFile();
                    event.getHook().editOriginal("Successfully deflected " + success + " attacks. Failed to deflect " + fail +
                            " attacks.").queue();
                    return;
                } else {
                    event.getHook().editOriginal("Deflects have been disabled, no god can save you now.").queue();
                }
            } else if (event.getName().equals("rules")) {
                StringBuilder sb = new StringBuilder();
                sb.append("Nicely formatted rules here: " + (Datastuff.getInstance().settings.getRulesChannel() == null ? "None set" : Datastuff.getInstance().settings.getRulesChannel().getAsMention()));
                sb.append(". Alternatively, here is a wall of text: \n");
                sb.append(Datastuff.getInstance().settings.getRules());
                sendEventReply(event, sb.toString());
            } else if (event.getName().equals("lives")) {
                OptionMapping targets = event.getOption("target");
                if (targets == null) {
                    if (Datastuff.getInstance().participants.containsKey(member.getIdLong())) {
                        Participant p = Datastuff.getInstance().participants.get(member.getIdLong());
                        p.setLastKnownNickname(member.getEffectiveName());
                        event.getHook().editOriginal("You have " + p.getLives() + (p.getLives() == 1 ? " life " : " lives ") + "left.").queue();
                    } else if (Datastuff.getInstance().droppedParticipants.containsKey(member.getIdLong())) {
                        Participant p = Datastuff.getInstance().droppedParticipants.get(member.getIdLong());
                        p.setLastKnownNickname(member.getEffectiveName());
                        event.getHook().editOriginal("When you get back to playing Demise, you will have " + p.getLives() + (p.getLives() == 1 ? " life " : " lives ") +
                                "left.").queue();
                    } else {
                        event.getHook().editOriginal("You are not a Demise participant, and as such, you have no lives.").queue();
                    }
                } else {
                    Member target = targets.getAsMember();
                    if (target == null) {
                        event.getHook().editOriginal("This is not a valid Demise participant. Please try again.").queue();
                    } else if (Datastuff.getInstance().participants.containsKey(target.getIdLong())) {
                        Participant p = Datastuff.getInstance().participants.get(target.getIdLong());
                        p.setLastKnownNickname(target.getEffectiveName());
                        event.getHook().editOriginal(p.lifeString()).queue();
                    } else if (Datastuff.getInstance().droppedParticipants.containsKey(target.getIdLong())) {
                        Participant p = Datastuff.getInstance().droppedParticipants.get(target.getIdLong());
                        p.setLastKnownNickname(target.getEffectiveName());
                        event.getHook().editOriginal("When " + p.getLastKnownNickname() + " gets back to playing Demise, they will have " + p.getLives() +
                                (p.getLives() == 1 ? " life " : " lives ") + "left.").queue();
                    } else {
                        event.getHook().editOriginal(target.getEffectiveName() + " is not a Demise participant, and as such, they have " +
                                "no lives.").queue();
                    }
                }
                Datastuff.getInstance().toFile();

            } else if (event.getName().equals("settings")) {
                if (event.getMember() == null) {
                    System.err.println("Call an exorcist! Seems like a ghost tried to call the settings...");
                    event.getHook().editOriginal("You do not have the permission to use this command.").queue();
                    return;
                }
                if (Datastuff.getInstance().settings.hasNoAdminPermission(event.getMember().getRoles())) {
                    warnAdmins(event);
                } else {
                    if (event.getSubcommandName() == null) {
                        event.getHook().editOriginal("Please add a valid subcommand.").queue();
                    } else if (event.getSubcommandName().equals("deflecttimer")) {
                        List<OptionMapping> options = event.getOptions();
                        Datastuff.getInstance().settings.setDeflectTime(Duration.parse(options.get(0).getAsString()));
                        boolean forceSet = (options.size() > 1 && options.get(1).getAsBoolean());
                        if (forceSet) {
                            event.getChannel().sendMessage("Forcibly setting deflecttimer for all outstanding attacks" +
                                    "...").queue();
                            for (int i = 0; i < Datastuff.getInstance().attacks.size(); ) {
                                Attack a = Datastuff.getInstance().attacks.get(i);
                                long diff =
                                        LocalDateTime.now(ZoneOffset.UTC).until(a.getTime().plus(Datastuff.getInstance().settings.getDeflectTime()),
                                                MILLIS);

                                resetDeflectTimer(a, diff);

                            }
                        }
                        Datastuff.getInstance().toFile();
                        event.getHook().editOriginal("Successfully set deflect timer to " + Datastuff.getInstance().settings.getDeflectTime().toMinutes() + " minute(s).").queue();
                    } else if (event.getSubcommandName().equals("dailydeflects")) {
                        int setting;
                        try {
                            setting = Integer.parseInt(event.getOptions().get(0).getAsString());
                        } catch (NumberFormatException e) {
                            event.getHook().editOriginal("Either that's not a number or it's too large. Try setting deflects to " +
                                    "something between 0 and 2147483647").queue();
                            return;
                        }
                        if (setting < 0) {
                            event.getHook().editOriginal("Please use a number larger than or equal to 0 for this setting.").queue();
                            return;
                        }
                        Datastuff.getInstance().settings.setDailyDeflects(setting);
                        Datastuff.getInstance().toFile();
                        event.getHook().editOriginal("Successfully set daily deflects to " + Datastuff.getInstance().settings.getDailyDeflects() +
                                ".").queue();
                    } else if (event.getSubcommandName().equals("lives")) {
                        int lives;
                        int currentLives = Datastuff.getInstance().settings.getLives();
                        try {
                            lives = Integer.parseInt(event.getOptions().get(0).getAsString());
                        } catch (NumberFormatException e) {
                            event.getHook().editOriginal("Either that's not a number or it's too large. Try setting lives to something" +
                                    " between 0 and 2147483647").queue();
                            return;
                        }
                        if (lives <= 0) {
                            event.getHook().editOriginal("The maximum amount of lives should be at least 1. Please try again.").queue();
                            return;
                        }
                        Datastuff.getInstance().settings.setLives(lives);
                        if (currentLives < lives) {
                            if (Datastuff.getInstance().hermitblr != null) {
                                try {
                                    updateRolesHermitblr();
                                } catch (RoleNotFoundException e) {
                                    event.getHook().editOriginal("Could not update lives due to role issues:\n" + e.getMessage()).queue();
                                    Datastuff.getInstance().settings.setLives(currentLives);
                                }
                            } else {
                                updateRoles();
                            }
                        }
                        for (Participant p : Datastuff.getInstance().participants.values()) {
                            updateLives(event, lives, p);
                        }
                        for (Participant p : Datastuff.getInstance().droppedParticipants.values()) {
                            updateLives(event, lives, p);
                        }
                        if (currentLives > lives) {
                            if (Datastuff.getInstance().hermitblr != null) {
                                try {
                                    updateRolesHermitblr();
                                } catch (RoleNotFoundException e) {
                                    event.getHook().editOriginal("Could not update lives due to role issues:\n" + e.getMessage()).queue();
                                    Datastuff.getInstance().settings.setLives(currentLives);
                                }
                            } else {
                                updateRoles();
                            }
                        }
                        Datastuff.getInstance().toFile();
                        event.getHook().editOriginal("Successfully set lives to " + Datastuff.getInstance().settings.getLives() + ".").queue();
                    } else if (event.getSubcommandName().equals("modchannel")) {
                        Datastuff.getInstance().settings.setModChannel(event.getMessageChannel());
                        event.getHook().editOriginal("Successfully set channel #" + event.getChannel().getName() + " as mod channel").queue();
                        Datastuff.getInstance().toFile();
                    } else if (event.getSubcommandName().equals("devchannel")) {
                        Datastuff.getInstance().settings.setDevChannel(event.getMessageChannel());
                        event.getHook().editOriginal("Successfully set channel #" + event.getChannel().getName() + " as dev channel").queue();
                        Datastuff.getInstance().toFile();
                    } else if (event.getSubcommandName().equals("newschannel")) {
                        Datastuff.getInstance().settings.setNewsChannel(event.getMessageChannel());
                        event.getHook().editOriginal("Successfully set channel #" + event.getChannel().getName() + " as news channel").queue();
                        Datastuff.getInstance().toFile();
                    } else if (event.getSubcommandName().equals("hewwo")) {
                        Datastuff.getInstance().settings.setHewwoChannel(event.getMessageChannel());
                        event.getHook().editOriginal("Successfully set channel #" + event.getChannel().getName() + " as hewwo channel").queue();
                        Datastuff.getInstance().toFile();
                    } else if (event.getSubcommandName().equals("ruleschannel")) {
                        Datastuff.getInstance().settings.setRulesChannel(event.getMessageChannel());
                        event.getHook().editOriginal("Successfully set channel #" + event.getChannel().getName() + " as rules channel").queue();
                        Datastuff.getInstance().toFile();
                    } else if (event.getSubcommandName().equals("rules")) {
                        String rules = event.getOptions().get(0).getAsString();
                        if (rules.toLowerCase().contains("miku")) {
                            event.getHook().editOriginal("Shut it, the rules aren't miku and you know it.").queue();
                            Datastuff.getInstance().settings.getModChannel().sendMessage("Mooooods, " + event.getMember().getEffectiveName() +
                                    " tried to set the rules to miku agaaaaaiiin... Look at it!").queue();
                            Datastuff.getInstance().settings.getModChannel().sendMessage(rules).queue();
                            return;
                        }
                        Datastuff.getInstance().settings.setRules(rules);
                        sendEventReply(event, "Successfully set rules to the following message:\n" + rules);
                    } else if (event.getSubcommandName().equals("show")) {
                        sendEventReply(event, Datastuff.getInstance().settings.toString());
                    } else if (event.getSubcommandName().equals("deflect")) {
                        boolean deflect = event.getOptions().get(0).getAsBoolean();
                        Datastuff.getInstance().settings.setDeflect(deflect);
                        event.getHook().editOriginal("Successfully " + (deflect ? "enabled" :
                                "disabled") + " deflects").queue();
                        if (!deflect) {
                            event.getChannel().sendMessage("And now for the unlucky ones...").queue();
                            for (int i = 0; i < Datastuff.getInstance().attacks.size(); ) {
                                Attack a = Datastuff.getInstance().attacks.get(i);
                                a.sendAttackSuccess(a);
                                a.getAttackHandle().cancel(true);
                            }
                        }
                        Datastuff.getInstance().toFile();
                    } else if (event.getSubcommandName().equals("attack")) {
                        boolean attack = event.getOptions().get(0).getAsBoolean();
                        Datastuff.getInstance().settings.setAttack(attack);
                        event.getHook().editOriginal("Successfully " + (attack ? "enabled" :
                                "disabled") + " the attack limit").queue();
                        Datastuff.getInstance().toFile();
                    } else if (event.getSubcommandName().equals("maxattacks")) {
                        int attacks;
                        try {
                            attacks = Integer.parseInt(event.getOptions().get(0).getAsString());
                        } catch (NumberFormatException e) {
                            event.getHook().editOriginal("Either that's not a number or it's too large. Try setting attacks to " +
                                    "something between 0 and 2147483647").queue();
                            return;
                        }
                        if (attacks < 1) {
                            event.getHook().editOriginal("This is not a valid setting. The minimum amount is 1.").queue();
                            return;
                        }
                        Datastuff.getInstance().settings.setMaxSuccessfulAttacks(attacks);
                        event.getHook().editOriginal("Successfully set maximum amount of attacks to " + attacks + ".").queue();
                        Datastuff.getInstance().toFile();
                    } else if (event.getSubcommandName().equals("dailykills")) {
                        int attacks;
                        try {
                            attacks = Integer.parseInt(event.getOptions().get(0).getAsString());
                        } catch (NumberFormatException e) {
                            event.getHook().editOriginal("Either that's not a number or it's too large. Try setting the daily amount of kills to " +
                                    "something between 0 and 2147483647").queue();
                            return;
                        }
                        if (attacks < 0) {
                            event.getHook().editOriginal("This is not a valid setting. The minimum amount is 0.").queue();
                            return;
                        }
                        Datastuff.getInstance().settings.setDailyKills(attacks);
                        event.getHook().editOriginal("Successfully set daily limit of lives taken from one person to " + attacks + ".").queue();
                        Datastuff.getInstance().toFile();
                    } else if (event.getSubcommandName().equals("dailyattacks")) {
                        int attacks;
                        try {
                            attacks = Integer.parseInt(event.getOptions().get(0).getAsString());
                        } catch (NumberFormatException e) {
                            event.getHook().editOriginal("Either that's not a number or it's too large. Try setting attacks to " +
                                    "something between 0 and 2147483647").queue();
                            return;
                        }
                        if (attacks < 0) {
                            event.getHook().editOriginal("This is not a valid setting. The minimum amount is 0.").queue();
                            return;
                        }
                        Datastuff.getInstance().settings.setDailyAttacks(attacks);
                        event.getHook().editOriginal("Successfully set daily amount of attacks to " + attacks + ".").queue();
                        Datastuff.getInstance().toFile();
                    } else if (event.getSubcommandName().equals("maxteams")) {
                        int teams;
                        try {
                            teams = Integer.parseInt(event.getOptions().get(0).getAsString());
                        } catch (NumberFormatException e) {
                            event.getHook().editOriginal("Either that's not a number or it's too large. Try setting teams to " +
                                    "something between 0 and 2147483647").queue();
                            return;
                        }
                        if (teams < 0) {
                            event.getHook().editOriginal("This is not a valid setting. The minimum amount is 0.").queue();
                            return;
                        }
                        Datastuff.getInstance().settings.setMaxTeamJoins(teams);
                        event.getHook().editOriginal("Successfully set maximum amount of teams per person to " + teams + ".").queue();
                        Datastuff.getInstance().toFile();
                    } else if (event.getSubcommandName().equals("fix")) {
                        Role participated = guild.getRolesByName("Participated in Demise 4", true).get(0);
                        if (participated == null) {
                            event.getHook().editOriginal("I can't give anyone the role, because I could not find it.").queue();
                            return;
                        }
                        int succ = 0;
                        int fail = 0;
                        for (Participant p : Datastuff.getInstance().participants.values()) {
                            Member temp = guild.getMemberById(p.getParticipantId());
                            if (temp != null) {
                                guild.addRoleToMember(temp, participated).queue();
                                event.getChannel().sendMessage("Gave " + temp.getAsMention() + " the participated role.").queue();
                                succ++;
                            } else {
                                event.getChannel().sendMessage("Could not give " + p.getLastKnownNickname() + " the participated role, did they leave?").queue();
                                fail++;
                            }
                        }
                        event.getHook().editOriginal("Successfully granted " + succ + " people the participated role. Failed to grant " + fail + " people the role.").queue();
                    }
                }
            } else if (event.getName().equals("harm")) {
                if (!Datastuff.getInstance().settings.isDemiseActive()) {
                    event.getHook().editOriginal("Hold your horses, pal. Demise either hasn't started yet or is over.").queue();
                    return;
                }
                if (Datastuff.getInstance().settings.hasNoAdminPermission(event.getMember().getRoles())) {
                    warnAdmins(event);
                    return;
                }
                Member volunteer = event.getOptions().get(0).getAsMember();
                if (volunteer == null) {
                    event.getHook().editOriginal("This is not a valid target for this command.").queue();
                    return;
                }
                Participant p;
                if (Datastuff.getInstance().participants.containsKey(volunteer.getIdLong())) {
                    if (Datastuff.getInstance().participants.get(volunteer.getIdLong()).getLives() == 0) {
                        event.getHook().editOriginal("You cannot kill this target deader.").queue();
                        return;
                    }
                    p = Datastuff.getInstance().participants.get(volunteer.getIdLong());
                    guild.removeRoleFromMember(volunteer,
                            Datastuff.getInstance().roles.get(p.getLives())).queue();
                    p.decreaseLives();
                    p.setLastKnownNickname(volunteer.getEffectiveName());
                    guild.addRoleToMember(volunteer,
                            Datastuff.getInstance().roles.get(p.getLives())).queue();
                    Datastuff.getInstance().dailyStats.increaseLivesLost();
                    Datastuff.getInstance().toFile();

                } else if (Datastuff.getInstance().droppedParticipants.containsKey(volunteer.getIdLong())) {
                    if (Datastuff.getInstance().droppedParticipants.get(volunteer.getIdLong()).getLives() == 0) {
                        event.getHook().editOriginal("You cannot kill this target deader.").queue();
                        return;
                    }
                    p = Datastuff.getInstance().droppedParticipants.get(volunteer.getIdLong());
                    p.decreaseLives();
                    Datastuff.getInstance().toFile();
                } else {
                    event.getHook().editOriginal("This target can't be harmed because they didn't join.").queue();
                    return;
                }
                event.getHook().editOriginal("Dealt 1 life of damage to " + volunteer.getAsMention() + ". They now have " + p.getLives() + (p.getLives() == 1 ? " life " : " lives ") + "left.").queue();
                Datastuff.getInstance().toFile();
            } else if (event.getName().equals("heal")) {
                if (!Datastuff.getInstance().settings.isDemiseActive()) {
                    event.getHook().editOriginal("Hold your horses, pal. Demise either hasn't started yet or is over.").queue();
                    return;
                }
                if (Datastuff.getInstance().settings.hasNoAdminPermission(event.getMember().getRoles())) {
                    warnAdmins(event);
                    return;
                }
                Member volunteer = event.getOptions().get(0).getAsMember();
                if (volunteer == null) {
                    event.getHook().editOriginal("This is not a valid target for this command.").queue();
                    return;
                }
                if (Datastuff.getInstance().participants.containsKey(volunteer.getIdLong())) {
                    Participant p = Datastuff.getInstance().participants.get(volunteer.getIdLong());
                    if (p.getLives() == Datastuff.getInstance().settings.getLives()) {
                        event.getHook().editOriginal("Can't heal " + p.getLastKnownNickname() + " because they're already on max " +
                                "health.").queue();
                        return;
                    }
                    guild.removeRoleFromMember(volunteer,
                            Datastuff.getInstance().roles.get(p.getLives())).queue();
                    p.increaseLives();
                    guild.addRoleToMember(volunteer,
                            Datastuff.getInstance().roles.get(p.getLives())).queue();
                    event.getHook().editOriginal("Healed 1 life of damage for " + volunteer.getAsMention() + ". They now have " + p.getLives() + (p.getLives() == 1 ? " life " : " lives ") + "left.").queue();
                    Datastuff.getInstance().dailyStats.decreaseLivesLost();
                    Datastuff.getInstance().toFile();
                } else if (Datastuff.getInstance().droppedParticipants.containsKey(volunteer.getIdLong())) {
                    Participant p = Datastuff.getInstance().participants.get(volunteer.getIdLong());
                    if (p.getLives() == Datastuff.getInstance().settings.getLives()) {
                        event.getHook().editOriginal("Can't heal " + p.getLastKnownNickname() + " because they're already on max " +
                                "health.").queue();
                        return;
                    }
                    guild.removeRoleFromMember(volunteer,
                            Datastuff.getInstance().roles.get(p.getLives())).queue();
                    p.increaseLives();
                    guild.addRoleToMember(volunteer,
                            Datastuff.getInstance().roles.get(p.getLives())).queue();
                    event.getHook().editOriginal("Healed 1 life of damage for " + volunteer.getAsMention() + ". They now have " + p.getLives() + (p.getLives() == 1 ? " life " : " lives ") + "left.").queue();
                    Datastuff.getInstance().toFile();
                } else {
                    event.getHook().editOriginal("This target can't be healed because they didn't join.").queue();
                }
            } else if (event.getName().equals("massheal") || event.getName().equals("massharm")) {
                if (!Datastuff.getInstance().settings.isDemiseActive()) {
                    event.getHook().editOriginal("Hold your horses, pal. Demise either hasn't started yet or is over.").queue();
                    return;
                }
                if (Datastuff.getInstance().settings.hasNoAdminPermission(event.getMember().getRoles())) {
                    warnAdmins(event);
                    return;
                }
                Bag<Member> mapping = event.getOption("targets").getMentions().getMembersBag();
                if (mapping == null || mapping.size() == 0) {
                    event.getHook().editOriginal("Please supply targets and try again.").queue();
                    return;
                }
                int success = 0;
                int fail = 0;
                for (Member m : mapping) {
                    Long id = m.getIdLong();
                    Participant p;
                    Member target = guild.getMemberById(id);
                    if (target == null) {
                        event.getChannel().sendMessage(m.getAsMention() + " is not in the server.").queue();
                        fail++;
                        continue;
                    } else if (Datastuff.getInstance().participants.containsKey(id)) {
                        p = Datastuff.getInstance().participants.get(id);
                    } else if (Datastuff.getInstance().droppedParticipants.containsKey(id)) {
                        p = Datastuff.getInstance().droppedParticipants.get(id);
                    } else {
                        event.getChannel().sendMessage(m.getAsMention() + " is not a Demise participant.").queue();
                        fail++;
                        continue;
                    }
                    if (event.getName().equals("massheal")) {
                        if (p.getLives() == Datastuff.getInstance().settings.getLives()) {
                            event.getChannel().sendMessage("Can't heal " + p.getLastKnownNickname() + " because they're " +
                                    "already on max health.").queue();
                            fail++;
                            continue;
                        }
                        guild.removeRoleFromMember(target,
                                Datastuff.getInstance().roles.get(p.getLives())).queue();
                        p.increaseLives();
                        guild.addRoleToMember(target,
                                Datastuff.getInstance().roles.get(p.getLives())).queue();
                        event.getChannel().sendMessage("Healed 1 life of damage for " + target.getAsMention() + ". " +
                                "They now have " + p.getLives() + (p.getLives() == 1 ? " life " : " lives ") + "left.").queue();
                        Datastuff.getInstance().dailyStats.decreaseLivesLost();
                    } else {
                        if (p.getLives() == 0) {
                            event.getChannel().sendMessage("Can't harm " + p.getLastKnownNickname() + " because they're " +
                                    "already dead.").queue();
                            fail++;
                            continue;
                        }
                        guild.removeRoleFromMember(target,
                                Datastuff.getInstance().roles.get(p.getLives())).queue();
                        p.decreaseLives();
                        guild.addRoleToMember(target,
                                Datastuff.getInstance().roles.get(p.getLives())).queue();
                        event.getChannel().sendMessage("Harmed 1 life of damage to " + target.getAsMention() + ". " +
                                "They now have " + p.getLives() + (p.getLives() == 1 ? " life " : " lives ") + "left.").queue();
                        Datastuff.getInstance().dailyStats.increaseLivesLost();
                    }
                    Datastuff.getInstance().toFile();

                    success++;
                }
                if (event.getName().equals("massheal")) {
                    event.getHook().editOriginal("Successfully healed " + success + " participants for 1 life. Failed to heal " + fail +
                            " participants.").queue();
                } else {
                    event.getHook().editOriginal("Successfully harmed " + success + " participants for 1 life. Failed to harm " + fail +
                            " participants.").queue();
                }

            } else if (event.getName().equals("demise")) {
                if (Datastuff.getInstance().settings.hasNoAdminPermission(event.getMember().getRoles())) {
                    warnAdmins(event);
                    return;
                }
                if (event.getSubcommandName() == null) {
                    event.getHook().editOriginal("Please actually say 'start' or 'stop'.").queue();
                    return;
                }
                if (event.getSubcommandName().equals("start")) {
                    if (!Datastuff.getInstance().settings.isDemiseActive()) {
                        try {
                            updateRolesHermitblr();
                        } catch (RoleNotFoundException e) {
                            event.getHook().editOriginal("Could not start Demise due to role issues:\n" + e.getMessage()).queue();
                            return;
                        }
                        Datastuff.getInstance().settings.setDemiseActive(true);
                        Datastuff.getInstance().settings.setDemiseStart(LocalDateTime.now(ZoneOffset.UTC));
                        for (Participant p : Datastuff.getInstance().participants.values()) {
                            Member m = guild.getMemberById(p.getParticipantId());
                            if (m == null) {
                                continue;
                            }
                            p.reset();
                            guild.addRoleToMember(m, Datastuff.getInstance().roles.get(p.getLives())).queue();
                            guild.addRoleToMember(m,
                                    Datastuff.getInstance().roles.get(Datastuff.getInstance().roles.size() - 1)).queue();
                        }
                        event.getHook().editOriginal("Demise has started! Attacks and deflects can now be made! Good luck, Warmbloods" +
                                "...").queue();
                    } else {
                        event.getHook().editOriginal("Demise is already running!").queue();
                    }
                } else if (event.getSubcommandName().equals("stop")) {
                    if (Datastuff.getInstance().settings.isDemiseActive()) {
                        event.getChannel().sendMessage("Stopping Demise... Hold on while statistics are calculated " +
                                "and shared in the news channel.").queue();
                        MessageChannel newsChannel = Datastuff.getInstance().settings.getNewsChannel();
                        Datastuff.getInstance().settings.setDemiseStop(LocalDateTime.now(ZoneOffset.UTC));
                        ArrayList<Participant> winners = new ArrayList<>();
                        for (Participant p : Datastuff.getInstance().participants.values()) {
                            if (p.getLives() != 0) {
                                winners.add(p);
                            }
                        }
                        boolean greyskinsWon = false;
                        if (winners.size() == 0) {
                            greyskinsWon = true;
                            for (int i = Datastuff.getInstance().pastAttacks.size() - 1; i >= 0; i--) {
                                Attack a = Datastuff.getInstance().pastAttacks.get(i);
                                if (a.isTookLife()) {
                                    winners.add(Datastuff.getInstance().participants.get(a.getTargetId()));
                                    break;
                                }
                            }
                        }
                        String victors = "";
                        for (int i = 0; i < winners.size(); i++) {
                            Participant p = winners.get(i);
                            if (i == 0) {
                                victors = victors.concat(p.getAsMention());
                            } else if (i == winners.size() - 1) {
                                victors = victors.concat(", and " + p.getAsMention());
                            } else {
                                victors = victors.concat(", " + p.getAsMention());
                            }
                        }
                        String victoryText;
                        if (greyskinsWon) {
                            victoryText = "The greyskins won! None managed to survive this edition of Demise, " +
                                    "although " + victors + "almost got away with it... Maybe next year?";
                        } else {
                            victoryText = "Despite how hard the greyskins tried, there are still living people left. " + victors + ", congratulations! You have won Demise!";
                        }
                        sendChannelMessage(newsChannel, victoryText);
                        int countNeutralised = 0;
                        for (int i = 0; i < Datastuff.getInstance().attacks.size(); ) {
                            Attack a = Datastuff.getInstance().attacks.get(i);
                            a.getAttackHandle().cancel(true);
                            a.getTask().cancel();
                            countNeutralised++;
                            Datastuff.getInstance().pastAttacks.add(a);
                            Datastuff.getInstance().attacks.remove(a);
                        }
                        event.getChannel().sendMessage(countNeutralised + " attacks were neutralised during stats " +
                                "calculation...").queue();
                        TreeMap<LocalDate, Integer> attacksPerDay = new TreeMap<>();
                        HashMap<Long, Integer> attacksPerTarget = new HashMap<>();
                        TreeMap<LocalDate, Integer> deflectsPerDay = new TreeMap<>();
                        HashMap<Long, Integer> deflectsPerTarget = new HashMap<>();
                        for (Attack a : Datastuff.getInstance().pastAttacks) {
                            LocalDate day = a.getTime().toLocalDate();
                            if (attacksPerDay.containsKey(day)) {
                                attacksPerDay.put(day, attacksPerDay.get(day) + 1);
                            } else {
                                attacksPerDay.put(day, 1);
                            }
                            if (attacksPerTarget.containsKey(a.getTargetId())) {
                                attacksPerTarget.put(a.getTargetId(), attacksPerTarget.get(a.getTargetId()) + 1);
                            } else {
                                attacksPerTarget.put(a.getTargetId(), 1);
                            }
                        }
                        for (Deflect d : Datastuff.getInstance().pastDeflects) {
                            LocalDate day = d.getTime().toLocalDate();
                            if (deflectsPerDay.containsKey(day)) {
                                deflectsPerDay.put(day, deflectsPerDay.get(day) + 1);
                            } else {
                                deflectsPerDay.put(day, 1);
                            }
                            if (deflectsPerTarget.containsKey(d.getAttack().getTargetId())) {
                                deflectsPerTarget.put(d.getAttack().getTargetId(),
                                        deflectsPerTarget.get(d.getAttack().getTargetId()) + 1);
                            } else {
                                deflectsPerTarget.put(d.getAttack().getTargetId(), 1);
                            }
                        }
                        for (Participant p : Datastuff.getInstance().participants.values()) {
                            Integer attacked = attacksPerTarget.get(p.getParticipantId());
                            if (attacked == null) {
                                p.setTimesAttacked(0);
                            } else {
                                p.setTimesAttacked(attacked);
                            }
                            Integer defended = deflectsPerTarget.get(p.getParticipantId());
                            if (defended == null) {
                                p.setTimesDefended(0);
                            } else {
                                p.setTimesDefended(defended);
                            }
                        }
                        ArrayList<Participant> leaderboard = new ArrayList<>(Datastuff.getInstance().participants.values());
                        StringBuilder sb = new StringBuilder();
                        if (leaderboard.size() == 0) {
                            sb.append("There would be a leaderboard here, if there had been any participants...");
                        } else {
                            leaderboard.sort(Comparator.comparing(Participant::getKillCount).reversed()
                                    .thenComparing(Participant::getAttackCount)
                                    .thenComparing(Participant::getLastKnownNickname));
                            int lbSize = Integer.min(leaderboard.size(), 10);
                            sb.append("__***Leaderboard***__");
                            sb.append("\n**Most kills**");
                            for (int i = 0; i < lbSize; i++) {
                                Participant p = leaderboard.get(i);
                                if (p.getKillCount() == 0) {
                                    if (i == 0) {
                                        sb.append("\nThere have not been any kills.");
                                    }
                                    break;
                                }
                                sb.append("\n");
                                sb.append(i + 1).append(": ");
                                sb.append(p.getLastKnownNickname());
                                sb.append(" *(").append(p.getKillCount());
                                sb.append(" ").append(p.getKillCount() == 1 ? "kill" : "kills").append(" with ").append(p.getAttackCount());
                                sb.append(" ").append(p.getAttackCount() == 1 ? "attack" : "attacks").append(")*");
                            }
                            leaderboard.sort(Comparator.comparing(Participant::getAttackCount)
                                    .thenComparing(Participant::getKillCount).reversed()
                                    .thenComparing(Participant::getLastKnownNickname));
                            sb.append("\n\n**Most attacks**");
                            for (int i = 0; i < lbSize; i++) {
                                Participant p = leaderboard.get(i);
                                if (p.getAttackCount() == 0) {
                                    if (i == 0) {
                                        sb.append("\nThere have not been any attacks.");
                                    }
                                    break;
                                }
                                sb.append("\n");
                                sb.append(i + 1).append(": ");
                                sb.append(p.getLastKnownNickname());
                                sb.append(" *(").append(p.getAttackCount());
                                sb.append(" ").append(p.getAttackCount() == 1 ? "attack" : "attacks").append(" with ").append(p.getKillCount());
                                sb.append(" ").append(p.getKillCount() == 1 ? "kill" : "kills").append(")*");
                            }
                            leaderboard.sort(Comparator.comparing(Participant::getDeflectCount).reversed()
                                    .thenComparing(Participant::getLastKnownNickname));
                            sb.append("\n\n**Most deflects**");
                            for (int i = 0; i < lbSize; i++) {
                                Participant p = leaderboard.get(i);
                                if (p.getDeflectCount() == 0) {
                                    if (i == 0) {
                                        sb.append("\nThere have not been any deflects.");
                                    }
                                    break;
                                }
                                sb.append("\n");
                                sb.append(i + 1).append(": ");
                                sb.append(p.getLastKnownNickname());
                                sb.append(" *(").append(p.getDeflectCount()).append(p.getDeflectCount() == 1 ? " deflect" :
                                        " deflects").append(")*");
                            }
                            leaderboard.sort(Comparator.comparing(Participant::getTimesAttacked).reversed()
                                    .thenComparing(Participant::getLastKnownNickname));
                            sb.append("\n\n**Most attacked**");
                            for (int i = 0; i < lbSize; i++) {
                                Participant p = leaderboard.get(i);
                                if (p.getTimesAttacked() == 0) {
                                    if (i == 0) {
                                        sb.append("\nThere have not been any attacks.");
                                    }
                                    break;
                                }
                                sb.append("\n");
                                sb.append(i + 1).append(": ");
                                sb.append(p.getLastKnownNickname());
                                sb.append(" *(got attacked ").append(p.getTimesAttacked()).append(p.getTimesAttacked() == 1 ?
                                        " time" :
                                        " times").append(")*");
                            }
                            leaderboard.sort(Comparator.comparing(Participant::getTimesDefended).reversed()
                                    .thenComparing(Participant::getLastKnownNickname));
                            sb.append("\n\n**Most defended**");
                            for (int i = 0; i < lbSize; i++) {
                                Participant p = leaderboard.get(i);
                                if (p.getTimesDefended() == 0) {
                                    if (i == 0) {
                                        sb.append("\nThere have not been any deflects.");
                                    }
                                    break;
                                }
                                sb.append("\n");
                                sb.append(i + 1).append(": ");
                                sb.append(p.getLastKnownNickname());
                                sb.append(" *(got defended ").append(p.getTimesDefended()).append(p.getTimesDefended() == 1 ?
                                        " time" :
                                        " times").append(")*");
                            }
                        }
                        sendChannelMessage(newsChannel, sb.toString());
                        List<LocalDate> days = getDatesBetween(Datastuff.getInstance().settings.getDemiseStart()
                                , Datastuff.getInstance().settings.getDemiseStop());
                        TimeSeries attacks = new TimeSeries("Attacks");
                        TimeSeries deflects = new TimeSeries("Deflects");
                        for (LocalDate day : days) {
                            if (attacksPerDay.containsKey(day)) {
                                attacks.add(new Day(day.getDayOfMonth(), day.getMonthValue(), day.getYear()), attacksPerDay.get(day));
                            } else {
                                attacks.add(new Day(day.getDayOfMonth(), day.getMonthValue(), day.getYear()), 0);
                            }
                            if (deflectsPerDay.containsKey(day)) {
                                deflects.add(new Day(day.getDayOfMonth(), day.getMonthValue(), day.getYear()),
                                        deflectsPerDay.get(day));
                            } else {
                                deflects.add(new Day(day.getDayOfMonth(), day.getMonthValue(), day.getYear()), 0);
                            }
                        }

                        TimeSeriesCollection dataset = new TimeSeriesCollection(attacks);
                        dataset.addSeries(deflects);

                        JFreeChart chart = ChartFactory.createTimeSeriesChart(
                                "Attacks and Deflects over time",
                                "Time",
                                "Amount", dataset, true, true, false
                        );
                        XYPlot plot = (XYPlot) chart.getPlot();
                        DateAxis domain = (DateAxis) plot.getDomainAxis();
                        domain.setDateFormatOverride(DateFormat.getDateInstance());
                        try {
                            ChartUtils.saveChartAsPNG(new File("demise_stats.png"), chart, 1200, 600);
                            newsChannel.sendMessage("*Nickelback voice* Look at this graph!").addFiles(FileUpload.fromData(new File(
                                    "demise_stats.png"))).queue();
                        } catch (IOException e) {
                            newsChannel.sendMessage("There would be a fancy graph here, were it not for code " +
                                    "being broken...").queue();
                        }
                        newsChannel.sendMessage("In total, there have been " + Datastuff.getInstance().pastAttacks.size()
                                + " attacks and " + Datastuff.getInstance().pastDeflects.size() + " deflects. That's " +
                                "a whole lot of art and writing!").queue();

                        Datastuff.getInstance().settings.setDemiseActive(false);
                        boolean reset = true;
                        try {
                            Datastuff.getInstance().duplicateAndSave();
                        } catch (IOException e) {
                            reset = false;
                            e.printStackTrace();
                            System.err.println("WARNING! NO COPY OF THE RECORDS COULD BE MADE!");
                            Datastuff.getInstance().settings.getDevChannel().sendMessage("Heads up, Sol! No copy of " +
                                    "the Demise records could be made, so they haven't been reset yet! Fix it, then turn it on and off again.").queue();
                        }
                        if (reset) {
                            Datastuff.getInstance().attacks = new ArrayList<>();
                            Datastuff.getInstance().pastAttacks = new ArrayList<>();
                            Datastuff.getInstance().pastDeflects = new ArrayList<>();
                            Datastuff.getInstance().nullifiedAttacks = new ArrayList<>();
                            Datastuff.getInstance().nullifiedDeflects = new ArrayList<>();
                            Datastuff.getInstance().dailyStats.reset();
                            for (Participant p : Datastuff.getInstance().participants.values()) {
                                Member m = guild.getMemberById(p.getParticipantId());
                                if (m == null) {
                                    continue;
                                }
                                stripLivesRoles(m, guild);
                                p.reset();
                            }
                            for (Participant p : Datastuff.getInstance().droppedParticipants.values()) {
                                Member m = guild.getMemberById(p.getParticipantId());
                                if (m == null) {
                                    continue;
                                }
                                stripLivesRoles(m, guild);
                                p.reset();
                            }
                        }
                        event.getHook().editOriginal("Demise has ended!").queue();
                    } else {
                        event.getHook().editOriginal("Demise is not currently running and therefore can't be stopped.").queue();
                    }
                } else {
                    event.getHook().editOriginal("That is not a valid state for Demise to be in. Valid states are 'start' and 'stop'.").queue();
                }
            } else if (event.getName().equals("purge")) {
                if (Datastuff.getInstance().settings.hasNoAdminPermission(event.getMember().getRoles())) {
                    warnAdmins(event);
                    return;
                }
                for (Participant p : Datastuff.getInstance().participants.values()) {
                    Member m = guild.getMemberById(p.getParticipantId());
                    if (m == null) {
                        continue;
                    }
                    List<Role> roles = m.getRoles();
                    stripDemiseRoles(m, roles, guild);
                }
                Datastuff.getInstance().participants = new HashMap<>();
                Datastuff.getInstance().droppedParticipants = new HashMap<>();
                Datastuff.getInstance().attacks = new ArrayList<>();
                Datastuff.getInstance().pastAttacks = new ArrayList<>();
                Datastuff.getInstance().dailyStats = new DailyStats();
                Datastuff.getInstance().teams = new HashMap<>();
                Datastuff.getInstance().settings.setDemiseActive(false);
                Datastuff.getInstance().pastDeflects = new ArrayList<>();
                Datastuff.getInstance().nullifiedDeflects = new ArrayList<>();
                Datastuff.getInstance().nullifiedAttacks = new ArrayList<>();
                event.getHook().editOriginal(member.getAsMention() + " purged the Demise records.").queue();
                Datastuff.getInstance().toFile();

            } else if (event.getName().equals("team")) {
                if (Datastuff.getInstance().settings.hasNoAdminPermission(event.getMember().getRoles())) {
                    warnAdmins(event);
                    return;
                }
                if (event.getSubcommandName() == null) {
                    event.getHook().editOriginal("Please input a subcommand.").queue();
                    return;
                }
                if (event.getSubcommandName().equals("register")) {
                    Role role = event.getOptions().get(0).getAsRole();
                    if (Datastuff.getInstance().teams.containsKey(role.getIdLong())) {
                        event.getHook().editOriginal(Datastuff.getInstance().teams.get(role.getIdLong()).getTeamName() + " is already a team. " +
                                "Please try" +
                                " again.").queue();
                        return;
                    }
                    Role demisebot = guild.getRoleByBot(Datastuff.BOT);
                    if (demisebot == null) {
                        event.getHook().editOriginal("I can't do this, did my demisebot role get removed?").queue();
                        return;
                    }
                    if (demisebot.getPosition() <= role.getPosition()) {
                        event.getHook().editOriginal("Cannot add " + role.getName() + " as team, because I lack the permissions for " +
                                "that.").queue();
                        return;
                    }
                    Datastuff.getInstance().teams.put(role.getIdLong(), new Team(event.getGuild(), role));
                    event.getHook().editOriginal("Successfully added team " + role.getName()).queue();
                    Datastuff.getInstance().toFile();
                    return;
                } else if (event.getSubcommandName().equals("assign")) {
                    Member candidate = event.getOptions().get(0).getAsMember();
                    Role role = event.getOptions().get(1).getAsRole();
                    Role demisebot = guild.getRoleByBot(Datastuff.BOT);
                    if (demisebot == null) {
                        event.getHook().editOriginal("I can't do this, did my demisebot role get removed?").queue();
                        return;
                    }
                    if (demisebot.getPosition() <= role.getPosition()) {
                        event.getHook().editOriginal("Cannot assign the role " + role.getName() + ", because I lack the permissions for " +
                                "that. Please fix this and try again.").queue();
                        return;
                    }
                    if (candidate == null) {
                        event.getHook().editOriginal("Could not find this participant. Please try again.").queue();
                        return;
                    }
                    Participant p;
                    if (Datastuff.getInstance().participants.containsKey(candidate.getIdLong())) {
                        p = Datastuff.getInstance().participants.get(candidate.getIdLong());
                    } else {
                        event.getHook().editOriginal("This member is not a participant of Demise, and as such, cannot be added to a " +
                                "team.").queue();
                        return;
                    }
                    Team t = Datastuff.getInstance().teams.get(role.getIdLong());

                    if (t == null) {
                        event.getHook().editOriginal("This role is not a valid team role. Please register it first, using /team " +
                                "register.").queue();
                        return;
                    }
                    if (t.getMembers().contains(p.getParticipantId())) {
                        if (!candidate.getRoles().contains(role)) {
                            event.getGuild().addRoleToMember(UserSnowflake.fromId(candidate.getIdLong()), role).queue();
                        }
                        event.getHook().editOriginal(candidate.getEffectiveName() + " is already a part of team " + t.getTeamName()).queue();
                        return;
                    }
                    if (p.getTeams().size() >= Datastuff.getInstance().settings.getMaxTeamJoins()) {
                        event.getHook().editOriginal(p.getLastKnownNickname() + " has already joined the maximal amount of teams. In " +
                                "order to join " + t.getTeamName() + ", they will have to leave another of their " +
                                "teams.").queue();
                        return;
                    }
                    event.getGuild().addRoleToMember(UserSnowflake.fromId(candidate.getIdLong()), role).queue();
                    p.getTeams().add(t);
                    t.getMembers().add(p.getParticipantId());
                    event.getHook().editOriginal("Successfully added " + candidate.getAsMention() + " to team " + t.getTeamName() +
                            ".").queue();
                    Datastuff.getInstance().toFile();
                    return;
                } else if (event.getSubcommandName().equals("unassign")) {
                    Member participant = event.getOptions().get(0).getAsMember();
                    Role role = event.getOptions().get(1).getAsRole();
                    Role demisebot = guild.getRoleByBot(Datastuff.BOT);
                    if (demisebot == null) {
                        event.getHook().editOriginal("I can't do this, did my demisebot role get removed?").queue();
                        return;
                    }
                    if (demisebot.getPosition() <= role.getPosition()) {
                        event.getHook().editOriginal("Cannot take role " + role.getName() + " away, because I lack the permissions for " +
                                "that. Please fix this and try again.").queue();
                        return;
                    }
                    if (participant == null) {
                        event.getHook().editOriginal("Could not find this participant. Please try again.").queue();
                        return;
                    }
                    Participant p;
                    if (Datastuff.getInstance().participants.containsKey(participant.getIdLong())) {
                        p = Datastuff.getInstance().participants.get(participant.getIdLong());
                    } else if (Datastuff.getInstance().droppedParticipants.containsKey(participant.getIdLong())) {
                        p = Datastuff.getInstance().droppedParticipants.get(participant.getIdLong());
                    } else {
                        event.getHook().editOriginal("This member is not a participant of Demise, and as such, cannot be removed from " +
                                "a team.").queue();
                        return;
                    }
                    Team t = Datastuff.getInstance().teams.get(role.getIdLong());
                    if (t == null) {
                        event.getHook().editOriginal("This role is not a valid team role.").queue();
                        return;
                    }
                    if (!t.getMembers().contains(p.getParticipantId())) {
                        event.getHook().editOriginal(participant.getEffectiveName() + " is not even a part of team " + t.getTeamName() + " " +
                                "and can't be removed from it.").queue();
                        return;
                    }
                    event.getGuild().removeRoleFromMember(UserSnowflake.fromId(participant.getIdLong()), role).queue();
                    p.getTeams().remove(t);
                    t.getMembers().remove(p.getParticipantId());
                    event.getHook().editOriginal("Successfully removed " + participant.getAsMention() + " from team " + t.getTeamName() +
                            ".").queue();
                    Datastuff.getInstance().toFile();
                    return;
                } else if (event.getSubcommandName().equals("disband")) {
                    Role role = event.getOptions().get(0).getAsRole();
                    Role demisebot = guild.getRoleByBot(Datastuff.BOT);
                    if (demisebot == null) {
                        event.getHook().editOriginal("I can't do this, did my demisebot role get removed?").queue();
                        return;
                    }
                    if (demisebot.getPosition() <= role.getPosition()) {
                        event.getHook().editOriginal("Cannot remove " + role.getName() + " as team, because I lack the permissions for " +
                                "that.").queue();
                        return;
                    }
                    Team t = Datastuff.getInstance().teams.get(role.getIdLong());
                    if (t == null) {
                        event.getHook().editOriginal("This role is not a valid team role.").queue();
                        return;
                    }
                    for (int i = 0; i < t.getMembers().size(); ) {
                        Long id = t.getMembers().get(i);
                        Participant p;
                        if (Datastuff.getInstance().participants.containsKey(id)) {
                            p = Datastuff.getInstance().participants.get(id);
                        } else if (Datastuff.getInstance().droppedParticipants.containsKey(id)) {
                            p = Datastuff.getInstance().droppedParticipants.get(id);
                        } else {
                            t.getMembers().remove(id);
                            continue;
                        }
                        p.getTeams().remove(t);
                        Member m = guild.getMemberById(id);
                        if (m != null) {
                            guild.removeRoleFromMember(m, role).queue();
                            event.getChannel().sendMessage("Successfully removed " + m.getAsMention() + " from team " + t.getTeamName() + ".").queue();
                        } else {
                            Datastuff.getInstance().droppedParticipants.put(id,
                                    Datastuff.getInstance().participants.get(id));
                            Datastuff.getInstance().participants.remove(id);
                        }
                        t.getMembers().remove(id);
                    }
                    Datastuff.getInstance().teams.remove(role.getIdLong());
                    event.getHook().editOriginal("Team " + role.getAsMention() + " was disbanded. The role is safe to remove.").queue();
                } else if (event.getSubcommandName().equals("massassign")) {
                    Role role = event.getOptions().get(0).getAsRole();
                    Role demisebot = guild.getRoleByBot(Datastuff.BOT);
                    if (demisebot == null) {
                        event.getHook().editOriginal("I can't do this, did my demisebot role get removed?").queue();
                        return;
                    }
                    if (demisebot.getPosition() <= role.getPosition()) {
                        event.getHook().editOriginal("Cannot add to team " + role.getName() + ", because I lack the permissions for " +
                                "that.").queue();
                        return;
                    }
                    Team t = Datastuff.getInstance().teams.get(role.getIdLong());
                    if (t == null) {
                        event.getHook().editOriginal("This role is not a valid team role. Please register it first using `/team`.").queue();
                        return;
                    }
                    List<Member> mapping = event.getOption("participants").getMentions().getMembers();
                    if (mapping == null || mapping.size() == 0) {
                        event.getHook().editOriginal("Please supply participants and try again.").queue();
                        return;
                    }
                    int success = 0;
                    int fail = 0;
                    for (Member m : mapping) {
                        Long id = m.getIdLong();
                        Participant p;
                        Member target = guild.getMemberById(id);
                        if (target == null) {
                            event.getChannel().sendMessage(m.getAsMention() + " is not in the server.").queue();
                            fail++;
                            continue;
                        } else if (Datastuff.getInstance().participants.containsKey(id)) {
                            p = Datastuff.getInstance().participants.get(id);
                        } else if (Datastuff.getInstance().droppedParticipants.containsKey(id)) {
                            p = Datastuff.getInstance().droppedParticipants.get(id);
                        } else {
                            event.getChannel().sendMessage(m.getAsMention() + " is not a Demise participant and as such, cannot be added to a team.").queue();
                            fail++;
                            continue;
                        }
                        if (t.getMembers().contains(p.getParticipantId())) {
                            if (!target.getRoles().contains(role)) {
                                event.getGuild().addRoleToMember(target, role).queue();
                            }
                            event.getChannel().sendMessage(p.getLastKnownNickname() + " is already a part of team " + t.getTeamName()).queue();
                            fail++;
                            continue;
                        }
                        if (p.getTeams().size() >= Datastuff.getInstance().settings.getMaxTeamJoins()) {
                            event.getChannel().sendMessage(p.getLastKnownNickname() + " has already joined the maximal amount of teams. In " +
                                    "order to join " + t.getTeamName() + ", they will have to leave another of their " +
                                    "teams.").queue();
                            continue;
                        }
                        event.getGuild().addRoleToMember(target, role).queue();
                        p.getTeams().add(t);
                        t.getMembers().add(p.getParticipantId());
                        event.getChannel().sendMessage("Successfully added " + target.getAsMention() + " to team " + t.getTeamName() +
                                ".").queue();
                        success++;
                    }
                    event.getHook().editOriginal("Successfully added " + success + " participants to the team. Failed to add " + fail +
                            " participants.").queue();
                } else if (event.getSubcommandName().equals("fix")) {
                    Role role = event.getOptions().get(0).getAsRole();
                    Role demisebot = guild.getRoleByBot(Datastuff.BOT);
                    if (demisebot == null) {
                        event.getHook().editOriginal("I can't do this, did my demisebot role get removed?").queue();
                        return;
                    }
                    if (demisebot.getPosition() <= role.getPosition()) {
                        event.getHook().editOriginal("Cannot fix team " + role.getName() + ", because I lack the permissions for " +
                                "that.").queue();
                        return;
                    }
                    Team t = Datastuff.getInstance().teams.get(role.getIdLong());
                    if (t == null) {
                        event.getHook().editOriginal("This role is not a valid team role.").queue();
                        return;
                    }
                    int teamside = 0;
                    int partside = 0;
                    for (Participant p : Datastuff.getInstance().participants.values()) {
                        Member m = guild.getMemberById(p.getParticipantId());
                        if (m != null && m.getRoles().contains(role)) {
                            if (!t.getMembers().contains(p.getParticipantId())) {
                                t.getMembers().add(p.getParticipantId());
                                teamside++;
                            } else {
                                t.getMembers().remove(p.getParticipantId());
                                t.getMembers().add(p.getParticipantId());
                            }
                            if (!p.getTeams().contains(t)) {
                                p.getTeams().add(t);
                                partside++;
                            } else {
                                p.getTeams().remove(t);
                                p.getTeams().add(t);
                            }
                        }
                    }
                    for (Participant p : Datastuff.getInstance().droppedParticipants.values()) {
                        Member m = guild.getMemberById(p.getParticipantId());
                        if (m != null && m.getRoles().contains(role)) {
                            if (!t.getMembers().contains(p.getParticipantId())) {
                                t.getMembers().add(p.getParticipantId());
                                teamside++;
                            }
                            if (!p.getTeams().contains(t)) {
                                p.getTeams().add(t);
                                partside++;
                            }
                        }
                    }
                    event.getHook().editOriginal("Finished fixing team " + t.getTeamName() + ". " + teamside +
                            " errors were repaired on the team side. " + partside + " errors were repaired on the side of the team members.").queue();
                    Datastuff.getInstance().toFile();
                }
            } else if (event.getName().equals("target")) {
                if (!Datastuff.getInstance().participants.containsKey(member.getIdLong())) {
                    event.getHook().editOriginal("You cannot retrieve a random target, because you are not a Demise participant.").queue();
                    return;
                }
                Participant asker = Datastuff.getInstance().participants.get(member.getIdLong());
                boolean friendlyFire = false;
                boolean onlyFriendlyFire = false;
                boolean teamless = false;
                boolean onlyValidNow = false;
                int amount = 1;
                List<OptionMapping> options = event.getOptions();
                if (options.size() > 0) {
                    for (OptionMapping option : options) {
                        if (option.getName().equals("friendlyfire")) {
                            friendlyFire = option.getAsBoolean();
                        } else if (option.getName().equals("onlyfriendlyfire")) {
                            onlyFriendlyFire = option.getAsBoolean();
                        } else if (option.getName().equals("onlyvalidnow")) {
                            onlyValidNow = option.getAsBoolean();
                        } else if (option.getName().equals("teamless")) {
                            teamless = option.getAsBoolean();
                        } else if (option.getName().equals("amount")) {
                            amount = Integer.parseInt(option.getAsString());
                        }
                    }
                }
                if (options.size() == 1 && onlyFriendlyFire) {
                    friendlyFire = true;
                }
                if (teamless && onlyFriendlyFire) {
                    event.getHook().editOriginal("Please make up your mind. Either pick only teammates or only the teamless, you can't have both.").queue();
                    return;
                }
                if (!friendlyFire && onlyFriendlyFire) {
                    event.getHook().editOriginal("Please make up your mind. Either enable friendly fire or disable *only* friendly fire, you can't have both.").queue();
                    return;
                }
                if (amount < 1) {
                    event.getHook().editOriginal("You need to request at least 1 target. Please try again.").queue();
                    return;
                }
                event.getHook().editOriginal("I'll send " + amount + (amount == 1 ? " target" : " targets") + " to your DM's ;)").queue();
                ArrayList<ArrayList<Participant>> possibleTargets = new ArrayList<>();
                for (int i = 1; i <= Datastuff.getInstance().settings.getLives(); i++) {
                    possibleTargets.add(new ArrayList<>());
                }
                StringBuilder sb = new StringBuilder();
                sb.append("these are the people I picked targets from:");
                boolean addedTargets = false;
                List<Long> currentTargets = Datastuff.getInstance().attacks.stream().map(attack -> attack.getTargetId()).collect(Collectors.toList());
                for (Participant p : Datastuff.getInstance().participants.values()) {
                    if (p.isDead()) {
                        continue;
                    }
                    if (p.getParticipantId().equals(asker.getParticipantId())) {
                        continue;
                    }
                    if (onlyValidNow && currentTargets.contains(p.getParticipantId())) {
                        continue;
                    }
                    if (onlyFriendlyFire) {
                        for (Team team : p.getTeams()) {
                            if (asker.getTeams().contains(team)) {
                                possibleTargets.get(p.getLives() - 1).add(p);
                                sb.append("\n").append(p.getLastKnownNickname()).append(", ").append(p.getLives());
                                if (p.getLives() == 1) {
                                    sb.append(" life");
                                } else {
                                    sb.append(" lives");
                                }
                                addedTargets = true;
                                break;
                            }
                        }
                    } else if (friendlyFire) {
                        possibleTargets.get(p.getLives() - 1).add(p);
                        sb.append("\n").append(p.getLastKnownNickname()).append(", ").append(p.getLives());
                        if (p.getLives() == 1) {
                            sb.append(" life");
                        } else {
                            sb.append(" lives");
                        }
                        addedTargets = true;
                    } else if (teamless) {
                        if (p.getTeams().size() == 0) {
                            possibleTargets.get(p.getLives() - 1).add(p);
                            sb.append("\n").append(p.getLastKnownNickname()).append(", ").append(p.getLives());
                            if (p.getLives() == 1) {
                                sb.append(" life");
                            } else {
                                sb.append(" lives");
                            }
                            addedTargets = true;
                        }
                    } else {
                        boolean teammate = false;
                        for (Team team : p.getTeams()) {
                            if (asker.getTeams().contains(team)) {
                                teammate = true;
                                break;
                            }
                        }
                        if (!teammate) {
                            possibleTargets.get(p.getLives() - 1).add(p);
                            sb.append("\n").append(p.getLastKnownNickname()).append(", ").append(p.getLives());
                            if (p.getLives() == 1) {
                                sb.append(" life");
                            } else {
                                sb.append(" lives");
                            }
                            addedTargets = true;
                        }
                    }
                }
                int targetsFound = 0;
                for (int i = 0; i < possibleTargets.size(); ) {
                    ArrayList<Participant> temp = possibleTargets.get(i);
                    if (temp.size() == 0) {
                        possibleTargets.remove(temp);
                    } else {
                        targetsFound += temp.size();
                        i++;
                    }
                }
                int actualTargets = Integer.min(targetsFound, amount);
                if (!friendlyFire && !addedTargets) {
                    event.getChannel().sendMessage("... or I would, if there were available targets for you. Please " +
                            "try again, but turn friendly fire on this time.").queue();
                    return;
                } else if (!addedTargets) {
                    event.getChannel().sendMessage("... or I would, if there were available targets for you. Seems " +
                            "like everyone is dead.").queue();
                    return;
                }
                if (actualTargets != amount) {
                    int finalAmount = amount;
                    event.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage("You requested " + finalAmount + " targets, but only " + actualTargets + " are available. Sending you the full list...")).queue();
                    StringBuilder stringy = new StringBuilder();
                    stringy.append("**TARGETS**");
                    for (ArrayList<Participant> possibleTarget : possibleTargets) {
                        for (Participant p : possibleTarget) {
                            stringy.append("\n").append(p.getLastKnownNickname());
                        }
                    }
                    sendChannelMessage(event.getUser().openPrivateChannel().complete(), stringy.toString());
                    return;
                }
                ArrayList<Participant> chosenTargets = new ArrayList<>();
                boolean conIsTarget = false;
                for (int j = 0; j < amount; j++) {
                    int targetList = 0;
                    for (int i = possibleTargets.size(); i > 1; i--) {
                        if (Datastuff.getInstance().random.nextDouble() > (double) (1 / 3) * ((actualTargets - possibleTargets.get(i - 1).size()) / actualTargets )) {
                            targetList = i - 1;
                            break;
                        }
                    }
                    ArrayList<Participant> targets = possibleTargets.get(targetList);
                    if (targets.size() == 1) {
                        conIsTarget = targets.get(0).getParticipantId().equals(Datastuff.CON);
                        chosenTargets.add(targets.get(0));
                        targets.remove(targets.get(0));
                        possibleTargets.remove(targetList);
                    } else {
                        Participant t = targets.get(Datastuff.getInstance().random.nextInt(possibleTargets.get(targetList).size()));
                        conIsTarget = t.getParticipantId().equals(Datastuff.CON) || conIsTarget;
                        chosenTargets.add(t);
                        targets.remove(t);
                    }
                }
                if (amount == 1) {
                    Participant target = chosenTargets.get(0);
                    if (target.getParticipantId().equals(Datastuff.SOL)) {
                        event.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage("I uh... I have " +
                                "to say it, don't I? But- What if I don't want to? \n" +
                                "*sigh* \n" +
                                "I don't have a choice. Your random target is...\n" +
                                "It's **" + target.getLastKnownNickname() + "**, alright? But heyheyheyy, c'mon, they're " +
                                "a little guy, they're just a little guyy, noo, and it's also their birthday, they're a " +
                                "little birthday boyy, so maybe don't? Maybe just leave them be, just this once?")).queue();
                    } else if (target.getParticipantId().equals(Datastuff.CON)) {
                        event.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage("Your random target is " +
                                "**" + target.getLastKnownNickname() + "**. You do not " +
                                "*have* to attack them, I just think it would be funny if you did :D\n\n" +
                                "... \n\nCon? Again? I thought I fixed that bug!")).queue();
                    } else {
                        if (member.getIdLong() == Datastuff.SOL) {
                            String people = sb.toString();
                            String reply = "Hiya Sol! Your random target is **" + target.getLastKnownNickname() +
                                    "**. You do not *have* to attack them, I just think it would be funny if you did :D " +
                                    "\nAlso, " + people;
                            System.out.println(reply);
                            sendChannelMessage(event.getUser().openPrivateChannel().complete(), reply);
                            return;
                        }
                        event.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage("Your random target is " +
                                "**" + target.getLastKnownNickname() + "**. You do not " +
                                "*have* to attack them, I just think it would be funny if you did :D")).queue();

                    }
                } else {
                    StringBuilder stringy = new StringBuilder();
                    StringBuilder overflow = new StringBuilder();
                    boolean overflowed = false;
                    stringy.append("Your random targets are ");
                    for (int i = 0; i < chosenTargets.size(); i++) {
                        if (stringy.length() < 1950) {
                            stringy.append("\n").append(chosenTargets.get(i).getLastKnownNickname());
                        } else {
                            overflowed = true;
                            overflow.append("\n").append(chosenTargets.get(i).getLastKnownNickname());
                        }
                    }
                    if (!overflowed && stringy.length() < 1930) {
                        stringy.append("\nYou do not *have* to attack them, I just think it would be funny if you did :D");
                    } else {
                        overflowed = true;
                        overflow.append("\nYou do not *have* to attack them, I just think it would be funny if you did :D");
                    }
                    if (conIsTarget) {
                        overflowed = true;
                        overflow.append("... \n\nCon? Again? I thought I fixed that bug!");
                    }
                    event.getUser().openPrivateChannel().complete().sendMessage(stringy.toString()).queue();
                    if (overflowed) {
                        event.getUser().openPrivateChannel().complete().sendMessage(overflow.toString()).queue();
                    }
                    return;
                }
            } else if (event.getName().equals("teamtarget")) {
                if (!Datastuff.getInstance().participants.containsKey(member.getIdLong())) {
                    event.getHook().editOriginal("You cannot retrieve a random target, because you are not a Demise participant.").queue();
                    return;
                }
                Participant asker = Datastuff.getInstance().participants.get(member.getIdLong());
                int amount = 1;
                Role role = event.getOption("team").getAsRole();
                if (!Datastuff.getInstance().teams.containsKey(role.getIdLong())) {
                    event.getHook().editOriginal(role.getName() + " is not a valid team role. Please try again.").queue();
                    return;
                }
                Team team = Datastuff.getInstance().teams.get(role.getIdLong());
                List<OptionMapping> options = event.getOptions();
                if (options.size() > 1) {
                    amount = event.getOption("amount").getAsInt();
                }
                if (amount < 1) {
                    event.getHook().editOriginal("You need to request at least 1 target. Please try again.").queue();
                    return;
                }
                event.getHook().editOriginal("I'll send " + amount + (amount == 1 ? " target" : " targets") + " from team " + team.getTeamName() + " to your DM's ;)").queue();
                ArrayList<ArrayList<Participant>> possibleTargets = new ArrayList<>();
                for (int i = 1; i <= Datastuff.getInstance().settings.getLives(); i++) {
                    possibleTargets.add(new ArrayList<>());
                }
                StringBuilder sb = new StringBuilder();
                sb.append("these are the people I picked targets from:");
                boolean addedTargets = false;
                for (Participant p : Datastuff.getInstance().participants.values()) {
                    if (p.isDead()) {
                        continue;
                    }
                    if (p.getParticipantId().equals(asker.getParticipantId())) {
                        continue;
                    }
                    if (p.getTeams().contains(team)) {
                        possibleTargets.get(p.getLives() - 1).add(p);
                        sb.append("\n").append(p.getLastKnownNickname()).append(", ").append(p.getLives());
                        if (p.getLives() == 1) {
                            sb.append(" life");
                        } else {
                            sb.append(" lives");
                        }
                        addedTargets = true;
                    }
                }
                int targetsFound = 0;
                for (int i = 0; i < possibleTargets.size(); ) {
                    ArrayList<Participant> temp = possibleTargets.get(i);
                    if (temp.size() == 0) {
                        possibleTargets.remove(temp);
                    } else {
                        targetsFound += temp.size();
                        i++;
                    }
                }
                int actualTargets = Integer.min(targetsFound, amount);
                if (!addedTargets) {
                    event.getChannel().sendMessage("... or I would, if there were available targets for you. Seems " +
                            "like everyone on that team is dead.").queue();
                    return;
                }
                if (actualTargets != amount) {
                    int finalAmount = amount;
                    event.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage("You requested " + finalAmount + " targets, but only " + actualTargets + " are available. Sending you the full list...")).queue();
                    StringBuilder stringy = new StringBuilder();
                    stringy.append("**TARGETS**");
                    for (ArrayList<Participant> possibleTarget : possibleTargets) {
                        for (Participant p : possibleTarget) {
                            stringy.append("\n").append(p.getLastKnownNickname());
                        }
                    }
                    sendChannelMessage(event.getUser().openPrivateChannel().complete(), stringy.toString());
                    return;
                }
                ArrayList<Participant> chosenTargets = new ArrayList<>();
                boolean conIsTarget = false;
                for (int j = 0; j < amount; j++) {
                    int targetList = 0;
                    for (int i = possibleTargets.size(); i > 1; i--) {
                        if (Datastuff.getInstance().random.nextDouble() > (double) (1 / 3) * ((actualTargets - possibleTargets.get(i - 1).size()) / actualTargets )) {
                            targetList = i - 1;
                            break;
                        }
                    }
                    ArrayList<Participant> targets = possibleTargets.get(targetList);
                    if (targets.size() == 1) {
                        conIsTarget = targets.get(0).getParticipantId().equals(Datastuff.CON);
                        chosenTargets.add(targets.get(0));
                        targets.remove(targets.get(0));
                        possibleTargets.remove(targetList);
                    } else {
                        Participant t = targets.get(Datastuff.getInstance().random.nextInt(possibleTargets.get(targetList).size()));
                        conIsTarget = t.getParticipantId().equals(Datastuff.CON) || conIsTarget;
                        chosenTargets.add(t);
                        targets.remove(t);
                    }
                }
                if (amount == 1) {
                    Participant target = chosenTargets.get(0);
                    if (target.getParticipantId().equals(Datastuff.SOL)) {
                        event.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage("I uh... I have " +
                                "to say it, don't I? But- What if I don't want to? \n" +
                                "*sigh* \n" +
                                "I don't have a choice. Your random target is...\n" +
                                "It's **" + target.getLastKnownNickname() + "**, alright? But heyheyheyy, c'mon, they're " +
                                "a little guy, they're just a little guyy, noo, and it's also their birthday, they're a " +
                                "little birthday boyy, so maybe don't? Maybe just leave them be, just this once?")).queue();
                    } else if (target.getParticipantId().equals(Datastuff.CON)) {
                        event.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage("Your random target is " +
                                "**" + target.getLastKnownNickname() + "**. You do not " +
                                "*have* to attack them, I just think it would be funny if you did :D\n\n" +
                                "... \n\nCon? Again? I thought I fixed that bug!")).queue();
                    } else {
                        if (member.getIdLong() == Datastuff.SOL) {
                            String people = sb.toString();
                            String reply = "Hiya Sol! Your random target is **" + target.getLastKnownNickname() +
                                    "**. You do not *have* to attack them, I just think it would be funny if you did :D " +
                                    "\nAlso, " + people;
                            System.out.println(reply);
                            sendChannelMessage(event.getUser().openPrivateChannel().complete(), reply);
                            return;
                        }
                        event.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage("Your random target is " +
                                "**" + target.getLastKnownNickname() + "**. You do not " +
                                "*have* to attack them, I just think it would be funny if you did :D")).queue();

                    }
                } else {
                    StringBuilder stringy = new StringBuilder();
                    StringBuilder overflow = new StringBuilder();
                    boolean overflowed = false;
                    stringy.append("Your random targets are ");
                    for (int i = 0; i < chosenTargets.size(); i++) {
                        if (i == chosenTargets.size() - 1) {
                            if (stringy.length() < 1950) {
                                stringy.append(" and **").append(chosenTargets.get(i).getLastKnownNickname()).append("**.");
                            } else {
                                overflowed = true;
                                overflow.append(" and **").append(chosenTargets.get(i).getLastKnownNickname()).append("**.");
                            }
                        } else if (i == 0) {
                            if (stringy.length() < 1950) {
                                stringy.append("**").append(chosenTargets.get(i).getLastKnownNickname()).append("**");
                            } else {
                                overflowed = true;
                                overflow.append("**").append(chosenTargets.get(i).getLastKnownNickname()).append("**");
                            }
                        } else {
                            if (stringy.length() < 1950) {
                                stringy.append(", **").append(chosenTargets.get(i).getLastKnownNickname()).append("**");
                            } else {
                                overflowed = true;
                                overflow.append(", **").append(chosenTargets.get(i).getLastKnownNickname()).append("**");
                            }
                        }
                    }
                    if (!overflowed && stringy.length() < 1930) {
                        stringy.append("\nYou do not *have* to attack them, I just think it would be funny if you did :D");
                    } else {
                        overflowed = true;
                        overflow.append("\nYou do not *have* to attack them, I just think it would be funny if you did :D");
                    }
                    if (conIsTarget) {
                        overflowed = true;
                        stringy.append("... \n\nCon? Again? I thought I fixed that bug!");
                    }
                    event.getUser().openPrivateChannel().complete().sendMessage(stringy.toString()).queue();
                    if (overflowed) {
                        event.getUser().openPrivateChannel().complete().sendMessage(overflow.toString()).queue();
                    }
                    return;
                }
            } else if (event.getName().equals("nullify")) {
                if (Datastuff.getInstance().settings.hasNoAdminPermission(event.getMember().getRoles())) {
                    warnAdmins(event);
                    return;
                }
                if (event.getSubcommandName() == null || (!event.getSubcommandName().equals("attack") && !event.getSubcommandName().equals("deflect"))) {
                    event.getHook().editOriginal("Please input a valid subcommand.").queue();
                    return;
                }
                LocalDateTime nu = LocalDateTime.now(ZoneOffset.UTC);
                if (event.getSubcommandName().equals("attack")) {
                    if (event.getOptions().size() != 2) {
                        event.getHook().editOriginal("Incorrect number of arguments. Please fill in both the attacker and the target " +
                                "and try again.").queue();
                        return;
                    }
                    Member attacker = event.getOptions().get(0).getAsMember();
                    Member target = event.getOptions().get(1).getAsMember();
                    if (attacker == null || target == null) {
                        event.getHook().editOriginal("One or more of these members does not exist. Please try again.").queue();
                        return;
                    }
                    boolean fromPast = false;
                    Attack attack = null;
                    if (Datastuff.getInstance().settings.isDeflect()) {
                        for (Attack a : Datastuff.getInstance().attacks) {
                            if (a.getAttacker() == attacker && a.getTarget() == target) {
                                attack = a;
                                break;
                            }
                        }
                        if (attack == null) {
                            for (int i = Datastuff.getInstance().pastAttacks.size() - 1; i >= 0; i--) {
                                Attack a = Datastuff.getInstance().pastAttacks.get(i);
                                if (a.getAttacker() == attacker && a.getTarget() == target) {
                                    attack = a;
                                    fromPast = true;
                                    break;
                                }
                            }
                        }
                    } else {
                        for (int i = Datastuff.getInstance().pastAttacks.size() - 1; i >= 0; i--) {
                            Attack a = Datastuff.getInstance().pastAttacks.get(i);
                            if (a.getAttacker() == attacker && a.getTarget() == target) {
                                attack = a;
                                fromPast = true;
                                break;
                            }
                        }
                    }
                    if (attack == null) {
                        event.getHook().editOriginal("An attack with these parameters could not be found. Please try again.").queue();
                        return;
                    } else {
                        Participant t = Datastuff.getInstance().participants.get(target.getIdLong());
                        if (t == null) {
                            t = Datastuff.getInstance().droppedParticipants.get(target.getIdLong());
                        }
                        if (t == null) {
                            event.getHook().editOriginal("I don't know how but somehow the target isn't a participant. Yo, Sol, " +
                                    "there's problems!").queue();
                            return;
                        }
                        Participant a = Datastuff.getInstance().participants.get(attacker.getIdLong());
                        if (a == null) {
                            a = Datastuff.getInstance().droppedParticipants.get(attacker.getIdLong());
                        }
                        if (a == null) {
                            event.getHook().editOriginal("I don't know how but somehow the attacker isn't a participant. Yo, Sol, " +
                                    "there's problems!").queue();
                            return;
                        }
                        if (Datastuff.getInstance().settings.isDeflect() && fromPast) {
                            Deflect deflect = null;
                            boolean found = false;
                            for (int i = Datastuff.getInstance().pastDeflects.size() - 1; i >= 0; i--) {
                                deflect = Datastuff.getInstance().pastDeflects.get(i);
                                if (deflect.getAttack().equals(attack)) {
                                    found = true;
                                    break;
                                }
                            }
                            if (found) {
                                deflect.nullify(isSameDay(nu, deflect.getTime()), true);
                                Member deflecter = guild.getMemberById(deflect.getDeflecter().getParticipantId());
                                if (deflecter != null) {
                                    Deflect finalDeflect = deflect;
                                    deflecter.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage(
                                            "An attack you deflected for " + target.getEffectiveName() + " was nullified, " +
                                                    "and as such, the deflect is no longer necessary. This means you now have " +
                                                    (Datastuff.getInstance().settings.getDailyDeflects() - finalDeflect.getDeflecter().getDailyDeflectCount()) +
                                                    " deflects left for today.")).queue();
                                }
                            }
                        }

                        if (attack.isTookLife()) {
                            guild.removeRoleFromMember(target,
                                    Datastuff.getInstance().roles.get(t.getLives())).queue();
                            t.increaseLives();
                            guild.addRoleToMember(target,
                                    Datastuff.getInstance().roles.get(t.getLives())).queue();
                            if (t.getLives() == 1 && isSameDay(nu, attack.getSuccessTime())) {
                                Datastuff.getInstance().dailyStats.decreaseDeaths();
                            }
                            a.takeKill(t.getParticipantId());
                            if (isSameDay(nu, attack.getSuccessTime())) {
                                Datastuff.getInstance().dailyStats.decreaseLivesLost();
                                a.takeDailyKill(t.getParticipantId());
                            }
                        }
                        a.decreaseAttackCount();
                        if (isSameDay(nu, attack.getTime())) {
                            Datastuff.getInstance().dailyStats.decreaseAttacks(a);
                            a.decreaseDailyAttackCount();
                        }
                        if (fromPast) {
                            Datastuff.getInstance().pastAttacks.remove(attack);
                        } else {
                            Datastuff.getInstance().attacks.remove(attack);
                            attack.getAttackHandle().cancel(true);
                        }
                        Datastuff.getInstance().nullifiedAttacks.add(attack);
                        Participant finalAttacker = a;
                        if (!attacker.getUser().isBot()) {
                            attacker.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage("Your attack " +
                                    "on " + target.getEffectiveName() + " was nullified by mod " + member.getEffectiveName() +
                                    ". " + (Datastuff.getInstance().settings.isAttack() ?
                                    "This means you now have " + (Datastuff.getInstance().settings.getDailyAttacks() - finalAttacker.getDailyAttackCount()) +
                                            " attacks left. " : "") + "For more information on why this happened, please contact the mods.")).queue();
                        }
                        if (!target.getUser().isBot()) {
                            target.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage("The attack on " +
                                    "you by " + attacker.getEffectiveName() + " was nullified by mod " + member.getEffectiveName() +
                                    ". For more information on why this happened, please contact the mods.")).queue();
                        }
                        event.getHook().editOriginal("Successfully nullified the attack. All effects associated with it are now null " +
                                "and void.").queue();
                        Datastuff.getInstance().toFile();
                    }
                } else if (event.getSubcommandName().equals("deflect")) {
                    if (event.getOptions().size() < 2 || event.getOptions().size() >= 4) {
                        event.getHook().editOriginal("Incorrect number of arguments. Please fill in at least the attacker and the " +
                                "defendee, then try again.").queue();
                        return;
                    }
                    Member attacker = event.getOptions().get(0).getAsMember();
                    Member defendee = event.getOptions().get(1).getAsMember();
                    Member defender;
                    if (event.getOptions().size() != 3) {
                        defender = defendee;
                    } else {
                        defender = event.getOptions().get(2).getAsMember();
                    }
                    if (attacker == null || defendee == null || defender == null) {
                        event.getHook().editOriginal("One or more of these members does not exist. Please try again.").queue();
                        return;
                    }
                    Deflect deflect = null;
                    for (int i = Datastuff.getInstance().pastDeflects.size() - 1; i >= 0; i--) {
                        Deflect deflectTemp = Datastuff.getInstance().pastDeflects.get(i);
                        if (!deflectTemp.getDeflecter().getParticipantId().equals(defender.getIdLong())) {
                            continue;
                        }
                        if (!deflectTemp.getAttack().getTargetId().equals(defendee.getIdLong()) || !deflectTemp.getAttack().getAttackerId().equals(attacker.getIdLong())) {
                            continue;
                        }
                        deflect = deflectTemp;
                    }
                    if (deflect == null) {
                        event.getHook().editOriginal("No deflect fitting these parameters could be found. Please try again.").queue();
                        return;
                    }
                    long timeLeft = deflect.nullify(isSameDay(nu, deflect.getTime()), false);
                    Deflect finalDeflect = deflect;
                    defender.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage(
                            "Your deflect for " + defendee.getEffectiveName() + " was nullified by mod " + member.getEffectiveName() + " ." +
                                    " This means you now have " + (Datastuff.getInstance().settings.getDailyDeflects() - finalDeflect.getDeflecter().getDailyDeflectCount()) +
                                    " deflects left for today. For more information as to why this happened, please " +
                                    "contact the mods.")).queue();
                    defendee.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage("The deflect " +
                            defender.getEffectiveName() + " made for you was nullified by mod " + member.getEffectiveName() +
                            ". This means " + attacker.getEffectiveName() + "'s attack is underway again. You have " + toHumanReadable(timeLeft, false) +
                            " to arrange another deflect. For more information on why this happened, please " +
                            "contact the mods.")).queue();
                    attacker.getUser().openPrivateChannel().flatMap(channel -> channel.sendMessage("The deflect " +
                            defender.getEffectiveName() + " made against your attack was nullified by mod " + member.getEffectiveName() +
                            ". This means your attack is underway again. It will hit in " + toHumanReadable(timeLeft, false) +
                            ". For more information on why this happened, please contact the mods.")).queue();
                    event.getHook().editOriginal("Successfully nullified the deflect. All effects associated with it are now null " +
                            "and void. The attack was **not** nullified, and will hit in " + toHumanReadable(timeLeft, false) + ".").queue();
                }
            } else if (event.getName().equals("dailies")) {
                if (!Datastuff.getInstance().settings.isDemiseActive()) {
                    event.getHook().editOriginal("Demise is not currently active. There is no attacking or deflecting to be done.").queue();
                    return;
                }
                Participant participant;
                if (event.getOptions().size() == 0) {
                    if (Datastuff.getInstance().participants.containsKey(member.getIdLong())) {
                        participant = Datastuff.getInstance().participants.get(member.getIdLong());
                        participant.setLastKnownNickname(member.getEffectiveName());
                    } else {
                        event.getHook().editOriginal("You are not participating in Demise. Your daily limits are 0 attacks and 0 deflects.").queue();
                        return;
                    }
                    String attackString;
                    String deflectString;
                    if (Datastuff.getInstance().settings.isAttack()) {
                        attackString =
                                "You have used " + participant.getDailyAttackCount() + "/" + Datastuff.getInstance().settings.getDailyAttacks() + " daily attacks.";
                    } else {
                        attackString = "The only limits to your attacks today are your own free time and energy.";
                    }
                    if (participant.getLives() == 0) {
                        deflectString = "You cannot deflect because you are dead.";
                    } else if (Datastuff.getInstance().settings.isDeflect()) {
                        deflectString =
                                "You have used " + participant.getDailyDeflectCount() + "/" + Datastuff.getInstance().settings.getDailyDeflects() + " daily deflects.";
                    } else {
                        deflectString = "You cannot deflect today.";
                    }
                    event.getHook().editOriginal(attackString + " " + deflectString).queue();
                } else {
                    Member target = event.getOptions().get(0).getAsMember();
                    if (target == null) {
                        event.getHook().editOriginal("This is not a valid participant, please try again.").queue();
                        return;
                    } else if (Datastuff.getInstance().participants.containsKey(target.getIdLong())) {
                        participant = Datastuff.getInstance().participants.get(target.getIdLong());
                        participant.setLastKnownNickname(target.getEffectiveName());
                    } else {
                        event.getHook().editOriginal(target.getEffectiveName() + " is not participating in Demise, and as such, they can neither attack nor deflect.").queue();
                        return;
                    }
                    
                    String attackString;
                    String deflectString;
                    if (Datastuff.getInstance().settings.isAttack()) {
                        attackString =
                                participant.getLastKnownNickname() + " has used " + participant.getDailyAttackCount() + "/" + Datastuff.getInstance().settings.getDailyAttacks() + " daily attacks.";
                    } else {
                        attackString = "The only limits to " + participant.getLastKnownNickname() +"'s' attacks today are their own free time and energy.";
                    }
                    if (participant.getLives() == 0) {
                        deflectString =  participant.getLastKnownNickname() + " cannot deflect because they are dead.";
                    } else if (Datastuff.getInstance().settings.isDeflect()) {
                        deflectString =
                                 participant.getLastKnownNickname() + " has used " + participant.getDailyDeflectCount() + "/" + Datastuff.getInstance().settings.getDailyDeflects() + " daily deflects.";
                    } else {
                        deflectString =  participant.getLastKnownNickname() + " cannot deflect today.";
                    }
                    event.getHook().editOriginal(attackString + " " + deflectString).queue();
                }
            } else if (event.getName().equals("stats")) {
                if (event.getOptions().size() == 0) {
                    if (Datastuff.getInstance().participants.containsKey(member.getIdLong())) {
                        Participant p = Datastuff.getInstance().participants.get(member.getIdLong());
                        p.setLastKnownNickname(member.getEffectiveName());
                        event.getHook().editOriginal("Your stats are the following:\n" + p.stats()).queue();
                    } else {
                        event.getHook().editOriginal("You are not participating in Demise, and as such, I don't have stats for you.").queue();
                    }
                    return;
                } else {
                    Member target = event.getOptions().get(0).getAsMember();
                    if (target == null) {
                        event.getHook().editOriginal("This is not a valid participant, please try again.").queue();
                        return;
                    } else if (Datastuff.getInstance().participants.containsKey(target.getIdLong())) {
                        Participant p = Datastuff.getInstance().participants.get(target.getIdLong());
                        p.setLastKnownNickname(target.getEffectiveName());
                        event.getHook().editOriginal(p.getLastKnownNickname() + "'s stats are the following:\n" + p.stats()).queue();
                        return;
                    } else {
                        event.getHook().editOriginal(target.getEffectiveName() + " is not participating in Demise, and as such, I don't " +
                                "have stats about them.").queue();
                        return;
                    }
                }
            } else if (event.getName().equals("teamstats")) {
                Role role = event.getOptions().get(0).getAsRole();
                if (!Datastuff.getInstance().teams.containsKey(role.getIdLong())) {
                    event.getHook().editOriginal(role.getName() + " is not a valid team role. Please try again.").queue();
                    return;
                }
                Team team = Datastuff.getInstance().teams.get(role.getIdLong());
                int livesLeft = 0;
                int attackCount = 0;
                int killCount = 0;
                int deflectCount = 0;
                for (Long mem : team.getMembers()) {
                    if (Datastuff.getInstance().participants.containsKey(mem)) {
                        Participant p = Datastuff.getInstance().participants.get(mem);
                        livesLeft += p.getLives();
                        attackCount += p.getAttackCount();
                        killCount += p.getKillCount();
                        deflectCount += p.getDeflectCount();
                    }
                }
                event.getHook().editOriginal(team.getTeamName() + "'s stats are the following:\n" + "Lives left: " + livesLeft + "\nAttacks made: " + attackCount + " (" + killCount + " " +
                "successful)\nDeflects made: " + deflectCount).queue();
                return;
            } else if (event.getName().equals("teammates")) {
                Member target = event.getOptions().get(0).getAsMember();
                if (target == null) {
                    event.getHook().editOriginal("This is not a valid participant, please try again.").queue();
                    return;
                } else if (Datastuff.getInstance().participants.containsKey(target.getIdLong())) {
                    Participant p = Datastuff.getInstance().participants.get(target.getIdLong());
                    p.setLastKnownNickname(target.getEffectiveName());
                    HashMap<Long, Participant> livingTeammates = new HashMap<>();
                    if (p.getTeams().size() == 0) {
                        event.getHook().editOriginal(p.getLastKnownNickname() + " is not in any teams.").queue();
                        return;
                    }
                    int deflectsLeft = 0;
                    for (Team team : p.getTeams()) {
                        for (Long mem : team.getMembers()) {
                            if (Datastuff.getInstance().participants.containsKey(mem)) {
                                Participant memb = Datastuff.getInstance().participants.get(mem);
                                if (!memb.isDead() && !livingTeammates.containsKey(mem)) {
                                    livingTeammates.put(mem, memb);
                                    deflectsLeft += (Datastuff.getInstance().settings.getDailyDeflects() - memb.getDailyDeflectCount());
                                }
                            }
                        }
                    }
                    livingTeammates.remove(p.getParticipantId());
                    if (member.getIdLong() == Datastuff.SOL) {
                        StringBuilder sb = new StringBuilder();
                        for (Participant name : livingTeammates.values()) {
                            sb.append("\n");
                            sb.append(name.getLastKnownNickname());
                        }
                        sendChannelMessage(event.getUser().openPrivateChannel().complete(), "Psst, Sol. " +
                                "Private info here. In total, teammates of " + p.getLastKnownNickname() + " and them " +
                                "themselves have " + deflectsLeft + " deflects left. The names of the teammates are as follows:" + sb);
                    }
                    event.getHook().editOriginal(p.getLastKnownNickname() + " has " + livingTeammates.size() + " living " + (livingTeammates.size() == 1 ? "teammate" : "teammates") + " " +
                            "left.").queue();
                    return;
                } else {
                    event.getHook().editOriginal(target.getEffectiveName() + " is not participating in Demise, and as such, they don't have" +
                            " a team.").queue();
                    return;
                }
            } else if (event.getName().equals("teamlookup")) {
                Role role = event.getOptions().get(0).getAsRole();
                if (!Datastuff.getInstance().teams.containsKey(role.getIdLong())) {
                    event.getHook().editOriginal(role.getName() + " is not a valid team role. Please try again.").queue();
                    return;
                }
                Team team = Datastuff.getInstance().teams.get(role.getIdLong());
                ArrayList<Team> safeTeams = new ArrayList<>(Datastuff.getInstance().teams.values());
                StringBuilder sb = new StringBuilder();
                for (Long mem : team.getMembers()) {
                    if (Datastuff.getInstance().participants.containsKey(mem)) {
                        Participant memb = Datastuff.getInstance().participants.get(mem);
                        sb.append("\n");
                        sb.append(memb.getLastKnownNickname());
                        for (Team t : memb.getTeams()) {
                            safeTeams.remove(t);
                        }
                    }
                }
                if (member.getIdLong() == Datastuff.SOL) {
                    StringBuilder stringBuilder = new StringBuilder();
                    if (safeTeams.size() == 0) {
                        stringBuilder.append("No teams without overlap found");
                    } else {
                        for (Team safeTeam : safeTeams) {
                            stringBuilder.append("\n");
                            stringBuilder.append(safeTeam.getTeamName());
                        }
                    }
                    sendChannelMessage(event.getUser().openPrivateChannel().complete(), "Psst, Sol. " +
                            "Private info here. The following teams have no overlap with the targeted team: " + stringBuilder);
                }
                if (team.getTeamName().equals(Datastuff.BLUE)) {
                sendEventReply(event, "```fix\n" + team.getTeamName() + " currently has the following active members: " + sb + "\n```");
                    return;
                } else if (team.getTeamName().equals(Datastuff.CROWN)) {
                    sendEventReply(event, team.getTeamName() + " currently has the following active members: " + sb);
                    if (member.getIdLong() == Datastuff.DAWN) {
                        event.getChannel().sendMessage("NOOOOOOOOOOOOOOOOO DA- Oh hi Dawn. Carry on.").queue();
                        return;
                    } else {
                        event.getChannel().sendMessage("NOOO " + member.getEffectiveName() + " DON'T NOOOO YOU'RE INVOKING THE CROWN'S IRE NOOOOOOOOOO DAWN WILL GET YOUR ASS!").queue();
                        return;
                    }
                }
                sendEventReply(event, team.getTeamName() + " currently has the following active members: " + sb);
                return;
            } else if (event.getName().equals("lifelookup")) {
                Role role = event.getOptions().get(0).getAsRole();
                if (!Datastuff.getInstance().roles.contains(role)) {
                    event.getHook().editOriginal(role.getName() + " is not a valid lives role. Please try again.").queue();
                    return;
                }
                int livesLeft = Datastuff.getInstance().roles.indexOf(role);
                StringBuilder sb = new StringBuilder();
                Datastuff.getInstance().participants.forEach( (key, value) -> {
                    if (value.getLives() == livesLeft) {
                        sb.append("\n");
                        sb.append(value.getLastKnownNickname());
                    }
                });
                sendEventReply(event, "These are the current people with lives role " + role.getName() + ": " + sb);
                return;
            } else if (event.getName().equals("leaderboard")) {
                if (!Datastuff.getInstance().settings.isDemiseActive()) {
                    event.getHook().editOriginal("Demise is not active, and as such, there is no leaderboard.").queue();
                    return;
                }
                ArrayList<Participant> leaderboard = new ArrayList<>(Datastuff.getInstance().participants.values());
                leaderboard.sort(Comparator.comparing(Participant::getKillCount).reversed()
                        .thenComparing(Participant::getAttackCount)
                        .thenComparing(Participant::getLastKnownNickname));
                int lbSize = Integer.min(leaderboard.size(), 10);
                StringBuilder sb = new StringBuilder();
                sb.append("**Leaderboard**");
                for (int i = 0; i < lbSize; i++) {
                    Participant p = leaderboard.get(i);
                    sb.append("\n");
                    sb.append(i + 1).append(": ");
                    sb.append(p.getLastKnownNickname());
                    sb.append(" *(").append(p.getKillCount());
                    sb.append(" ").append(p.getKillCount() == 1 ? "kill" : "kills").append(" with ").append(p.getAttackCount());
                    sb.append(" ").append(p.getAttackCount() == 1 ? "attack" : "attacks").append(")*");
                }
                event.getHook().editOriginal(sb.toString()).queue();
                return;
            } else if (event.getName().equals("kiss")) {
                Member target = event.getOptions().get(0).getAsMember();
                boolean platonic = event.getOptions().get(1).getAsBoolean();
                if (target == null) {
                    event.getHook().editOriginal("You can't kiss ghosts. Try again please.").queue();
                    return;
                } else if (target.getIdLong() == Datastuff.BOT) {
                    event.getHook().editOriginal(member.getEffectiveName() + " makes out sloppy style with Demisebot!" + (platonic ? " /p" : "")).queue();
                    return;
                } else {
                    event.getHook().editOriginal(member.getEffectiveName() + " gives " + target.getAsMention() +
                            " a kiss!" + (platonic ? " /p" : "")).queue();
                }
            } else if (event.getName().equals("kick")) {
                Member target = event.getOptions().get(0).getAsMember();
                boolean mean = event.getOptions().get(1).getAsBoolean();
                if (target == null) {
                    event.getHook().editOriginal("You can't kick ghosts. Try again please.").queue();
                    return;
                } else {
                    event.getHook().editOriginal(member.getEffectiveName() + " gives " + target.getAsMention() +
                            " a kick!" + (mean ? " (derogatory)" : " (affectionate)")).queue();
                }
            } else if (event.getName().equals("bite")) {
                Member target = event.getOptions().get(0).getAsMember();
                boolean mean = event.getOptions().get(1).getAsBoolean();
                if (target == null) {
                    event.getHook().editOriginal("You can't bite ghosts. Try again please.").queue();
                    return;
                } else {
                    event.getHook().editOriginal(member.getEffectiveName() + " bites " + target.getAsMention() +
                            "!" + (mean ? " (derogatory)" : " (affectionate)")).queue();
                }
            } else if (event.getName().equals("gaymeter")) {
                Member target = member;
                if (event.getOptions().size() == 1) {
                    target = event.getOptions().get(0).getAsMember();
                    if (target == null) {
                        event.getHook().editOriginal("The target you've supplied is not a valid target. Please try again.").queue();
                        return;
                    }
                }
                if (target.getIdLong() == Datastuff.JON) {
                    event.getHook().editOriginal(target.getAsMention() + " is gayer than everyone else combined.").queue();
                    return;
                }
                if (target.getIdLong() == Datastuff.BELLZ) {
                    event.getHook().editOriginal(target.getAsMention() + " is " + (Datastuff.getInstance().random.nextInt(201)-50) + "% gay!").queue();
                    return;
                }
                event.getHook().editOriginal(target.getAsMention() + " is " + Datastuff.getInstance().random.nextInt(101) + "% gay!").queue();
            } else if (event.getName().equals("teamlist")) {
                StringBuilder sb = new StringBuilder();
                sb.append("The full list of teams is as follows:");
                for (Team team : Datastuff.getInstance().teams.values()) {
                    sb.append("\n");
                    sb.append(team.getTeamName());
                }
                sendEventReply(event, sb.toString());
            } else if (event.getName().equals("openattacks")) {
                Datastuff.getInstance().attacks.sort( (a, b) -> { 
                    if (a.getAttackHandle() == null && b.getAttackHandle() == null) {
                        return 0;
                    } else if (a.getAttackHandle() == null) {
                        return -1;
                    } else if (b.getAttackHandle() == null) {
                        return 1;
                    }
                    return Long.compare(a.getAttackHandle().getDelay(TimeUnit.MILLISECONDS), b.getAttackHandle().getDelay(TimeUnit.MILLISECONDS));});
                Member target = member;
                Role deflectTeam = null;
                if (event.getOptions().size() == 1) {
                    target = event.getOptions().get(0).getAsMember();
                    if (target == null) {
                        try {
                            deflectTeam = event.getOptions().get(0).getAsRole();
                        } catch (IllegalStateException e) {
                        event.getHook().editOriginal("The attacker you've mentioned is not a valid deflecter. Please try again.").queue();
                        return;
                        }
                    }
                    if (target == null && deflectTeam == null) {
                        event.getHook().editOriginal("The attacker you've mentioned is not a valid deflecter. Please try again.").queue();
                        return;
                    } else if (target == null) {
                        if (!Datastuff.getInstance().teams.containsKey(deflectTeam.getIdLong())) {
                            event.getHook().editOriginal(deflectTeam.getName() + " is not a valid team role. Please try again.").queue();
                            return;
                        }
                    } else if (!Datastuff.getInstance().participants.containsKey(target.getIdLong())) {
                        event.getHook().editOriginal(target.getEffectiveName() + " is not a participant in Demise, and as such, cannot deflect.").queue();
                        return;

                    }
                }
                if (target == member && member.getIdLong() == Datastuff.LUKE) {
                    event.getHook().editOriginal("This is not the correct command to check your fridge. Use /fridgecheck for that.").queue();
                    return;
                }
                event.getHook().editOriginal("Finding open attacks...").queue();
                StringBuilder sb = new StringBuilder();
                ArrayList<String> attackStrings = new ArrayList<>();
                boolean attackAdded = false;
                if (deflectTeam != null) {
                    Team team = Datastuff.getInstance().teams.get(deflectTeam.getIdLong());
                    sb.append(team.getTeamName()).append(" has the following open attacks to deal with:");
                    for (Attack a : Datastuff.getInstance().attacks) {
                        if (team.getMembers().contains(a.getTargetId())) {
                            if (sb.length() > 1900) {
                                attackStrings.add(sb.toString());
                                sb.setLength(0);
                            }
                            sb.append("\nAttack by ");
                            if (a.getAttacker() == null ) {
                                sb.append(Datastuff.getInstance().droppedParticipants.get(a.getAttackerId()).getLastKnownNickname());
                            } else {
                                sb.append(a.getAttacker().getEffectiveName());
                            }
                            sb.append(" on ");
                            if (a.getTarget() == null ) {
                                sb.append(Datastuff.getInstance().droppedParticipants.get(a.getTargetId()).getLastKnownNickname());
                            } else {
                                sb.append(a.getTarget().getEffectiveName());
                            }
                            sb.append(", ");
                            sb.append(toHumanReadable(a.getAttackHandle().getDelay(TimeUnit.MILLISECONDS), member.getIdLong() == Datastuff.DAWN));
                            sb.append(" left.");
                            attackAdded = true;
                        }
                    }
                } else { 
                    Participant part = Datastuff.getInstance().participants.get(target.getIdLong());
                    if (target.equals(member)) {
                        sb.append("You have the following open attacks to deal with:");
                    } else {
                        sb.append(part.getLastKnownNickname()).append(" has the following open attacks to deal with:");
                    }
                    for (Attack a : Datastuff.getInstance().attacks) {
                        if (a.getTargetId().equals(target.getIdLong())) {if (sb.length() > 1900) {
                                attackStrings.add(sb.toString());
                                sb.setLength(0);
                            }
                            sb.append("\nAttack by ");
                            if (a.getAttacker() == null ) {
                                sb.append(Datastuff.getInstance().droppedParticipants.get(a.getAttackerId()).getLastKnownNickname());
                            } else {
                                sb.append(a.getAttacker().getEffectiveName());
                            }
                            sb.append(", ");
                            sb.append(toHumanReadable(a.getAttackHandle().getDelay(TimeUnit.MILLISECONDS), member.getIdLong() == Datastuff.DAWN));
                            sb.append(" left.");
                            attackAdded = true;
                        }
                    }
                }
                if (!attackAdded) {
                    sb.append("\nNone, how lucky.");
                }
                attackStrings.add(sb.toString());
                for (String as : attackStrings) {
                    event.getChannel().sendMessage(as).queue();
                }
            } else if (event.getName().equals("fridgecheck")) {
                Datastuff.getInstance().attacks.sort( (a, b) -> { 
                    if (a.getAttackHandle() == null && b.getAttackHandle() == null) {
                        return 0;
                    } else if (a.getAttackHandle() == null) {
                        return -1;
                    } else if (b.getAttackHandle() == null) {
                        return 1;
                    }
                    return Long.compare(a.getAttackHandle().getDelay(TimeUnit.MILLISECONDS), b.getAttackHandle().getDelay(TimeUnit.MILLISECONDS));});
                if (Datastuff.getInstance().participants.containsKey(Datastuff.LUKE)) {
                    Datastuff.getInstance().fridgechecks++;
                    event.getHook().editOriginal("Checking the fridge for the " + Datastuff.getInstance().fridgechecks + "th time...").queue();
                    StringBuilder sb = new StringBuilder();
                    ArrayList<String> attackStrings = new ArrayList<>();
                    sb.append("These are the current contents of Luke's fridge:");
                    boolean attackAdded = false;
                    for (Attack a : Datastuff.getInstance().attacks) {
                        if (a.getTargetId().equals(Datastuff.LUKE)) {
                            if (sb.length() > 1900) {
                                attackStrings.add(sb.toString());
                                sb.setLength(0);
                            }
                            sb.append("\n").append(Datastuff.getInstance().fridgeContents.get(Datastuff.getInstance().random.nextInt(Datastuff.getInstance().fridgeContents.size())));
                            sb.append(" (Attack by ");
                            if (a.getAttacker() == null ) {
                                sb.append(Datastuff.getInstance().droppedParticipants.get(a.getAttackerId()).getLastKnownNickname());
                            } else {
                                sb.append(a.getAttacker().getEffectiveName());
                            }
                            sb.append(", ");
                            sb.append(toHumanReadable(a.getAttackHandle().getDelay(TimeUnit.MILLISECONDS), member.getIdLong() == Datastuff.DAWN));
                            sb.append(" left)");
                            attackAdded = true;
                        }
                    }
                    if (!attackAdded) {
                        sb.append("\nNone, better get to restocking...");
                    }
                    attackStrings.add(sb.toString());
                    for (String as : attackStrings) {
                        event.getChannel().sendMessage(as).queue();
                    }
                } else {
                    event.getHook().editOriginal("Luke is not a participant in Demise, and as such, has no fridge.").queue();
                    return;
                }
            }  else if (event.getName().equals("myattacks")) {
                Datastuff.getInstance().attacks.sort( (a, b) -> { 
                    if (a.getAttackHandle() == null && b.getAttackHandle() == null) {
                        return 0;
                    } else if (a.getAttackHandle() == null) {
                        return -1;
                    } else if (b.getAttackHandle() == null) {
                        return 1;
                    }
                    return Long.compare(a.getAttackHandle().getDelay(TimeUnit.MILLISECONDS), b.getAttackHandle().getDelay(TimeUnit.MILLISECONDS));});
                Member attacker = member;
                Role attackTeam = null;
                if (event.getOptions().size() == 1) {
                    attacker = event.getOptions().get(0).getAsMember();
                    if (attacker == null) {
                        try {
                            attackTeam = event.getOptions().get(0).getAsRole();
                        } catch (IllegalStateException e) {
                        event.getHook().editOriginal("The attacker you've mentioned is not a valid deflecter. Please try again.").queue();
                        return;
                        }
                    }
                    if (attacker == null && attackTeam == null) {
                        event.getHook().editOriginal("The attacker you've mentioned is not a valid attacker. Please try again.").queue();
                        return;
                    } else if (attacker == null) {
                        if (!Datastuff.getInstance().teams.containsKey(attackTeam.getIdLong())) {
                            event.getHook().editOriginal(attackTeam.getName() + " is not a valid team role. Please try again.").queue();
                            return;
                        }
                    } else if (!Datastuff.getInstance().participants.containsKey(attacker.getIdLong())) {
                        event.getHook().editOriginal(attacker.getEffectiveName() + " is not a participant in Demise, and as such, cannot attack.").queue();
                        return;

                    }
                }

                
                event.getHook().editOriginal("Finding open attacks...").queue();
                StringBuilder sb = new StringBuilder();
                ArrayList<String> attackStrings = new ArrayList<>();
                boolean attackAdded = false;
                if (attackTeam != null) {
                    Team team = Datastuff.getInstance().teams.get(attackTeam.getIdLong());
                    sb.append(team.getTeamName()).append(" has the following open attacks that may still hit:");
                    
                    for (Attack a : Datastuff.getInstance().attacks) {
                        if (team.getMembers().contains(a.getAttackerId())) {
                            if (sb.length() > 1900) {
                                attackStrings.add(sb.toString());
                                sb.setLength(0);
                            }
                            sb.append("\nAttack by ");
                            if (a.getAttacker() == null ) {
                                sb.append(Datastuff.getInstance().droppedParticipants.get(a.getAttackerId()).getLastKnownNickname());
                            } else {
                                sb.append(a.getAttacker().getEffectiveName());
                            }
                            sb.append(" on ");
                            if (a.getTarget() == null ) {
                                sb.append(Datastuff.getInstance().droppedParticipants.get(a.getTargetId()).getLastKnownNickname());
                            } else {
                                sb.append(a.getTarget().getEffectiveName());
                            }
                            sb.append(", ");
                            sb.append(toHumanReadable(a.getAttackHandle().getDelay(TimeUnit.MILLISECONDS), member.getIdLong() == Datastuff.DAWN));
                            sb.append(" left.");
                            attackAdded = true;
                        }
                    }
                } else { 
                    Participant part = Datastuff.getInstance().participants.get(attacker.getIdLong());
                    if (attacker.equals(member)) {
                        sb.append("You have the following open attacks that may still hit:");
                    } else {
                        sb.append(part.getLastKnownNickname()).append(" has the following open attacks that may still hit:");
                    }
                    for (Attack a : Datastuff.getInstance().attacks) {
                        if (a.getAttackerId().equals(attacker.getIdLong())) {
                            if (sb.length() > 1900) {
                                attackStrings.add(sb.toString());
                                sb.setLength(0);
                            }
                            sb.append("\nAttack on ");
                            if (a.getTarget() == null ) {
                                sb.append(Datastuff.getInstance().droppedParticipants.get(a.getTargetId()).getLastKnownNickname());
                            } else {
                                sb.append(a.getTarget().getEffectiveName());
                            }
                            sb.append(", ");
                            sb.append(toHumanReadable(a.getAttackHandle().getDelay(TimeUnit.MILLISECONDS), member.getIdLong() == Datastuff.DAWN));
                            sb.append(" left.");
                            attackAdded = true;
                        }
                    }
                }
                if (!attackAdded) {
                    sb.append("\nNone, how sad. Get to stabbing!");
                }
                attackStrings.add(sb.toString());
                for (String as : attackStrings) {
                    event.getChannel().sendMessage(as).queue();
                }
            } else if (event.getName().equals("allopenattacks")) {
                Datastuff.getInstance().attacks.sort( (a, b) -> { 
                    if (a.getAttackHandle() == null && b.getAttackHandle() == null) {
                        return 0;
                    } else if (a.getAttackHandle() == null) {
                        return -1;
                    } else if (b.getAttackHandle() == null) {
                        return 1;
                    }
                    return Long.compare(a.getAttackHandle().getDelay(TimeUnit.MILLISECONDS), b.getAttackHandle().getDelay(TimeUnit.MILLISECONDS));});
                event.getHook().editOriginal("Getting all current attacks...").queue();
                StringBuilder sb = new StringBuilder();
                ArrayList<String> attackStrings = new ArrayList<>();
                sb.append("There are currently ").append(Datastuff.getInstance().attacks.size()).append(" open attacks:");
                boolean attackAdded = false;
                for (Attack a : Datastuff.getInstance().attacks) {
                    if (sb.length() > 1900) {
                        attackStrings.add(sb.toString());
                        sb.setLength(0);
                    }
                    sb.append("\n🗡️ ");
                    if (a.getAttacker() == null ) {
                        sb.append(Datastuff.getInstance().droppedParticipants.get(a.getAttackerId()).getLastKnownNickname());
                    } else {
                        sb.append(a.getAttacker().getEffectiveName());
                    }
                    sb.append(" 🛡️ ");                    
                    if (a.getTarget() == null ) {
                        sb.append(Datastuff.getInstance().droppedParticipants.get(a.getTargetId()).getLastKnownNickname());
                    } else {
                        sb.append(a.getTarget().getEffectiveName());
                    }
                    sb.append(", ");
                    sb.append(toHumanReadable(a.getAttackHandle().getDelay(TimeUnit.MILLISECONDS), member.getIdLong() == Datastuff.DAWN));
                    sb.append(" left.");
                    attackAdded = true;
                }
                if (!attackAdded) {
                    sb.append("\nNone, how lucky.");
                }
                attackStrings.add(sb.toString());
                for (String as : attackStrings) {
                event.getChannel().sendMessage(as).queue();
                }
            } else if (event.getName().equals("nextattacks")) {
                Datastuff.getInstance().attacks.sort( (a, b) -> { 
                    if (a.getAttackHandle() == null && b.getAttackHandle() == null) {
                        return 0;
                    } else if (a.getAttackHandle() == null) {
                        return -1;
                    } else if (b.getAttackHandle() == null) {
                        return 1;
                    }
                    return Long.compare(a.getAttackHandle().getDelay(TimeUnit.MILLISECONDS), b.getAttackHandle().getDelay(TimeUnit.MILLISECONDS));});
                StringBuilder sb = new StringBuilder();
                ArrayList<String> attackStrings = new ArrayList<>();
                sb.append("These people are closest to losing a life:");
                boolean attackAdded = false;
                int loopNumber = Math.min(10, Datastuff.getInstance().attacks.size());
                for (int i = 0; i < loopNumber; i++) {
                    Attack a = Datastuff.getInstance().attacks.get(i);
                    if (sb.length() > 1900) {
                        attackStrings.add(sb.toString());
                        sb.setLength(0);
                    }
                    sb.append("\n🗡️ ");
                    if (a.getAttacker() == null ) {
                        sb.append(Datastuff.getInstance().droppedParticipants.get(a.getAttackerId()).getLastKnownNickname());
                    } else {
                        sb.append(a.getAttacker().getEffectiveName());
                    }
                    sb.append(" 🛡️ ");                    
                    if (a.getTarget() == null ) {
                        sb.append(Datastuff.getInstance().droppedParticipants.get(a.getTargetId()).getLastKnownNickname());
                    } else {
                        sb.append(a.getTarget().getEffectiveName());
                    }
                    sb.append(", ");
                    sb.append(toHumanReadable(a.getAttackHandle().getDelay(TimeUnit.MILLISECONDS), member.getIdLong() == Datastuff.DAWN));
                    sb.append(" left.");
                    attackAdded = true;
                }
                if (!attackAdded) {
                    sb.append("\nNone, how lucky.");
                }
                attackStrings.add(sb.toString());
                for (String as : attackStrings) {
                event.getChannel().sendMessage(as).queue();
                }
            } else if (event.getName().equals("stateadd")) {
                if (Datastuff.getInstance().settings.hasNoAdminPermission(event.getMember().getRoles())) {
                    warnAdmins(event);
                } else {
                    OptionMapping mapping = event.getOption("state");
                    if (mapping == null) {
                        event.getHook().editOriginal("You didn't provide any arguments. Yay you.").queue();
                        return;
                    }
                    String state = mapping.getAsString();
                    if (state.equals("")) {
                        event.getHook().editOriginal("Please actually fill in a state.").queue();
                        return;
                    }
                    else if (Datastuff.getInstance().states.contains(state)) {
                        event.getHook().editOriginal("The state list already contains " + state + ". Try something more original.").queue();
                        return;
                    } else {
                        Datastuff.getInstance().states.add(state);
                        event.getHook().editOriginal("Successfully added the state of " + state).queue();
                    }
                }
            } else if (event.getName().equals("state")) {
                String state;
                if (Datastuff.getInstance().states.size() == 0) {
                    state = "causing a nullpointer";
                } else {
                    state = Datastuff.getInstance().states.get(Datastuff.getInstance().random.nextInt(Datastuff.getInstance().states.size()));
                }
                System.out.println("State tossed at caller: " + state);
                event.getHook().editOriginal("Your state is the following: \n" + state).queue();
            } else if (event.getName().equals("liststates")) {
                event.getHook().editOriginal("Getting all states...").queue();
                StringBuilder sb = new StringBuilder();
                ArrayList<String> stateList = new ArrayList<>();
                sb.append("These are all currently available states: \n");
                int i = 1;
                for (String state : Datastuff.getInstance().states) {
                    if (sb.length() < 1950) {
                        if (i != 1) sb.append(", ");
                        sb.append("**").append(i).append(":** ").append(state);
                        i++;
                    } else  {
                        stateList.add(sb.toString());
                        sb.setLength(0);
                        if (i != 1) sb.append(", ");
                        sb.append("**").append(i).append(":** ").append(state);
                        i++;
                    }
                }
                stateList.add(sb.toString());
                for (String states : stateList) {
                    event.getChannel().sendMessage(states).queue();
                }
            } else if (event.getName().equals("stateedit")) {
                if (Datastuff.getInstance().settings.hasNoAdminPermission(event.getMember().getRoles())) {
                    warnAdmins(event);
                } else {
                    int stateNumber = event.getOption("statenumber").getAsInt() - 1;
                    String newState = event.getOption("state").getAsString();
                    if (Datastuff.getInstance().states.size() <= stateNumber) {
                        event.getHook().editOriginal("Uh oh... I don't have that many states. Try a lower number, or double check with /liststates.").queue();
                        return;
                    } else if (stateNumber < 0) {
                        event.getHook().editOriginal("I don't do negative state numbers. Try a higher number, or double check with /liststates.").queue();
                        return;
                    } else if (newState.equals("")) {
                        event.getHook().editOriginal("Actually give me a new text for this state. Removing a state goes via /stateremove").queue();
                        return;
                    } else if (Datastuff.getInstance().states.contains(newState)) {
                        event.getHook().editOriginal("The state list already contains " + newState + ". Try something more original.").queue();
                        return;
                    }
                    String oldState = Datastuff.getInstance().states.get(stateNumber);
                    if (oldState.equals("") || oldState == null) {
                        event.getHook().editOriginal("No state with that number exists. Try a different number, or double check with /liststates.").queue();
                        return;
                    }
                    Datastuff.getInstance().states.set(stateNumber, newState);
                    event.getHook().editOriginal("Successfully changed state " + (stateNumber + 1) + " from '" + oldState + "' to '" + newState + "'.").queue();
                    Datastuff.getInstance().toFile();
                    return;
                }
            } else if (event.getName().equals("stateremove")) {
                if (Datastuff.getInstance().settings.hasNoAdminPermission(event.getMember().getRoles())) {
                    warnAdmins(event);
                } else {
                    int stateNumber = event.getOption("statenumber").getAsInt() - 1;
                    if (Datastuff.getInstance().states.size() <= stateNumber) {
                        event.getHook().editOriginal("Uh oh... I don't have that many states. Try a lower number, or double check with /liststates.").queue();
                        return;
                    } else if (stateNumber < 0) {
                        event.getHook().editOriginal("I don't do negative state numbers. Try a higher number, or double check with /liststates.").queue();
                        return;
                    }
                    String oldState = Datastuff.getInstance().states.get(stateNumber);
                    if (oldState.equals("") || oldState == null) {
                        event.getHook().editOriginal("No state with that number exists. Try a different number, or double check with /liststates.").queue();
                        return;
                    }
                    Datastuff.getInstance().states.remove(stateNumber);
                    event.getHook().editOriginal("Successfully removed state " + (stateNumber + 1) + " (" + oldState + ").").queue();
                    Datastuff.getInstance().toFile();
                    return;
                }
            } else if (event.getName().equals("fridgestuff")) {
                OptionMapping mapping = event.getOption("content");
                if (mapping == null) {
                    event.getHook().editOriginal("You didn't provide any arguments. Yay you.").queue();
                    return;
                }
                String content = mapping.getAsString();
                if (content.equals("")) {
                    event.getHook().editOriginal("Please actually fill in a state.").queue();
                    return;
                }
                else if (Datastuff.getInstance().fridgeContents.contains(content)) {
                    event.getHook().editOriginal("The fridge list already contains " + content + ". Try something more original.").queue();
                    return;
                } else {
                    Datastuff.getInstance().fridgeContents.add(content);
                    event.getHook().editOriginal("Successfully added " + content + " to Luke's fridge!").queue();
                }
            }
        }
        Datastuff.getInstance().toFile();
    }

    private void sendEventReply(@NonNull SlashCommandInteractionEvent event, @NonNull String reply) {
        if (reply.length() < 2000) {
            event.getHook().editOriginal(reply).queue();
        } else {
            int index;
            int dot = reply.indexOf('.', 1800);
            int newline = reply.indexOf("\n", 1800);
            if ((dot == -1 && newline == -1) || (dot > 2000 && newline > 2000) || (dot == -1 && newline > 2000) || (dot > 2000 && newline == -1)) {
                index = 2000;
            } else if (dot == -1 || dot > 2000) {
                index = newline;
            } else if (newline == -1 || newline > 2000) {
                index = dot;
            } else {
                index = Integer.min(dot, newline);
            }
            event.getHook().editOriginal(reply.substring(0, index)).queue();
            String rest = reply.substring(index);
            if (rest.length() < 2000) {
                event.getChannel().sendMessage(rest).queue();
                return;
            }
            while (rest.length() >= 2000) {
                dot = rest.indexOf('.', 1800);
                newline = rest.indexOf("\n", 1800);
                if ((dot == -1 && newline == -1) || (dot > 2000 && newline > 2000) || (dot == -1 && newline > 2000) || (dot > 2000 && newline == -1)) {
                    index = 2000;
                } else if (dot == -1 || dot > 2000) {
                    index = newline;
                } else if (newline == -1 || newline > 2000) {
                    index = dot;
                } else {
                    index = Integer.min(dot, newline);
                }
                event.getChannel().sendMessage(rest.substring(0, index)).queue();
                rest = rest.substring(index);
            }
            event.getChannel().sendMessage(rest).queue();
        }
    }

    private void sendChannelMessage(@NonNull MessageChannel channel, @NonNull String reply) {
        if (reply.length() < 2000) {
            channel.sendMessage(reply).queue();
        } else {
            int index;
            int dot = reply.indexOf('.', 1800);
            int newline = reply.indexOf("\n", 1800);
            if ((dot == -1 && newline == -1) || (dot > 2000 && newline > 2000) || (dot == -1 && newline > 2000) || (dot > 2000 && newline == -1)) {
                index = 2000;
            } else if (dot == -1 || dot > 2000) {
                index = newline;
            } else if (newline == -1 || newline > 2000) {
                index = dot;
            } else {
                index = Integer.min(dot, newline);
            }
            channel.sendMessage(reply.substring(0, index)).queue();
            String rest = reply.substring(index);
            if (rest.length() < 2000) {
                channel.sendMessage(rest).queue();
                return;
            }
            while (rest.length() >= 2000) {
                dot = rest.indexOf('.', 1800);
                newline = rest.indexOf("\n", 1800);
                if ((dot == -1 && newline == -1) || (dot > 2000 && newline > 2000) || (dot == -1 && newline > 2000) || (dot > 2000 && newline == -1)) {
                    index = 2000;
                } else if (dot == -1 || dot > 2000) {
                    index = newline;
                } else if (newline == -1 || newline > 2000) {
                    index = dot;
                } else {
                    index = Integer.min(dot, newline);
                }
                channel.sendMessage(rest.substring(0, index)).queue();
                rest = rest.substring(index);
            }
            channel.sendMessage(rest).queue();
        }
    }

    private String toHumanReadable(long millis, boolean isDawn) {
        Duration total = Duration.ofMillis(millis);
        if (isDawn) {
            return total.toString();
        }
        long days = total.toDays();
        long hours = total.toHoursPart();
        long minutes = total.toMinutesPart();
        long seconds = total.toSecondsPart();
        return String.format("%02d:%02d:%02d:%02d", days, hours, minutes, seconds);
    }

    private void removeParticipant(@NonNull SlashCommandInteractionEvent event, @NonNull Member volunteer) {
        Datastuff.getInstance().droppedParticipants.put(volunteer.getIdLong(),
                Datastuff.getInstance().participants.get(volunteer.getIdLong()));
        Datastuff.getInstance().participants.remove(volunteer.getIdLong());
        List<Role> roles = volunteer.getRoles();
        Guild guild = event.getGuild();
        if (guild == null) {
            return;
        }
        stripDemiseRoles(volunteer, roles, guild);
        Datastuff.getInstance().toFile();
    }

    private void stripDemiseRoles(Member member, List<Role> roles, Guild guild) {
        for (Role role : roles) {
            if (Datastuff.getInstance().roles.contains(role)) {
                guild.removeRoleFromMember(member, role).queue();
                continue;
            }
            if (Datastuff.getInstance().teams.containsKey(role.getIdLong())) {
                guild.removeRoleFromMember(member, role).queue();
            }

        }
    }

    private void stripLivesRoles(Member member, Guild guild) {
        List<Role> roles = member.getRoles();
        for (Role role : roles) {
            if (Datastuff.getInstance().roles.contains(role) && !role.getName().contains("The Brave")) {
                guild.removeRoleFromMember(member, role).queue();
            }
        }
    }

    private void updateLives(@NonNull SlashCommandInteractionEvent event, int lives, Participant p) {
        Guild guild = event.getGuild();
        if (guild == null) {
            return;
        }
        Member temp = guild.getMemberById(p.getParticipantId());
        if (p.getLives() > lives && temp != null) {
            event.getGuild().removeRoleFromMember(temp,
                    Datastuff.getInstance().roles.get(p.getLives())).queue();
            p.setLives(lives);
            event.getGuild().addRoleToMember(temp,
                    Datastuff.getInstance().roles.get(p.getLives())).queue();
            p.setLastKnownNickname(temp.getEffectiveName());
        }
        Datastuff.getInstance().toFile();
    }

    private Participant rejoin(Member volunteer, Guild guild) {
        Participant participant = Datastuff.getInstance().droppedParticipants.get(volunteer.getIdLong());
        guild.addRoleToMember(volunteer, Datastuff.getInstance().roles.get(participant.getLives())).queue();
        guild.addRoleToMember(volunteer, Datastuff.getInstance().roles.get(Datastuff.getInstance().roles.size() - 1)).queue();
        Datastuff.getInstance().participants.put(volunteer.getIdLong(), participant);
        Datastuff.getInstance().droppedParticipants.remove(volunteer.getIdLong());
        Datastuff.getInstance().toFile();
        if (participant.getTeams().size() > 0) {
            for (int i = 0; i < participant.getTeams().size(); ) {
                Team team = participant.getTeams().get(i);
                Role role = guild.getRoleById(team.getRoleId());
                if (role == null) {
                    participant.getTeams().remove(team);
                    team.getMembers().remove(participant.getParticipantId());
                    Datastuff.getInstance().settings.getModChannel().sendMessage("Heads up, mods! Something seems " +
                            "wrong with the role for team " + team.getTeamName() + ". Did someone remove it?").queue();
                    continue;
                }
                guild.addRoleToMember(volunteer, role).queue();
                i++;
            }
        }
        return participant;
    }

    private void warnAdmins(@NonNull SlashCommandInteractionEvent event) {
        if (event.getMember() == null) {
            System.err.println("Warning! Someone tried to call Demise commands without being a member.");
            event.getHook().editOriginal("Something went wrong. Please try again later.").queue();
        } else {
            System.err.println("Heads up, mods! " + event.getMember().getEffectiveName() + " (" + event.getMember().getAsMention() + ") " +
                    "tried to use an admin-only command (" + event.getName() + ")!");
            if (Datastuff.getInstance().settings.getModChannel() != null) {
                Datastuff.getInstance().settings.getModChannel().sendMessage("Heads up, mods! " + event.getMember().getEffectiveName() + " (" + event.getMember().getAsMention() + ") " +
                        "tried to use an admin-only command (" + event.getName() + ")!").queue();
            } else if (event.getGuild() != null && event.getGuild().getSystemChannel() != null) {
                event.getGuild().getSystemChannel().sendMessage("yo mods i wanna snitch on someone but you didn't set" +
                        " a mod channel... please do so using `/settings modchannel`.").queue();
            }
            event.getHook().editOriginal("You do not have the permission to use this command.").queue();
        }
    }

    private boolean teamcheck(Member defender, Member defendee) {
        Participant participant = Datastuff.getInstance().participants.get(defender.getIdLong());
        for (Team team : participant.getTeams()) {
            if (team.getMembers().contains(defendee.getIdLong())) {
                return true;
            }
        }
        Participant defend = Datastuff.getInstance().participants.get(defendee.getIdLong());
        for (Team team : defend.getTeams()) {
            if (team.getMembers().contains(defender.getIdLong())) {
                return true;
            }
        }
        for (Team team : defend.getTeams()) {
            for (Team team2 : participant.getTeams()) {
                if (team.equals(team2)) {
                    return true;
                }
            }
        }
        System.out.println(defend.getTeams());
        System.out.println(participant.getTeams());
        return false;
    }

    private boolean findInAttacks(Member target, Member attacker) {
        for (Attack attack : Datastuff.getInstance().attacks) {
            if (attack.getAttacker() == attacker && attack.getTarget() == target) {
                return true;
            }
        }
        return false;
    }

    private boolean isSameDay(LocalDateTime one, LocalDateTime two) {
        return one.truncatedTo(ChronoUnit.DAYS).equals(two.truncatedTo(ChronoUnit.DAYS));
    }

    @Override
    public void onGuildMemberRemove(@NonNull GuildMemberRemoveEvent event) {
        long id = event.getUser().getIdLong();
        if (Datastuff.getInstance().participants.containsKey(id) && Datastuff.DEMISESERVER == event.getGuild().getIdLong()) {
            Datastuff.getInstance().droppedParticipants.put(id, Datastuff.getInstance().participants.get(id));
            Datastuff.getInstance().participants.remove(id);
            Datastuff.getInstance().toFile();
            Datastuff.getInstance().settings.getModChannel().sendMessage("Removed " + event.getUser().getName() + " " +
                    "from Demise because they left the server. Run `/forcejoin [their @ here]` when they return to " +
                    "reinstate their roles.").queue();
            System.out.println("Removed " + event.getUser().getName() + " from Demise because they left the server.");
        }
    }

    @Override
    public void onGuildMemberUpdateNickname(@NonNull GuildMemberUpdateNicknameEvent event) {
        if (event.getGuild().equals(Datastuff.getInstance().fps)) {
            return;
        }
        long id = event.getMember().getIdLong();
        if (Datastuff.getInstance().participants.containsKey(id)) {
            Participant p = Datastuff.getInstance().participants.get(id);
            String last = p.getLastKnownNickname();
            p.setLastKnownNickname(event.getMember().getEffectiveName());
            System.out.println("[" + LocalDateTime.now(ZoneOffset.UTC) + "] - " + event.getUser().getName() + " changed last known nickname from " + last + " to " + p.getLastKnownNickname());
        }
    }

    @Override
    public void onRoleUpdateName(@NonNull RoleUpdateNameEvent event) {
        long id = event.getRole().getIdLong();
        if (Datastuff.getInstance().teams.containsKey(id)) {
            Team team = Datastuff.getInstance().teams.get(id);
            team.setTeamName(event.getNewName());
        }
    }

}