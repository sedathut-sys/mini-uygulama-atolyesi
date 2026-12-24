package com.sefa.gorevatolyesi;
import java.util.UUID;
import java.util.regex.Pattern;

/** Fixed, inert command format. No free-form instructions or shell syntax. */
public final class ControlProtocol {
  private static final Pattern ID=Pattern.compile("[A-Za-z0-9_-]{1,64}");
  private static final Pattern REPO=Pattern.compile("[A-Za-z0-9_.-]{1,100}/[A-Za-z0-9_.-]{1,100}");
  public enum Action { START, PAUSE, RESUME, STOP, TEST }
  public enum State { IDLE, RUNNING, PAUSED, STOPPED, BLOCKED, DONE }
  public static boolean validId(String s){return s!=null&&ID.matcher(s).matches();}
  public static boolean validRepo(String s){return s!=null&&REPO.matcher(s).matches()&&!s.contains("..");}
  public static boolean validUuid(String s){try{return s!=null&&UUID.fromString(s).toString().equals(s);}catch(Exception e){return false;}}
  public static void limits(int minutes,int tasks){if(minutes<1||minutes>600||tasks<1||tasks>200)throw new IllegalArgumentException("1–600 dakika, 1–200 görev.");}
  public static String command(Action action,String project,int revision,String run,int minutes,int tasks,String nonce){
    if(action==null||!validUuid(nonce))throw new IllegalArgumentException("Geçersiz sinyal.");
    if(action==Action.TEST)return "SEFA_TEST_V1|"+nonce;
    if(!validId(project)||revision<1||!validUuid(run))throw new IllegalArgumentException("Onaylı proje/oturum gerekli.");
    if(action==Action.START||action==Action.RESUME)limits(minutes,tasks);
    else if(minutes!=0||tasks!=0)throw new IllegalArgumentException("Durdurma komutu sınır içeremez.");
    return "SEFA_CONTROL_V1|"+action.name()+"|"+project+"|"+revision+"|"+run+"|"+minutes+"|"+tasks+"|"+nonce;
  }
  public static boolean allowed(Action a,State s){
    switch(a){
      case START:return s==State.IDLE||s==State.STOPPED||s==State.DONE;
      case PAUSE:return s==State.RUNNING;
      case RESUME:return s==State.PAUSED;
      case STOP:return s==State.RUNNING||s==State.PAUSED||s==State.BLOCKED;
      case TEST:return true;
      default:return false;
    }
  }
  public static boolean safeCounts(int done,int total){return total>=0&&total<=200&&done>=0&&done<=total;}
}
