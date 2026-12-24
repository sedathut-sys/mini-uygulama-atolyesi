package com.sefa.gorevatolyesi;

/** Presentation and read-only refresh policy independent of Android and GitHub. */
public final class UiStatus {
  private UiStatus(){}
  public static String label(ControlProtocol.State s){
    if(s==null)return "Durum bekleniyor";
    switch(s){case RUNNING:return "Çalışıyor";case PAUSED:return "Duraklatıldı";case STOPPED:return "Durduruldu";case BLOCKED:return "Engellendi";case DONE:return "Tamamlandı";default:return "Hazır";}
  }
  public static int percent(int done,int total){return ControlProtocol.safeCounts(done,total)&&total>0?100*done/total:0;}
  public static boolean shouldPoll(boolean foreground,boolean busy,boolean auth,boolean sandbox,boolean pending,ControlProtocol.State s){
    return foreground&&!busy&&auth&&!sandbox&&(pending||s==ControlProtocol.State.RUNNING||s==ControlProtocol.State.PAUSED);
  }
  public static long intervalMs(int failures){return failures<=0?15000L:failures==1?30000L:60000L;}
  public static boolean notifyChange(long sequence,long prior,String status,String oldStatus,String run,String oldRun,int completed,int oldCompleted){
    if(prior<0||sequence<=prior||run==null||run.isEmpty())return false;
    boolean same=run.equals(oldRun);
    boolean terminal="DONE".equals(status)||"BLOCKED".equals(status)||"STOPPED".equals(status)||"PAUSED".equals(status);
    return terminal&&(!same||!status.equals(oldStatus))||completed>0&&(!same||completed>oldCompleted);
  }
}
