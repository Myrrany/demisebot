import java.util.HashMap;

public class HelpText {

    public static final String MORE_HELP = "An underlined command signifies that the command has subcommands.\n" +
            "Type /help <command> for more info on a command.\n";
    //Public service things
    static final String HEADER = "Demisebot is a Demise utility bot designed to do the administrative duties around " +
            "the game of Demise.";
    static final String FOOTER = "Arguments surrounded in angled brackets (<args>) are mandatory, while those surrounded in " +
            "square brackets ([args]) are optional. In either case, don't include the brackets. When an argument " +
            "refers to some server member, please @ mention them.";
    //General commands
    private static final String BUG = "**bug** - Sends a bugreport to the developer.\n";
    private static final String BUG_SPEC = "Sends a bugreport to the developer, along with your name so you can be contacted for further questions.";
    private static final String BUG_USE = "/bug <bugreport>";
    private static final String CREDITS = "**credits** - Tells you who made this bot.\n";
    private static final String CREDITS_SPEC = "Tells you who made this bot.\n";
    private static final String CREDITS_USE = "/credits";
    private static final String FEATURE = "**feature** - Sends a feature request to the developer.\n";
    private static final String FEATURE_SPEC = "Sends a feature request to the developer, along with your name so you can be contacted for further questions.";
    private static final String FEATURE_USE = "/feature <feature>";
    private static final String HELP = "**help** - Displays this message.\n";
    private static final String HELP_SPEC = "Displays the help message for the bot or for a specific command.";
    private static final String HELP_USE = "/help [command]";
    private static final String PING = "**ping** - Calculates the ping of this bot.\n";
    private static final String PING_SPEC = "Calculates the ping of this bot.";
    private static final String PING_USE = "/ping";

    //Participant commands
    private static final String ALLOPENATTACKS = "**allopenattacks** - Displays all ongoing attacks the participants of Demise need to deal with.\n";
    private static final String ALLOPENATTACKS_SPEC = "Displays a list of all ongoing attacks.";
    private static final String ALLOPENATTACKS_USE = "/allopenattacks";
    private static final String ATTACK = "**attack** - Places an attack on a specific target.\n";
    private static final String ATTACK_SPEC = "Places an attack on a specific target. Can only be used if both the " +
            "attacker and the target are players, and the attacker has not hit the daily attack cap yet. Dead people " +
            "can be attacked.\n" +
            "Usage notes:\n" +
            "`target` is the player to target with the attack.\n" +
            "`attacker` is the person you are placing the attack for. If no attacker is specified, defaults to the " +
            "user of the command.\n" +
            "`autohit` bypasses deflect settings and automatically lands the hit. Mod only.";
    private static final String ATTACK_USE = "/attack <target> [attacker] [autohit]";
    private static final String ATTACKCHECK = "**attackcheck** - Checks whether you can currently attack a specific " +
            "target.\n";
    private static final String ATTACKCHECK_SPEC = "Checks whether you can currently attack a specific target. If you " +
            "cannot attack this target, will tell you why.";
    private static final String ATTACKCHECK_USE = "/attackcheck <target>";
    private static final String DAILIES = "**dailies** - Displays the amount of attacks and/or deflects a player has " +
            "left.\n";
    private static final String DAILIES_SPEC = "Displays the amount of attacks and/or deflects a player has left " +
            "before hitting the daily caps. Also informs the player if no cap is in place.";
    private static final String DAILIES_USE = "/dailies";
    private static final String DEFLECT = "**deflect** - Deflects an attack.\n";
    private static final String DEFLECT_SPEC = "Deflects an attack. Can only be used if deflects are turned on and if " +
            "the user has deflects left that day. The only valid defendees are players the user shares at least one " +
            "team with.\n" +
            "Usage notes:\n" +
            "`attacker` is the player that made the attack that is to be deflected.\n" +
            "`defendee` is the teammate that the deflect is for. If no defendee is specified, defaults to the user of" +
            " the command.\n" +
            "`proxy` is the person you're proxying the deflect for. Mod only.";
    private static final String DEFLECT_USE = "/deflect <attacker> [defendee] [proxy]";
    private static final String GAYMETER = "**gaymeter** - Calculates how gay a user is. Based on meta-meta-science.\n";
    private static final String GAYMETER_SPEC = "Calculates how gay a user is. When no target is given, defaults to the user of the command. \n" +
            "**disclaimer:** this is a joke command, don't take the outcome too serious.";
    private static final String GAYMETER_USE = "/gaymeter [target]";
    private static final String JOIN = "**join** - Lets the user join Demise.\n";
    private static final String JOIN_SPEC = "Lets the user join Demise. Can only be used when Demise is not running. " +
            "See also `forcejoin`.";
    private static final String JOIN_USE = "/join";
    private static final String KISS = "**kiss** - Kisses a specific target.\n";
    private static final String KISS_SPEC = "Lets the user kiss another server member, both platonically and " +
            "not-quite-platonically.";
    private static final String KISS_USE = "/kiss <target> <platonic>";
    private static final String KICK = "**kick** - Kicks a specific target.\n";
    private static final String KICK_SPEC = "Lets the user kick another server member, both mean and " +
            "not-quite-mean.";
    private static final String KICK_USE = "/kick <target> <mean>";
    private static final String LEADERBOARD = "**leaderboard** - Shows the leaderboard of participants with the most " +
            "successful attacks.";
    private static final String LEADERBOARD_SPEC = "Shows the leaderboard of participants with the most successful " +
            "attacks. In case two participants have the same number of kills, the person with the least amount of " +
            "attacks overall is considered higher placed.";
    private static final String LEADERBOARD_USE = "/leaderboard";
    private static final String LEAVE = "**leave** - Lets the user leave Demise.\n";
    private static final String LEAVE_SPEC = "Lets the user leave Demise. Can be used at any time.";
    private static final String LEAVE_USE = "/leave";
    private static final String LISTSTATES = "**liststates** - Displays all possible states.\n";
    private static final String LISTSTATES_SPEC = "Displays a list of all possible states including a state number for easy editing.";
    private static final String LISTSTATES_USE = "/liststates";
    private static final String LIVES = "**lives** - Displays the amount of lives you or someone else has.\n";
    private static final String LIVES_SPEC = "Displays the amount of lives a specific player has. When no player is " +
            "@mentioned as `target`, it defaults to the person calling the command.";
    private static final String LIVES_USE = "/lives [target]";
    private static final String MASSATTACK = "**massattack** - Places attacks on multiple targets at once.\n";
    private static final String MASSATTACK_SPEC = "Places attacks on multiple targets at once. Can only be used if both the " +
            "attacker and the target are players, and the attacker has not hit the daily attack cap yet. Dead people " +
            "can be attacked. If a target cannot be attacked, other targets may still be.\n" +
            "Usage notes:\n" +
            "`targets` is the players to target with the attack. @ each of them seperately. Does not support `@everyone` or `@team`";
    private static final String MASSATTACK_USE = "/massattack <targets>";
    private static final String MASSDEFLECT = "**massdeflect** - Deflects attacks from multiple attackers at once.\n";
    private static final String MASSDEFLECT_SPEC = "Deflects attacks from multiple attackers at once. Can only be used if both the " +
            "attacker and the deflecter are players, and the deflecter has not hit the daily attack cap yet. Dead people " +
            "can't be deflect. If an attacker cannot be deflected, other attackers may still be.\n" +
            "Usage notes:\n" +
            "`attackers` is the players to deflect against. @ each of them seperately. Does not support `@everyone` or `@team`";
    private static final String MASSDEFLECT_USE = "/massdeflect <attackers>";
    private static final String MYATTACKS = "**myattacks** - Displays the ongoing attacks you or someone else caused.\n";
    private static final String MYATTACKS_SPEC = "Displays the ongoing attacks coming from a specific player. When no player is " +
            "@mentioned as `target`, it defaults to the person calling the command.";
    private static final String MYATTACKS_USE = "/myattacks [target]";
    private static final String NEXTATTACKS = "**nextattacks** - Displays the next ten people that will lose a life.\n";
    private static final String NEXTATTACKS_SPEC = "Displays the next ten people that will lose a life. May show less than ten people in the unlikely scenario there's less than ten people with attacks on them.";
    private static final String NEXTATTACKS_USE = "/nextattacks";
    private static final String OPENATTACKS = "**openattacks** - Displays the ongoing attacks you or someone else has to deal with.\n";
    private static final String OPENATTACKS_SPEC = "Displays the ongoing attacks against a specific player. When no player is " +
            "@mentioned as `target`, it defaults to the person calling the command.";
    private static final String OPENATTACKS_USE = "/openattacks [target]";
    private static final String RULES = "**rules** - Displays the rules of Demise.\n";
    private static final String RULES_SPEC = "Displays the rules of Demise.";
    private static final String RULES_USE = "/rules";
    private static final String STATS = "**stats** - Displays the stats of a participant.\n";
    private static final String STATS_SPEC = "Displays the stats of a participant. If no participant is given, " +
            "defaults to the user calling the command.";
    private static final String STATS_USE = "/stats [participant]";
    private static final String STATE = "**state** - Displays the state of a participant.\n";
    private static final String STATE_SPEC = "Displays the state of a participant.";
    private static final String STATE_USE = "/state";
    private static final String TARGET = "**target** - Supplies the user with a random target.\n";
    private static final String TARGET_SPEC = "Supplies the user with a random target. Players with more lives left " +
            "are more likely to be the target. Unless `friendlyfire` is set to `true`, teammates will not be the " +
            "target. If both `friendlyfire` and `onlyfriendlyfire` are set to `true`, only teammates will be the target. " +
            "If only `teamless` is set to `true`, only people without teams will be targeted. Multiple targets can be requested by setting the `amount` parameter.";
    private static final String TARGET_USE = "/target [friendlyfire] [onlyfriendlyfire] [teamless] [amount]";
    private static final String TEAMLIST = "**teamlist** - Displays a list of all teams currently in game.\n";
    private static final String TEAMLIST_SPEC = "Displays a list of all teams currently in game.";
    private static final String TEAMLIST_USE = "/teamlist";
    private static final String TEAMLOOKUP = "**teamlookup** - Gives a list of all members of a team.\n";
    private static final String TEAMLOOKUP_SPEC = "Gives a list of all members of a team.";
    private static final String TEAMLOOKUP_USE = "/teamlookup <team>";
    private static final String TEAMMATES = "**teammates** - Calculates how many unique living teammates a specific " +
            "participant has.\n";
    private static final String TEAMMATES_SPEC = "Calculates how many living teammates a specific participant has. " +
            "Each teammate is counted only once, even if they have more than one team in common.";
    private static final String TEAMMATES_USE = "/teammates <target>";
    private static final String TEAMTARGET = "**teamtarget** - Supplies the user with a random target from a specific team.\n";
    private static final String TEAMTARGET_SPEC = "Supplies the user with a random target from a specific team. Players with more lives left " +
            "are more likely to be the target. Multiple targets can be requested by setting the `amount` parameter.";
    private static final String TEAMTARGET_USE = "/target <team> [amount]";

    //Mod commands
    private static final String DEMISE = "__**demise**__ - Controls the flow of Demise.\n";
    private static final String DEMISE_SPEC = "Starts or stops Demise. Must be used with a subcommand. \nMod only.";
    private static final String DEMISE_USE = "/demise <subcommand>";
    private static final String DEMISE_START = "**demise start** - Starts Demise.\n";
    private static final String DEMISE_START_SPEC = "Starts Demise if it is not already started. \nMod only.";
    private static final String DEMISE_START_USE = "/demise start";
    private static final String DEMISE_STOP = "**demise stop** - Stops Demise.\n";
    private static final String DEMISE_STOP_SPEC = "Stops Demise if it is not already stopped. \nMod only.";
    private static final String DEMISE_STOP_USE = "/demise stop";
    private static final String FORCEJOIN = "**forcejoin** - Makes someone join the game of Demise.\n";
    private static final String FORCEJOIN_SPEC = "Lets a mod add a server member to the game of Demise, even when it " +
            "is already ongoing. If a game is ongoing, and the member has participated in the same game, they will " +
            "start out in the same situation as they left in, excluding daily attacks and/or deflects if a day has " +
            "passed.\nMod only.";
    private static final String FORCEJOIN_USE = "/forcejoin <member>";
    private static final String FORCELEAVE = "**forceleave** - Makes someone leave the game of Demise.\n";
    private static final String FORCELEAVE_SPEC = "Let's a mod kick a server member from the game of Demise. " +
            "Information such as amount of lives and teams is retained should this decision be reverted.\nMod only.";
    private static final String FORCELEAVE_USE = "/forceleave <member>";
    private static final String HARM = "**harm** - Takes a life from a Demise participant.\n";
    private static final String HARM_SPEC = "Takes a life from a specified Demise participant. Can kill someone.\nMod " +
            "only.";
    private static final String HARM_USE = "/harm <member>";
    private static final String HEAL = "**heal** - Gives a life to a Demise participant.\n";
    private static final String HEAL_SPEC = "Gives a life to a specified Demise participant. Can resurrect someone" +
            ".\nMod only.";
    private static final String HEAL_USE = "/heal <member>";
    private static final String MASSHARM = "**massharm** - Takes a life from multiple Demise participants.\n";
    private static final String MASSHARM_SPEC = "Takes a life from multiple specified Demise participants. Can kill " +
            "someone. The same person can be harmed multiple times in one go. To use, @ mention every participant you" +
            " want to target.\n" +
            "Does not support `@everyone` or `@team`. \nMod only.";
    private static final String MASSHARM_USE = "/massharm <member..>";
    private static final String MASSHEAL = "**massheal** - Gives a life to multiple Demise participants.\n";
    private static final String MASSHEAL_SPEC = "Gives a life to multiple specified Demise participants. Can resurrect" +
            " someone. The same person can be healed multiple times in one go. To use, @ mention every participant " +
            "you want to target.\n" +
            "Does not support `@everyone` or `@team`. \nMod only.";
    private static final String MASSHEAL_USE = "/massheal <member..>";
    private static final String NULLIFY = "__**nullify**__ - Nullifies an attack or deflect and its effects.\n";
    private static final String NULLIFY_SPEC = "Nullifies an attack or deflect, as well as all associated effects. " +
            "Must be used with a subcommand. \nMod only.";
    private static final String NULLIFY_USE = "/nullify <subcommand>";
    private static final String NULLIFY_ATTACK = "**attack** - Nullifies an attack and its effects.\n";
    private static final String NULLIFY_ATTACK_SPEC = "Nullifies an attack and its effects. If the attack took a life," +
            " the life is given back. If an attack limit is in place, an attack will be given back. If the attack was" +
            " deflected, the defender regains a daily deflect. All participants involved will get a DM that informs " +
            "them. \n" +
            "Usage notes: \n" +
            "This function only revokes the *last* attack that matches the given parameters. \n" +
            "`attacker` is the person that launched the attack. \n" +
            "`target` is the target of this attack. \nMod only.";
    private static final String NULLIFY_ATTACK_USE = "/nullify attack <attacker> <target>";
    private static final String NULLIFY_DEFLECT = "**deflect** - Nullifies a deflect and its effects.\n";
    private static final String NULLIFY_DEFLECT_SPEC = "Nullifies a deflect and its effects. The defender will " +
            "regain a daily deflect if applicable, and the attack is set back into motion with the amount of time it " +
            "had remaining when the deflect was posted. All participants involved will get a DM that informs them. \n" +
            "Usage notes: \n" +
            "This function only revokes the *last* deflect that matches the given parameters. \n" +
            "`attacker` is the person that launched the original attack. \n" +
            "`defendee` is the target of this attack, and the person that was defended.\n" +
            "`defender` is the person that posted the deflect. When left blank, the bot assumes it is the same as the" +
            " defendee. \nMod only.";
    private static final String NULLIFY_DEFLECT_USE = "/nullify deflect <attacker> <defendee> [defender]";
    private static final String SETTINGS = "__**settings**__ - Adjusts the settings of the game of Demise.\n";
    private static final String SETTINGS_SPEC = "Allows the alteration of most settings for Demise. Must be used with " +
            "a subcommand. \nMod only.";
    private static final String SETTINGS_USE = "/settings <subcommand>";
    private static final String SETTINGS_ATTACK = "**attack** - Toggles limited daily attacks.\n";
    private static final String SETTINGS_ATTACK_SPEC = "Toggles a daily attack limit on or off. Attacks made before " +
            "the attack limit is turned on are not counted for the sake of the limit. `true` to enable the limit, " +
            "`false` to disable it. See also `settings dailyattacks` and `settings maxattacks`.\nMod only.";
    private static final String SETTINGS_ATTACK_USE = "/settings attack <true|false>";
    private static final String SETTINGS_DAILYATTACKS = "**dailyattacks** - Changes the amount of attacks players can " +
            "make each day.\n";
    private static final String SETTINGS_DAILYATTACKS_SPEC = "Changes the amount of attacks players have each day. " +
            "Attacking dead players counts towards this cap. Requires an integer larger than 0. See also `settings " +
            "attack` and `settings maxattacks`.\nMod only.";
    private static final String SETTINGS_DAILYATTACKS_USE = "/settings dailyattacks <attacks>";
    private static final String SETTINGS_DAILYDEFLECTS = "**dailydeflects** - Changes the amount of deflects players " +
            "have each day.\n";
    private static final String SETTINGS_DAILYDEFLECTS_SPEC = "Changes the amount of deflects players have each day. " +
            "Requires an integer larger than or equal to 0. See also `settings deflect` and `settings deflecttimer`" +
            ".\nMod only.";
    private static final String SETTINGS_DAILYDEFLECTS_USE = "/settings dailydeflects <deflects>";
    private static final String SETTINGS_DAILYKILLS = "**dailykills** - Changes the daily amount of successful attacks a player can make on a target\n";
    private static final String SETTINGS_DAILYKILLS_SPEC = "Changes the daily amount of successful attacks a player can make on a target. " +
            "Requires an integer larger than or equal to 0. See also `settings maxattacks` and `settings dailyattacks`" +
            ".\nMod only.";
    private static final String SETTINGS_DAILYKILLS_USE = "/settings dailykills <kills>";
    private static final String SETTINGS_DEFLECT = "**deflect** - Toggles whether players can deflect attacks.\n";
    private static final String SETTINGS_DEFLECT_SPEC = "Toggles whether players can deflect attacks. `true` enables " +
            "deflects, `false` disables them. See also `settings dailydeflects` and `settings deflecttimer`.\nMod " +
            "only.";
    private static final String SETTINGS_DEFLECT_USE = "/settings deflect <true|false>";
    private static final String SETTINGS_DEFLECTTIMER = "**deflecttimer** - Changes the time players have to deflect.\n";
    private static final String SETTINGS_DEFLECTTIMER_SPEC = "Changes the time players have to deflect. Does not " +
            "standardly update attacks in progress, but can do so if the `force` argument is set to 'true'. Not setting" +
            " this argument defaults it to 'false'. The `deflecttime` argument needs input in the ISO-8601 duration " +
            "format `PnDTnHnMn.nS`. Let Sol know if you need help with this. See also `settings dailydeflects` and " +
            "`settings deflect`.\nMod only.";
    private static final String SETTINGS_DEFLECTTIMER_USE = "/settings deflecttimer <deflecttime> [force]";
    private static final String SETTINGS_DEVCHANNEL = "**devchannel** - Sets the current channel to be the dev channel" +
            " for Demisebot.\n";
    private static final String SETTINGS_DEVCHANNEL_SPEC = "Sets the current channel to be the dev channel for " +
            "Demisebot. This is where bugreports are sent to. As such, Sol kindly requests the mods not to use this " +
            "command without prior conversation.\nMod only.";
    private static final String SETTINGS_DEVCHANNEL_USE = "/settings devchannel";
    private static final String SETTINGS_HEWWO = "**hewwo** - Sets the current channel to be the bootup channel.\n";
    private static final String SETTINGS_HEWWO_SPEC = "Sets the current channel to be the bootup channel for " +
            "Demisebot. This is the channel Demisebot will use to say hewwo." +
            ".\nMod only.";
    private static final String SETTINGS_HEWWO_USE = "/settings hewwo";
    private static final String SETTINGS_RULESCHANNEL = "**ruleschannel** - Sets the current channel to be the channel that has the rules.\n";
    private static final String SETTINGS_RULESCHANNEL_SPEC = "Sets the current channel to be the channel that has the rules for " +
            "Demise. This is the channel Demisebot will point to when asked about the rules." +
            ".\nMod only.";
    private static final String SETTINGS_RULESCHANNEL_USE = "/settings ruleschannel";
    private static final String SETTINGS_LIVES = "**lives** - Changes the maximum amount of lives players can have.\n";
    private static final String SETTINGS_LIVES_SPEC = "Changes the maximum amount of lives players can have. Only " +
            "shifts the maximum amount, does not heal players to this new maximum. Before use, make sure the proper " +
            "lives roles are available for the bot to grab. These roles should follow the `[number] lives` format, " +
            "such as `2 lives`. The only exception are the `1 life` role and the `Deadquarters` role.\n Mod only.";
    private static final String SETTINGS_LIVES_USE = "/settings lives <lives>";
    private static final String SETTINGS_MAXATTACKS = "**maxattacks** - Sets the maximal amount of successful attacks " +
            "from one player on another player.\n";
    private static final String SETTINGS_MAXATTACKS_SPEC = "Sets the maximal amount of successful attacks one player " +
            "can make on another player. Attacks on already dead players do not count towards this cap. See also " +
            "`settings attack` and `settings dailyattacks`.\nMod only.";
    private static final String SETTINGS_MAXATTACKS_USE = "/settings maxattacks <attacks>";
    private static final String SETTINGS_MAXTEAMS = "**maxteams** - Sets the maximal amount of teams a player can be " +
            "in.\n";
    private static final String SETTINGS_MAXTEAMS_SPEC = "Sets the maximal amount of teams a player can be in. " +
            "Deadquarters does not count as a team for the purpose of this cap. Needs to be at least 0.\nMod only.";
    private static final String SETTINGS_MAXTEAMS_USE = "/settings maxteams <teams>";
    private static final String SETTINGS_MODCHANNEL = "**modchannel** - Sets the current channel to be the mod " +
            "channel for Demisebot.\n";
    private static final String SETTINGS_MODCHANNEL_SPEC = "Sets the current channel to be the mod channel for " +
            "Demisebot. This is the channel Demisebot will use if it needs to notify mods of something happening" +
            ".\nMod only.";
    private static final String SETTINGS_MODCHANNEL_USE = "";
    private static final String SETTINGS_NEWSCHANNEL = "**newschannel** - Sets the current channel to be the news " +
            "channel for Demisebot.\n";
    private static final String SETTINGS_NEWSCHANNEL_SPEC = "Sets the current channel to be the news channel for " +
            "Demisebot. This is the channel daily updates will be sent in, as well as death and/or revive messages" +
            ".\nMod only.";
    private static final String SETTINGS_NEWSCHANNEL_USE = "/settings newschannel";
    private static final String SETTINGS_RULES = "**rules** - Changes the rules of Demise.\n";
    private static final String SETTINGS_RULES_SPEC = "Changes the rules of Demise on a social level. Does *not* " +
            "automatically change the settings. See also `rules`.\n Mod only.";
    private static final String SETTINGS_RULES_USE = "/settings rules <rules>";
    private static final String SETTINGS_SHOW = "**show** - Shows an overview of the current settings.\n";
    private static final String SETTINGS_SHOW_SPEC = "Shows an overview of the current settings.\nMod only.";
    private static final String SETTINGS_SHOW_USE = "/settings show";
    private static final String STATEADD = "**stateadd** - Adds a new state to the list of states.\n";
    private static final String STATEADD_SPEC = "Adds a new state to the list of states.\nMod only.";
    private static final String STATEADD_USE = "/stateadd <state>";
    private static final String STATEEDIT = "**stateedit** - Edits a state.";
    private static final String STATEEDIT_SPEC = "Edits a state, using the number of that state. State numbers can be found using /liststates.\nMod only.";
    private static final String STATEEDIT_USE = "/stateedit <statenumber> <state>";
    private static final String STATEREMOVE = "**stateremove** - Removes a state from the list.\n";
    private static final String STATEREMOVE_SPEC = "Remove a state from the list, using the number of that state. State numbers can be found using /liststates.\nMod only.";
    private static final String STATEREMOVE_USE = "/stateremove <statenumber>";
    private static final String TEAM = "__**team**__ - Handles team administration for Demise.\n";
    private static final String TEAM_SPEC = "Contains all commands related to team creation, disbanding, assignment, " +
            "and unassignment. Must be used with a subcommand.\nMod only.";
    private static final String TEAM_USE = "/team <subcommand>";
    private static final String TEAM_ASSIGN = "**assign** - Assigns a participant to a team.\n";
    private static final String TEAM_ASSIGN_SPEC = "Assigns a specific participant to a specific team. Both the " +
            "participant and the team role must be @ mentioned for this command to work. The participant will " +
            "automatically gain the team role.\nMod only.";
    private static final String TEAM_ASSIGN_USE = "/team assign <participant> <team>";
    private static final String TEAM_DISBAND = "**disband** - Disbands a team.\n";
    private static final String TEAM_DISBAND_SPEC = "Disbands a specific team and removes the role from all registered" +
            " team members. Does *not* remove the role from the server.\nMod only.";
    private static final String TEAM_DISBAND_USE = "/team disband <team>";
    private static final String TEAM_FIX = "**fix** - Repairs a team when teammembers aren't recognised.\n";
    private static final String TEAM_FIX_SPEC = "Repairs a team by @ mentioning the role. Useful when the bot complains " +
            "about two people that are in the same team not being in the same team.";
    private static final String TEAM_FIX_USE = "/team fix <team>";
    private static final String TEAM_MASSASSIGN = "**massassign** - Assigns multiple participants to a team.\n";
    private static final String TEAM_MASSASSIGN_SPEC = "Assigns specific participants to a specific team. Both the " +
            "participants and the team role must be @ mentioned for this command to work. The participants will " +
            "automatically gain the team role.\nMod only.";
    private static final String TEAM_MASSASSIGN_USE = "/team massassign <team> <participant..>";
    private static final String TEAM_REGISTER = "**register** - Registers a new team.\n";
    private static final String TEAM_REGISTER_SPEC = "Registers a new team by @ mentioning the role. Does *not* create" +
            " a new role, this should be done prior to registration.\nMod only.";
    private static final String TEAM_REGISTER_USE = "/team register <team>";
    private static final String TEAM_UNASSIGN = "**unassign** - Unassigns a participant from a team.\n";
    private static final String TEAM_UNASSIGN_SPEC = "Removes a specific participant from a specific team. Both the " +
            "participant and the team role must be @ mentioned for this command to work. The participant will " +
            "automatically lose the team role.\nMod only.";
    private static final String TEAM_UNASSIGN_USE = "/team unassign <participant> <team>";

    static void loadHelpText() {
        HashMap<String, CommandHelp> helpText = new HashMap<>();
        //General commands
        CommandHelp ch = new CommandHelp("bug", BUG, BUG_SPEC, BUG_USE, false, CommandCategory.GENERAL);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("credits", CREDITS, CREDITS_SPEC, CREDITS_USE, false, CommandCategory.GENERAL);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("feature", FEATURE, FEATURE_SPEC, FEATURE_USE, false, CommandCategory.GENERAL);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("help", HELP, HELP_SPEC, HELP_USE, false, CommandCategory.GENERAL);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("ping", PING, PING_SPEC, PING_USE, false, CommandCategory.GENERAL);
        helpText.put(ch.getName(), ch);
        //Player commands
        ch = new CommandHelp("allopenattacks", ALLOPENATTACKS, ALLOPENATTACKS_SPEC, ALLOPENATTACKS_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("attack", ATTACK, ATTACK_SPEC, ATTACK_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("attackcheck", ATTACKCHECK, ATTACKCHECK_SPEC, ATTACKCHECK_USE, false,
                CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("dailies", DAILIES, DAILIES_SPEC, DAILIES_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("deflect", DEFLECT, DEFLECT_SPEC, DEFLECT_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("gaymeter", GAYMETER, GAYMETER_SPEC, GAYMETER_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("join", JOIN, JOIN_SPEC, JOIN_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("kick", KICK, KICK_SPEC, KICK_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("kiss", KISS, KISS_SPEC, KISS_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("leaderboard", LEADERBOARD, LEADERBOARD_SPEC, LEADERBOARD_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("leave", LEAVE, LEAVE_SPEC, LEAVE_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("liststates", LISTSTATES, LISTSTATES_SPEC, LISTSTATES_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("lives", LIVES, LIVES_SPEC, LIVES_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("massattack", MASSATTACK, MASSATTACK_SPEC, MASSATTACK_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("massdeflect", MASSDEFLECT, MASSDEFLECT_SPEC, MASSDEFLECT_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("myattacks", MYATTACKS, MYATTACKS_SPEC, MYATTACKS_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("nextattacks", NEXTATTACKS, NEXTATTACKS_SPEC, NEXTATTACKS_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("openattacks", OPENATTACKS, OPENATTACKS_SPEC, OPENATTACKS_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("rules", RULES, RULES_SPEC, RULES_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("stats", STATS, STATS_SPEC, STATS_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("state", STATE, STATE_SPEC, STATE_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("target", TARGET, TARGET_SPEC, TARGET_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("teamlist", TEAMLIST, TEAMLIST_SPEC, TEAMLIST_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("teamlookup", TEAMLOOKUP, TEAMLOOKUP_SPEC, TEAMLOOKUP_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("teammates", TEAMMATES, TEAMMATES_SPEC, TEAMMATES_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("teamtarget", TEAMTARGET, TEAMTARGET_SPEC, TEAMTARGET_USE, false, CommandCategory.PLAYER);
        helpText.put(ch.getName(), ch);
        //Mod commands
        ch = new CommandHelp("demise", DEMISE, DEMISE_SPEC, DEMISE_USE, true, CommandCategory.MOD);
        helpText.put(ch.getName(), ch);
        SubCommandHelp sch = new SubCommandHelp("demise start", DEMISE_START, DEMISE_START_SPEC, DEMISE_START_USE,
                ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("demise stop", DEMISE_STOP, DEMISE_STOP_SPEC, DEMISE_STOP_USE,
                ch);
        helpText.put(sch.getName(), sch);
        ch = new CommandHelp("forcejoin", FORCEJOIN, FORCEJOIN_SPEC, FORCEJOIN_USE, false, CommandCategory.MOD);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("forceleave", FORCELEAVE, FORCELEAVE_SPEC, FORCELEAVE_USE, false, CommandCategory.MOD);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("harm", HARM, HARM_SPEC, HARM_USE, false, CommandCategory.MOD);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("heal", HEAL, HEAL_SPEC, HEAL_USE, false, CommandCategory.MOD);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("massharm", MASSHARM, MASSHARM_SPEC, MASSHARM_USE, false, CommandCategory.MOD);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("massheal", MASSHEAL, MASSHEAL_SPEC, MASSHEAL_USE, false, CommandCategory.MOD);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("nullify", NULLIFY, NULLIFY_SPEC, NULLIFY_USE, true, CommandCategory.MOD);
        helpText.put(ch.getName(), ch);
        sch = new SubCommandHelp("nullify attack", NULLIFY_ATTACK, NULLIFY_ATTACK_SPEC, NULLIFY_ATTACK_USE,
                ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("nullify deflect", NULLIFY_DEFLECT, NULLIFY_DEFLECT_SPEC, NULLIFY_DEFLECT_USE,
                ch);
        helpText.put(sch.getName(), sch);
        ch = new CommandHelp("settings", SETTINGS, SETTINGS_SPEC, SETTINGS_USE, true, CommandCategory.MOD);
        helpText.put(ch.getName(), ch);
        sch = new SubCommandHelp("settings attack", SETTINGS_ATTACK, SETTINGS_ATTACK_SPEC, SETTINGS_ATTACK_USE,
                ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings dailyattacks", SETTINGS_DAILYATTACKS, SETTINGS_DAILYATTACKS_SPEC, SETTINGS_DAILYATTACKS_USE,
                ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings dailydeflects", SETTINGS_DAILYDEFLECTS, SETTINGS_DAILYDEFLECTS_SPEC, SETTINGS_DAILYDEFLECTS_USE,
                ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings dailykills", SETTINGS_DAILYKILLS, SETTINGS_DAILYKILLS_SPEC, SETTINGS_DAILYKILLS_USE,
                ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings deflect", SETTINGS_DEFLECT, SETTINGS_DEFLECT_SPEC, SETTINGS_DEFLECT_USE,
                ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings deflecttimer", SETTINGS_DEFLECTTIMER, SETTINGS_DEFLECTTIMER_SPEC, SETTINGS_DEFLECTTIMER_USE,
                ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings devchannel", SETTINGS_DEVCHANNEL, SETTINGS_DEVCHANNEL_SPEC,
                SETTINGS_DEVCHANNEL_USE, ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings hewwo", SETTINGS_HEWWO, SETTINGS_HEWWO_SPEC,
                SETTINGS_HEWWO_USE, ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings lives", SETTINGS_LIVES, SETTINGS_LIVES_SPEC, SETTINGS_LIVES_USE, ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings maxattacks", SETTINGS_MAXATTACKS, SETTINGS_MAXATTACKS_SPEC, SETTINGS_MAXATTACKS_USE, ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings maxteams", SETTINGS_MAXTEAMS, SETTINGS_MAXTEAMS_SPEC, SETTINGS_MAXTEAMS_USE, ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings modchannel", SETTINGS_MODCHANNEL, SETTINGS_MODCHANNEL_SPEC, SETTINGS_MODCHANNEL_USE, ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings newschannel", SETTINGS_NEWSCHANNEL, SETTINGS_NEWSCHANNEL_SPEC, SETTINGS_NEWSCHANNEL_USE, ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings rules", SETTINGS_RULES, SETTINGS_RULES_SPEC, SETTINGS_RULES_USE, ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings ruleschannel", SETTINGS_RULESCHANNEL, SETTINGS_RULESCHANNEL_SPEC, SETTINGS_RULESCHANNEL_USE, ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("settings show", SETTINGS_SHOW, SETTINGS_SHOW_SPEC, SETTINGS_SHOW_USE, ch);
        helpText.put(sch.getName(), sch);
        ch = new CommandHelp("stateadd", STATEADD, STATEADD_SPEC, STATEADD_USE, false, CommandCategory.MOD);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("stateedit", STATEEDIT, STATEEDIT_SPEC, STATEEDIT_USE, false, CommandCategory.MOD);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("stateremove", STATEREMOVE, STATEREMOVE_SPEC, STATEREMOVE_USE, false, CommandCategory.MOD);
        helpText.put(ch.getName(), ch);
        ch = new CommandHelp("team", TEAM, TEAM_SPEC, TEAM_USE, true, CommandCategory.MOD);
        helpText.put(ch.getName(), ch);
        sch = new SubCommandHelp("team assign", TEAM_ASSIGN, TEAM_ASSIGN_SPEC, TEAM_ASSIGN_USE,
                ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("team disband", TEAM_DISBAND, TEAM_DISBAND_SPEC, TEAM_DISBAND_USE,
                ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("team fix", TEAM_FIX, TEAM_FIX_SPEC, TEAM_FIX_USE,
                ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("team massassign", TEAM_MASSASSIGN, TEAM_MASSASSIGN_SPEC, TEAM_MASSASSIGN_USE,
                ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("team register", TEAM_REGISTER, TEAM_REGISTER_SPEC, TEAM_REGISTER_USE,
                ch);
        helpText.put(sch.getName(), sch);
        sch = new SubCommandHelp("team unassign", TEAM_UNASSIGN, TEAM_UNASSIGN_SPEC, TEAM_UNASSIGN_USE,
                ch);
        helpText.put(sch.getName(), sch);
        Datastuff.getInstance().helpText = helpText;
        Datastuff.getInstance().toFile();
    }
}