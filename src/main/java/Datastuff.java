import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.interactions.commands.Command;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public class Datastuff {

    public static final String HOST = "Event Hosts";
    public static final String CYBER = "CyberMaster";
    public static final String DEMMOD = "Demise Mod";
    static final Long DEMISESERVER = 1445922059904487519L;
    static final Long FPS = 701715559993180210L;
    // static final Long DEMISESERVER = FPS;
    static final Long SPHOR = 240653903249539074L;
    static final Long LUCKY = 669724660169965616L;
    static final Long SOL = 230421956657283082L;
    static final Long EMRYS = 183626419090227202L;
    static final Long SAEGA = 137645662454939648L;
    static final Long JON = 301376293608488971L;
    static final Long BOT = 862323309769392159L;
    static final Long BELLZ = 507629275961229314L;
    static final Long CON = 494338119869399042L;
    static final String RICK = "https://www.youtube.com/watch?v=dQw4w9WgXcQ";
    static final String CROWN = "The Crown";
    static final String BLUE = "BlueCrew™️";
    static final Long LUKE = 891441679301742622L;
    static final Long DAWN = 173650061488685057L;

        // Filename
    private static final String CONFIGFILE = "data.json";
    transient static ScheduledExecutorService SCHEDULER = Executors.newScheduledThreadPool(1);
    private static Datastuff instance;
    final Random random = new Random();
    
    // Put data here
    ArrayList<Attack> attacks;
    DemiseSettings settings;
    final transient HashMap<Long, Command> guildCommands;
    ArrayList<Attack> pastAttacks;
    HashMap<Long, Participant> participants;
    HashMap<Long, Participant> droppedParticipants;
    transient Guild hermitblr;
    transient Guild fps;
    transient ArrayList<Role> roles;
    DailyStats dailyStats;
    HashMap<Long, Team> teams;
    ArrayList<Deflect> pastDeflects;
    ArrayList<Attack> nullifiedAttacks;
    ArrayList<Deflect> nullifiedDeflects;
    HashMap<String, CommandHelp> helpText;
    ArrayList<String> states;
    int fridgechecks;
    ArrayList<String> fridgeContents;

    // Set default values in the constructor
    private Datastuff() {
        attacks = new ArrayList<>();
        guildCommands = new HashMap<>();
        pastAttacks = new ArrayList<>();
        participants = new HashMap<>();
        droppedParticipants = new HashMap<>();
        nullifiedAttacks = new ArrayList<>();
        nullifiedDeflects = new ArrayList<>();
    }

    static Datastuff getInstance() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    private static void load(File file) {
        instance = fromFile(file);
        // no config file found
        if (instance == null) {
            instance = fromDefaults();
            instance.toFile();
        }
    }

    private static void load() {
        load(new File(CONFIGFILE));
    }

    private static Datastuff fromDefaults() {
        return new Datastuff();
    }

    private static Datastuff fromFile(File configFile) {
        try {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(configFile)));
            return gson.fromJson(reader, Datastuff.class);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    static String humanReadableFormat(Duration duration) {
        return duration.toString()
                .substring(2)
                .replaceAll("(\\d[HMS])(?!$)", "$1, ")
                .toLowerCase()
                .replace("h", " hours")
                .replace("m", " minutes")
                .replaceAll("(?<=\\d)([s])(?=$)", " seconds");
    }

    void toFile() {
        toFile(new File(CONFIGFILE));
    }

    private void toFile(File file) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String jsonConfig = gson.toJson(this);
        FileWriter writer;
        try {
            writer = new FileWriter(file);
            writer.write(jsonConfig);
            writer.flush();
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    void duplicateAndSave() throws IOException {
        duplicateAndSave(new File(CONFIGFILE));
    }

    private void duplicateAndSave(File file)  throws  IOException {
        Path filename = Paths.get("Demise" + System.currentTimeMillis() + ".json");
        Path original = file.toPath();
        Files.copy(original, filename, StandardCopyOption.REPLACE_EXISTING);

    }

    @Override
    public String toString() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(this);
    }


}