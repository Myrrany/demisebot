import java.util.TimerTask;

public class DemiseTimerTask extends TimerTask {
    final transient Attack timerAttack;


    DemiseTimerTask(Attack attack) {
        this.timerAttack = attack;
    }

    @Override
    public void run() {
        // You can do anything you want with param
    }
}

