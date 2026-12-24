package com.sefa.gorevatolyesi;
import android.app.*;
import android.app.job.*;
import android.content.*;
import android.os.Build;
import org.json.JSONObject;

public class StatusJob extends JobService {
  static final int ID=20402;
  static final String CHANNEL="sefa-result-v02";
  static void configure(Context ctx,boolean enabled){
    JobScheduler j=ctx.getSystemService(JobScheduler.class);
    if(!enabled){j.cancel(ID);return;}
    j.schedule(new JobInfo.Builder(ID,new ComponentName(ctx,StatusJob.class)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPeriodic(15*60*1000L).build());
  }
  static synchronized void accept(Context c,JSONObject state,boolean notify)throws Exception{
    android.content.SharedPreferences p=SecretStore.prefs(c);
    if(p.getBoolean("test",true)||!state.getString("control_repo").equalsIgnoreCase(p.getString("repo",""))||state.getInt("control_pr")!=p.getInt("pr",0))throw new IllegalStateException("Kontrol hedefi değişti.");
    long seq=state.getLong("sequence"),prev=p.getLong("last_seq",-1);
    // State belongs to the currently configured control repo only. Reject older revisions.
    if(seq<prev)throw new IllegalStateException("Eski durum kaydı.");
    int completed=state.getInt("completed");
    String status=state.getString("status"),old=p.getString("last_status","");
    int oldCompleted=p.getInt("last_completed",0);
    String run=state.optString("run_id"),oldRun=p.getString("last_run","");
    boolean changed=seq>prev&&(completed>oldCompleted&&run.equals(oldRun)||!status.equals(old)&&("DONE".equals(status)||"BLOCKED".equals(status)||"STOPPED".equals(status)||"PAUSED".equals(status)));
    android.content.SharedPreferences.Editor e=p.edit().putLong("last_seq",seq).putString("last_status",status).putInt("last_completed",completed).putString("last_run",run).putString("last_state",state.toString());
    if(state.optString("last_command_nonce").equals(p.getString("pending_nonce","")))e.remove("pending_nonce");
    e.apply();
    if(!notify||prev<0||!changed)return;
    NotificationManager m=c.getSystemService(NotificationManager.class);if(!m.areNotificationsEnabled())return;
    m.createNotificationChannel(new NotificationChannel(CHANNEL,"Sefa görev sonuçları",NotificationManager.IMPORTANCE_DEFAULT));
    PendingIntent pi=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    String title="DONE".equals(status)?"Çalışma tamamlandı":"BLOCKED".equals(status)?"Görev engellendi":"PAUSED".equals(status)?"Çalışma duraklatıldı":"STOPPED".equals(status)?"Çalışma durduruldu":"Görev tamamlandı";
    m.notify(20402,new Notification.Builder(c,CHANNEL).setSmallIcon(android.R.drawable.stat_notify_more).setContentTitle(title).setContentText(completed+" / "+state.getInt("total")+" doğrulanmış görev").setContentIntent(pi).setAutoCancel(true).build());
  }
  @Override public boolean onStartJob(JobParameters params){
    new Thread(()->{try{
      android.content.SharedPreferences p=SecretStore.prefs(this);String repo=p.getString("repo","");int pr=p.getInt("pr",0);
      if(p.getBoolean("test",true))return;
      String token=SecretStore.load(this);if(token!=null&&!repo.isEmpty()&&pr>0)accept(this,GithubBridge.state(repo,pr,token),true);
    }catch(Exception ignored){/* No false completion, no token or remote details in logs. */}
    finally{jobFinished(params,false);}},"sefa-status").start();return true;
  }
  @Override public boolean onStopJob(JobParameters params){return false;}
}
