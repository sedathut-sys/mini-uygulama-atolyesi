package com.sefa.gorevatolyesi;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
  static final int BG=0xff0b1421,CARD=0xff19293a,LIGHT=0xffedf5ff,MUTED=0xffb7c9da,BLUE=0xff5caaf8,GREEN=0xff53dca1,AMBER=0xfff4c46f;
  final ExecutorService io=Executors.newSingleThreadExecutor();
  LinearLayout root,technical;TextView connection,progress,detail,statusTitle,controlHint,planHint;ProgressBar progressBar;Spinner projects;EditText minutes,tasks;Button play,pause,resume,stop,refresh,test,authButton,settingsToggle;
  JSONObject state;boolean busy=false,foreground=false; volatile boolean destroyed=false,authCancelled=false;String authHint="";
  final Handler uiHandler=new Handler(Looper.getMainLooper()); int refreshFailures=0; final ArrayList<String> visibleProjectIds=new ArrayList<>();
  final Runnable poll=new Runnable(){public void run(){if(destroyed||!foreground)return;boolean pending=!p().getString("pending_nonce","").isEmpty();if(UiStatus.shouldPoll(foreground,busy,hasAuth(),p().getBoolean("test",true),pending,lastKnownStatus()))refresh(true);uiHandler.postDelayed(this,UiStatus.intervalMs(refreshFailures));}};
  SharedPreferences p(){return SecretStore.prefs(this);}
  int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
  GradientDrawable round(int color){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(14));return g;}
  TextView text(LinearLayout box,String t,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);if(bold)v.setTypeface(null,Typeface.BOLD);v.setPadding(0,dp(4),0,dp(4));box.addView(v);return v;}
  LinearLayout card(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(16),dp(14),dp(16),dp(14));l.setBackground(round(CARD));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,dp(12));root.addView(l,lp);return l;}
  Button btn(LinearLayout box,String s,Runnable click){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(LIGHT);b.setBackground(round(0xff285981));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(48));lp.setMargins(0,dp(5),0,dp(5));box.addView(b,lp);b.setOnClickListener(v->click.run());return b;}
  LinearLayout row(LinearLayout parent){LinearLayout r=new LinearLayout(this);r.setOrientation(LinearLayout.HORIZONTAL);parent.addView(r,new LinearLayout.LayoutParams(-1,-2));return r;}
  LinearLayout column(LinearLayout parent){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(3),0,dp(3),0);parent.addView(c,lp);return c;}
  void control(Button b,boolean enabled,int color){b.setEnabled(enabled);b.setBackground(round(enabled?color:0xff293648));b.setTextColor(enabled?LIGHT:0xff8796a8);b.setAlpha(enabled?1f:.86f);}
  boolean hasAuth(){return p().getLong("token_exp",0)>System.currentTimeMillis()&&p().contains("token_enc");}
  ControlProtocol.State lastKnownStatus(){try{JSONObject x=state;if(x==null){String old=p().getString("last_state","");if(!old.isEmpty())x=new JSONObject(old);}return x==null?null:ControlProtocol.State.valueOf(x.getString("status"));}catch(Exception ignored){return null;}}
  String timeLabel(String value){try{return java.time.Instant.parse(value).atZone(java.time.ZoneId.systemDefault()).format(java.time.format.DateTimeFormatter.ofPattern("dd.MM HH:mm"));}catch(Exception e){return value;}}
  void updatePlanHint(){try{if(state==null){planHint.setText("Bağlantı doğrulanınca projeler görünür.");return;}int pos=projects.getSelectedItemPosition();JSONArray list=state.getJSONArray("projects");if(pos<0||pos>=list.length()){planHint.setText("Onaylı proje seç.");return;}JSONObject q=list.getJSONObject(pos);planHint.setText("Onaylı plan r"+q.getInt("revision")+" • En çok "+q.optInt("max_minutes",600)+" dk / "+q.optInt("max_tasks",200)+" görev");}catch(Exception e){planHint.setText("Plan sınırı doğrulanamadı.");}}

  EditText field(LinearLayout box,String hint,String val,boolean numeric){EditText e=new EditText(this);e.setHint(hint);e.setText(val);e.setTextColor(LIGHT);e.setHintTextColor(MUTED);e.setSingleLine();if(numeric)e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);box.addView(e);return e;}
  void message(String s){detail.setText(s);}
  @Override public void onCreate(Bundle saved){super.onCreate(saved);if(!p().contains("client_id"))p().edit().putString("client_id","Iv23litnIj8sQdqXBmWB").putString("repo","sedathut-sys/Sefa-Gorev-Kontrol").putInt("pr",1).putBoolean("test",false).commit();getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);
    root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(18),dp(18),dp(18),dp(22));scroll.addView(root);setContentView(scroll);
    scroll.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i.consumeSystemWindowInsets();});scroll.requestApplyInsets();
    text(root,"SEFA  /  GÖREV ATÖLYESİ",13,BLUE,true);
    text(root,"Çalışma kumandası",26,LIGHT,true);
    connection=text(root,"Bağlantı kontrol ediliyor",13,MUTED,false);
    authButton=btn(root,"GitHub ile güvenli yetkilendir",this::authorize);
    LinearLayout dashboard=card();
    statusTitle=text(dashboard,"Bağlantı bekleniyor",23,LIGHT,true);
    progress=text(dashboard,"0 / 0 görev",17,GREEN,true);
    progressBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progressBar.setMax(100);progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));dashboard.addView(progressBar,new LinearLayout.LayoutParams(-1,dp(10)));
    detail=text(dashboard,"Bağlantının durumunu burada göreceksin.",13,MUTED,false);
    refresh=btn(dashboard,"↻ Durumu yenile",this::refresh);
    LinearLayout controls=card();text(controls,"ONAYLI PROJE",13,BLUE,true);
    projects=new Spinner(this);projects.setBackgroundColor(0xff243b50);controls.addView(projects,new LinearLayout.LayoutParams(-1,dp(48)));projects.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> parent,View v,int position,long id){if(planHint!=null)updatePlanHint();}public void onNothingSelected(AdapterView<?> parent){}});
    planHint=text(controls,"Onaylı yol haritası bekleniyor.",12,MUTED,false);
    LinearLayout limits=row(controls),ml=column(limits),tl=column(limits);
    text(ml,"Süre (dakika)",13,MUTED,true);minutes=field(ml,"1–600","5",true);
    text(tl,"Görev sayısı",13,MUTED,true);tasks=field(tl,"1–200","3",true);
    play=btn(controls,"▶ Başlat",()->send(ControlProtocol.Action.START));play.setTextSize(18);play.getLayoutParams().height=dp(58);
    resume=btn(controls,"▶ Devam et",()->send(ControlProtocol.Action.RESUME));resume.setVisibility(View.GONE);
    LinearLayout buttons=row(controls),left=column(buttons),right=column(buttons);
    pause=btn(left,"Ⅱ Duraklat",()->send(ControlProtocol.Action.PAUSE));stop=btn(right,"■ Durdur",()->send(ControlProtocol.Action.STOP));
    controlHint=text(controls,"Önce bağlantı doğrulanmalı.",13,MUTED,false);
    settingsToggle=btn(root,"⚙ Bağlantı ve bildirim ayarları",()->{boolean open=technical.getVisibility()!=View.VISIBLE;technical.setVisibility(open?View.VISIBLE:View.GONE);settingsToggle.setText(open?"⚙ Ayarları gizle":"⚙ Bağlantı ve bildirim ayarları");});
    technical=card();technical.setVisibility(View.GONE);
    btn(technical,"Bağlantı ayarları",this::settings);
    btn(technical,"GitHub ile güvenli yetkilendir",this::authorize);
    btn(technical,"Oturumu kapat",()->{if(busy)return;SecretStore.clear(this);StatusJob.configure(this,false);state=null;show();message("Yerel oturum silindi.");});
    test=btn(technical,"Bağlantıyı dene (zararsız)",this::testSignal);
    btn(technical,"Sonuç bildirimlerini aç",()->{if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},7);}else enableNotifications();});
    btn(technical,"Sonuç bildirimlerini kapat",()->{StatusJob.configure(this,false);message("Arka plan eşitlemesi kapatıldı.");});
    text(root,"V0.3 aday • İşler bulutta, telefon yalnız kumanda.",12,MUTED,false);
    show();
  }
  @Override protected void onResume(){super.onResume();foreground=true;uiHandler.removeCallbacks(poll);if(detail!=null&&!busy&&!p().getBoolean("test",true)&&hasAuth())refresh(true);uiHandler.postDelayed(poll,UiStatus.intervalMs(refreshFailures));}
  @Override protected void onPause(){foreground=false;uiHandler.removeCallbacks(poll);super.onPause();}
  @Override protected void onDestroy(){destroyed=true;foreground=false;uiHandler.removeCallbacksAndMessages(null);io.shutdownNow();super.onDestroy();}
  void enableNotifications(){if(p().getBoolean("test",true)){message("Canlı özel kontrol deposu gerekli.");return;}StatusJob.configure(this,true);message("Bildirim eşitlemesi açıldı; Android zamanlaması anlık değildir.");}
  @Override public void onRequestPermissionsResult(int r,String[] perms,int[] g){super.onRequestPermissionsResult(r,perms,g);if(r==7&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)enableNotifications();}
  void settings(){if(busy)return;LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(18),dp(8),dp(18),dp(8));
    EditText id=field(box,"GitHub App client ID (gizli değil)",p().getString("client_id",""),false),repo=field(box,"Özel kontrol deposu",p().getString("repo","sedathut-sys/Sefa-Gorev-Kontrol"),false),pr=field(box,"Kontrol PR no",Integer.toString(p().getInt("pr",1)),true);CheckBox sandbox=new CheckBox(this);sandbox.setText("Yalnız bağlantı testi");sandbox.setChecked(p().getBoolean("test",true));box.addView(sandbox);
    AlertDialog d=new AlertDialog.Builder(this).setTitle("Bağlantı ayarları").setView(box).setNegativeButton("İptal",null).setPositiveButton("Kaydet",null).create();d.setOnShowListener(v->d.getButton(-1).setOnClickListener(w->{try{String ci=id.getText().toString().trim(),r=repo.getText().toString().trim();int n=Integer.parseInt(pr.getText().toString());boolean t=sandbox.isChecked();if(!ci.matches("[A-Za-z0-9_]{8,100}")||!ControlProtocol.validRepo(r)||n<1)throw new IllegalArgumentException("Client ID, depo ve PR gerekli.");
      StatusJob.configure(this,false);if(!ci.equals(p().getString("client_id",""))||!r.equalsIgnoreCase(p().getString("repo",""))||n!=p().getInt("pr",0))SecretStore.clear(this);p().edit().putString("client_id",ci).putString("repo",r).putInt("pr",n).putBoolean("test",t).remove("last_state").remove("last_seq").remove("pending_nonce").remove("last_status").remove("last_completed").remove("last_run").commit();state=null;show();d.dismiss();message("Ayarlandı. GitHub ile yetkilendir.");
    }catch(Exception e){Toast.makeText(this,"Ayarları kontrol et.",Toast.LENGTH_SHORT).show();}}));d.show();}
  String token()throws Exception{String t=SecretStore.load(this);if(t==null)throw new Exception("GitHub yetkilendirmesi gerekli.");return t;}
  interface Work{void run()throws Exception;}
  void run(Work w){run(w,false);}
  void run(Work w,boolean readOnly){if(busy)return;busy=true;show();io.submit(()->{try{w.run();if(readOnly)post(()->refreshFailures=0);}catch(Exception e){String msg=e instanceof GithubBridge.HttpFailure?"GitHub bağlantı hatası ("+((GithubBridge.HttpFailure)e).status+")":"Bağlantı doğrulanamadı. Son kayıt güncel olmayabilir.";post(()->{state=null;if(readOnly)refreshFailures=Math.min(2,refreshFailures+1);message(msg+(!p().getString("pending_nonce","").isEmpty()?" Emir sonucu belirsiz; yeniden gönderme.":""));});}finally{post(()->{busy=false;show();});}});}
  void post(Runnable r){runOnUiThread(()->{if(!destroyed)r.run();});}
  void authorize(){String id=p().getString("client_id","");if(id.isEmpty()){settings();return;}authCancelled=false;run(()->{
    JSONObject d=GithubBridge.device(id);String code=d.getString("user_code"),device=d.getString("device_code"),url=d.getString("verification_uri");if(!"https://github.com/login/device".equals(url))throw new Exception("Yetkilendirme adresi geçersiz.");
    long end=System.currentTimeMillis()+Math.min(d.getInt("expires_in"),900)*1000L;int interval=Math.max(5,d.getInt("interval"));
    post(()->{authHint="GitHub kodu: "+code;message(authHint+" • yalnız GitHub sayfasına gir.");new AlertDialog.Builder(this).setTitle("GitHub bağlantısı").setMessage("GitHub'da yalnız bu uygulama için doğrula. Kod: "+code).setPositiveButton("GitHub'ı aç",(a,b)->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)))).setNegativeButton("İptal",(a,b)->authCancelled=true).setOnCancelListener(a->authCancelled=true).show();});
    while(System.currentTimeMillis()<end&&!authCancelled&&!Thread.currentThread().isInterrupted()){
      Thread.sleep(interval*1000L);if(authCancelled||destroyed)return;JSONObject t=GithubBridge.token(id,device);String err=t.optString("error");
      if("authorization_pending".equals(err))continue;if("slow_down".equals(err)){interval+=5;continue;}if(!err.isEmpty())throw new Exception("Yetkilendirme tamamlanamadı.");
      String access=t.getString("access_token");long expires=t.optLong("expires_in",0);if(expires<=0)throw new Exception("Yalnız süreli uygulama oturumu desteklenir.");
      GithubBridge.verifyTarget(p().getString("repo",""),p().getInt("pr",0),access,p().getBoolean("test",true));SecretStore.save(this,access,System.currentTimeMillis()+Math.min(expires,28800)*1000);
      JSONObject initial=null;if(!p().getBoolean("test",true)){try{initial=GithubBridge.state(p().getString("repo",""),p().getInt("pr",0),access);StatusJob.accept(this,initial,false);}catch(Exception ignored){}}final JSONObject ready=initial;post(()->{authHint="";state=ready;message("Yetkilendirme tamamlandı. "+(ready!=null?"Özel kontrol kanalı doğrulandı.":"Durumu yenile."));});return;
    }throw new Exception("Yetkilendirme süresi doldu.");
  });}
  void refresh(){refresh(false);}
  void refresh(boolean automatic){if(p().getBoolean("test",true)){if(!automatic)message("Test modunda canlı görev durumu yok.");return;}if(!hasAuth()){if(!automatic)message("GitHub yetkilendirmesi gerekli.");return;}
    run(()->{JSONObject s=GithubBridge.state(p().getString("repo",""),p().getInt("pr",0),token());StatusJob.accept(this,s,false);post(()->{state=s;String active=s.optString("active_task","");String note=s.optString("last_test","");String reason=s.optString("last_reason","");message("Son kontrol: "+timeLabel(s.optString("updated_at"))+(active.isEmpty()?"":"  •  "+active)+(note.isEmpty()?"":"\n"+note)+(!p().getString("pending_nonce","").isEmpty()?"\nEmir onayı bekleniyor.":reason.equals("REJECTED")?"\nSon emir kabul edilmedi.":""));});},true);
  }
  void testSignal(){run(()->{String u=UUID.randomUUID().toString();long id=GithubBridge.send(p().getString("repo",""),p().getInt("pr",0),token(),ControlProtocol.command(ControlProtocol.Action.TEST,null,0,null,0,0,u),true);post(()->message("Test sinyali GitHub'a yazıldı (#"+id+"). Sefa'nın alması ayrı doğrulanır."));});}
  void send(ControlProtocol.Action a){if(busy||state==null||p().getBoolean("test",true))return;try{
    String repo=p().getString("repo","");int pr=p().getInt("pr",0);JSONObject shown=state;
    int pos=projects.getSelectedItemPosition();JSONArray arr=shown.getJSONArray("projects");if(arr.length()==0)throw new Exception("Onaylı proje yok.");
    JSONObject selected=arr.getJSONObject(Math.max(0,pos));String proj=a==ControlProtocol.Action.START?selected.getString("id"):shown.getString("active_project");int rev=a==ControlProtocol.Action.START?selected.getInt("revision"):shown.getInt("active_revision");
    String runId=a==ControlProtocol.Action.START?UUID.randomUUID().toString():shown.getString("run_id");
    int m=a==ControlProtocol.Action.START?Integer.parseInt(minutes.getText().toString()):a==ControlProtocol.Action.RESUME?shown.getInt("limit_minutes"):0;
    int n=a==ControlProtocol.Action.START?Integer.parseInt(tasks.getText().toString()):a==ControlProtocol.Action.RESUME?shown.getInt("limit_tasks"):0;
    if(a==ControlProtocol.Action.START&&(m>selected.optInt("max_minutes",600)||n>selected.optInt("max_tasks",200))){message("Plan sınırı: "+selected.optInt("max_minutes",600)+" dakika / "+selected.optInt("max_tasks",200)+" görev.");return;}String nonce=UUID.randomUUID().toString(),command=ControlProtocol.command(a,proj,rev,runId,m,n,nonce);
    run(()->{String t=token();JSONObject live=GithubBridge.state(repo,pr,t);if(live.getLong("sequence")!=shown.getLong("sequence")||!ControlProtocol.allowed(a,ControlProtocol.State.valueOf(live.getString("status"))))throw new Exception("Durum değişti; yenile.");
      if(!p().getString("pending_nonce","").isEmpty()&&a!=ControlProtocol.Action.STOP)throw new Exception("Önceki komut sonucu belirsiz.");
      // Record before POST; do not blindly retry an uncertain write.
      if(!p().edit().putString("pending_nonce",nonce).commit())throw new Exception("Yerel kayıt başarısız.");
      long id=GithubBridge.send(repo,pr,t,command,false);post(()->{state=null;message("Emir ulaştı. Sefa onayı bekleniyor; tekrar basma.");});
    });
  }catch(Exception e){message("Onaylı proje, oturum ve 1–600 dakika / 1–200 görev gerekli.");}}
  void show(){if(projects==null)return;
    boolean sandbox=p().getBoolean("test",true),auth=hasAuth();
    boolean pending=!p().getString("pending_nonce","").isEmpty(),verified=state!=null&&!sandbox&&!busy&&auth;
    connection.setText((sandbox?"TEST KANALI":auth?"● Güvenli oturum mevcut":"○ GitHub bağlantısı gerekli")+(busy?"  •  İşlem sürüyor":""));
    connection.setTextColor(auth?GREEN:AMBER);authButton.setVisibility(auth?View.GONE:View.VISIBLE);
    control(refresh,!busy&&auth&&!sandbox,0xff285981);control(test,!busy&&auth,0xff285981);
    ControlProtocol.State ss=ControlProtocol.State.IDLE;ArrayList<String> names=new ArrayList<>(),ids=new ArrayList<>();int prior=projects.getSelectedItemPosition();String priorId=prior>=0&&prior<visibleProjectIds.size()?visibleProjectIds.get(prior):"";JSONObject shown=state;
    boolean stale=false;try{if(shown==null){String old=p().getString("last_state","");if(!old.isEmpty()){shown=new JSONObject(old);stale=true;}}if(shown!=null){
      ss=ControlProtocol.State.valueOf(shown.getString("status"));int done=shown.getInt("completed"),total=shown.getInt("total");int percent=UiStatus.percent(done,total);
      statusTitle.setText((stale?"Son kayıt: ":"")+UiStatus.label(ss));statusTitle.setTextColor(ss==ControlProtocol.State.BLOCKED?AMBER:ss==ControlProtocol.State.DONE?GREEN:LIGHT);
      progress.setText(done+" / "+total+" görev  •  %"+percent);progressBar.setProgress(percent);
      if(state!=null){JSONArray list=state.getJSONArray("projects");for(int i=0;i<list.length();i++){JSONObject item=list.getJSONObject(i);names.add(item.getString("title"));ids.add(item.getString("id"));}}
    }else{statusTitle.setText(auth?"Durum bekleniyor":"Bağlantı bekleniyor");statusTitle.setTextColor(LIGHT);progress.setText("0 / 0 görev");progressBar.setProgress(0);}}
    catch(Exception e){verified=false;statusTitle.setText("Durum doğrulanamadı");statusTitle.setTextColor(AMBER);}
    if(pending){statusTitle.setText("Komut onayı bekleniyor");statusTitle.setTextColor(AMBER);}
    if(names.isEmpty()){names.add("Onaylı proje bekleniyor");verified=false;}
    visibleProjectIds.clear();visibleProjectIds.addAll(ids);ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names);projects.setAdapter(adapter);int newIndex=ids.indexOf(priorId);if(newIndex<0&&shown!=null)newIndex=ids.indexOf(shown.optString("active_project"));if(newIndex>=0)projects.setSelection(newIndex);updatePlanHint();
    boolean canStart=verified&&!pending&&ControlProtocol.allowed(ControlProtocol.Action.START,ss);
    boolean canResume=verified&&!pending&&ControlProtocol.allowed(ControlProtocol.Action.RESUME,ss);
    play.setText(ss==ControlProtocol.State.DONE||ss==ControlProtocol.State.STOPPED?"▶ Yeni çalışma başlat":"▶ Başlat");
    play.setVisibility(ss==ControlProtocol.State.PAUSED?View.GONE:View.VISIBLE);resume.setVisibility(ss==ControlProtocol.State.PAUSED?View.VISIBLE:View.GONE);
    control(play,canStart,0xff197958);control(resume,canResume,0xff197958);control(pause,verified&&!pending&&ControlProtocol.allowed(ControlProtocol.Action.PAUSE,ss),0xff79581b);control(stop,verified&&ControlProtocol.allowed(ControlProtocol.Action.STOP,ss),0xff933544);
    projects.setEnabled(canStart);minutes.setEnabled(canStart);tasks.setEnabled(canStart);
    controlHint.setText(!auth?"Önce yukarıdaki GitHub yetkilendirmesini yap.":busy?"Bağlantı işlemi sürüyor; yeniden basmana gerek yok.":pending?"Emir gönderildi; güvenli onay bekleniyor.":state==null?"Durumu yenile ve doğrulanmış projeyi seç.":ss==ControlProtocol.State.RUNNING?"Sefa çalışıyor. Yeni iş başlatılmaz.":ss==ControlProtocol.State.DONE?"Son çalışma tamamlandı. Yenisi için proje seç.":ss==ControlProtocol.State.PAUSED?"Çalışma duraklatıldı. Devam edebilir veya durdurabilirsin.":ss==ControlProtocol.State.BLOCKED?"Çalışma engellendi. Sonucu incele.":"Hazırsın. Başlat yalnız seçili projeyi çalıştırır.");
  }
}
