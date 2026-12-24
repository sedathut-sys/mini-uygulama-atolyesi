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
  LinearLayout root;TextView connection,progress,detail;Spinner projects;EditText minutes,tasks;Button play,pause,resume,stop,refresh,test;
  JSONObject state;boolean busy=false; volatile boolean destroyed=false,authCancelled=false;String authHint="";
  SharedPreferences p(){return SecretStore.prefs(this);}
  int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
  GradientDrawable round(int color){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(14));return g;}
  TextView text(LinearLayout box,String t,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);if(bold)v.setTypeface(null,Typeface.BOLD);v.setPadding(0,dp(4),0,dp(4));box.addView(v);return v;}
  LinearLayout card(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(16),dp(14),dp(16),dp(14));l.setBackground(round(CARD));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,dp(12));root.addView(l,lp);return l;}
  Button btn(LinearLayout box,String s,Runnable click){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(LIGHT);b.setBackground(round(0xff285981));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(48));lp.setMargins(0,dp(5),0,dp(5));box.addView(b,lp);b.setOnClickListener(v->click.run());return b;}
  EditText field(LinearLayout box,String hint,String val,boolean numeric){EditText e=new EditText(this);e.setHint(hint);e.setText(val);e.setTextColor(LIGHT);e.setHintTextColor(MUTED);e.setSingleLine();if(numeric)e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);box.addView(e);return e;}
  void message(String s){detail.setText(s);}
  @Override public void onCreate(Bundle saved){super.onCreate(saved);if(!p().contains("client_id"))p().edit().putString("client_id","Iv23litnIj8sQdqXBmWB").putString("repo","sedathut-sys/Sefa-Gorev-Kontrol").putInt("pr",1).putBoolean("test",false).commit();getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);
    root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(18),dp(18),dp(18),dp(22));scroll.addView(root);setContentView(scroll);
    scroll.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i.consumeSystemWindowInsets();});scroll.requestApplyInsets();
    text(root,"SEFA / GÖREV ATÖLYESİ",13,BLUE,true);text(root,"Tek dokunuşla çalışma",28,LIGHT,true);text(root,"Yol haritası Sefa'da. Telefon sadece kumanda.",14,MUTED,false);
    LinearLayout a=card();connection=text(a,"Bağlantı kurulmadı",18,AMBER,true);btn(a,"Bağlantı ayarları",this::settings);btn(a,"GitHub ile güvenli yetkilendir",this::authorize);btn(a,"Oturumu kapat",()->{if(busy)return;SecretStore.clear(this);StatusJob.configure(this,false);state=null;show();message("Yerel oturum silindi.");});
    LinearLayout b=card();progress=text(b,"Henüz doğrulanmış çalışma yok",22,LIGHT,true);detail=text(b,"Canlı kontrol kanalı hazır olmadan Başlat etkinleşmez.",14,MUTED,false);refresh=btn(b,"Durumu yenile",this::refresh);test=btn(b,"Bağlantıyı dene (zararsız)",this::testSignal);
    LinearLayout c=card();text(c,"ONAYLI PROJE",14,BLUE,true);projects=new Spinner(this);c.addView(projects);text(c,"Çalışma süresi (dakika, 1–600)",14,MUTED,false);minutes=field(c,"Dakika","5",true);text(c,"En fazla tamamlanacak görev (1–200)",14,MUTED,false);tasks=field(c,"Görev","3",true);
    play=btn(c,"▶ Başlat",()->send(ControlProtocol.Action.START));pause=btn(c,"Ⅱ Duraklat",()->send(ControlProtocol.Action.PAUSE));resume=btn(c,"▶ Devam et",()->send(ControlProtocol.Action.RESUME));stop=btn(c,"■ Durdur",()->send(ControlProtocol.Action.STOP));
    LinearLayout d=card();btn(d,"Arka plan sonuç bildirimlerini aç",()->{if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},7);}else enableNotifications();});btn(d,"Arka plan bildirimlerini kapat",()->{StatusJob.configure(this,false);message("Arka plan eşitlemesi kapatıldı.");});
    text(root,"v0.2 aday • Canlı durum doğrulanmadan otomatik iş yok.",12,MUTED,false);
    show();
  }
  @Override protected void onResume(){super.onResume();if(detail!=null&&!busy&&!p().getBoolean("test",true)&&p().contains("token_enc"))refresh();}
  @Override protected void onDestroy(){destroyed=true;io.shutdownNow();super.onDestroy();}
  void enableNotifications(){if(p().getBoolean("test",true)){message("Canlı özel kontrol deposu gerekli.");return;}StatusJob.configure(this,true);message("Bildirim eşitlemesi açıldı; Android zamanlaması anlık değildir.");}
  @Override public void onRequestPermissionsResult(int r,String[] perms,int[] g){super.onRequestPermissionsResult(r,perms,g);if(r==7&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)enableNotifications();}
  void settings(){if(busy)return;LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(18),dp(8),dp(18),dp(8));
    EditText id=field(box,"GitHub App client ID (gizli değil)",p().getString("client_id",""),false),repo=field(box,"Özel kontrol deposu",p().getString("repo","sedathut-sys/Sefa-Gorev-Kontrol"),false),pr=field(box,"Kontrol PR no",Integer.toString(p().getInt("pr",1)),true);CheckBox sandbox=new CheckBox(this);sandbox.setText("Yalnız bağlantı testi");sandbox.setChecked(p().getBoolean("test",true));box.addView(sandbox);
    AlertDialog d=new AlertDialog.Builder(this).setTitle("Bağlantı ayarları").setView(box).setNegativeButton("İptal",null).setPositiveButton("Kaydet",null).create();d.setOnShowListener(v->d.getButton(-1).setOnClickListener(w->{try{String ci=id.getText().toString().trim(),r=repo.getText().toString().trim();int n=Integer.parseInt(pr.getText().toString());boolean t=sandbox.isChecked();if(!ci.matches("[A-Za-z0-9_]{8,100}")||!ControlProtocol.validRepo(r)||n<1)throw new IllegalArgumentException("Client ID, depo ve PR gerekli.");
      StatusJob.configure(this,false);if(!ci.equals(p().getString("client_id",""))||!r.equalsIgnoreCase(p().getString("repo",""))||n!=p().getInt("pr",0))SecretStore.clear(this);p().edit().putString("client_id",ci).putString("repo",r).putInt("pr",n).putBoolean("test",t).remove("last_state").remove("last_seq").remove("pending_nonce").remove("last_status").remove("last_completed").remove("last_run").commit();state=null;show();d.dismiss();message("Ayarlandı. GitHub ile yetkilendir.");
    }catch(Exception e){Toast.makeText(this,"Ayarları kontrol et.",Toast.LENGTH_SHORT).show();}}));d.show();}
  String token()throws Exception{String t=SecretStore.load(this);if(t==null)throw new Exception("GitHub yetkilendirmesi gerekli.");return t;}
  interface Work{void run()throws Exception;}
  void run(Work w){if(busy)return;busy=true;show();io.submit(()->{try{w.run();}catch(Exception e){String msg=e instanceof GithubBridge.HttpFailure?e.getMessage():"Bağlantı ya da doğrulama tamamlanamadı.";post(()->message(msg));}finally{post(()->{busy=false;show();});}});}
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
  void refresh(){if(p().getBoolean("test",true)){message("Test modunda canlı görev durumu yok.");return;}run(()->{JSONObject s=GithubBridge.state(p().getString("repo",""),p().getInt("pr",0),token());StatusJob.accept(this,s,false);post(()->{state=s;message("Son doğrulanmış uzak kayıt: "+s.optString("updated_at")+" • "+s.optString("last_test")+(p().getString("pending_nonce","").isEmpty()?"":" • Sinyal onayı bekleniyor."));});});}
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
      long id=GithubBridge.send(repo,pr,t,command,false);post(()->{state=null;message("Komut GitHub'a ulaştı (#"+id+"). Sefa onayı için durum yenile.");});
    });
  }catch(Exception e){message("Onaylı proje, oturum ve 1–600 dakika / 1–200 görev gerekli.");}}
  void show(){if(projects==null)return;boolean sandbox=p().getBoolean("test",true),auth=p().getLong("token_exp",0)>System.currentTimeMillis()&&p().contains("token_enc");
    connection.setText((sandbox?"TEST KANALI":"ÖZEL KONTROL")+" • "+(auth?"Yerel oturum mevcut":"Yetkilendirme gerekli")+(busy?" • İşlem sürüyor":""));
    boolean pending=!p().getString("pending_nonce","").isEmpty();boolean verified=state!=null&&!sandbox&&!busy&&auth;
    refresh.setEnabled(!busy&&auth&&!sandbox);test.setEnabled(!busy&&auth);
    ControlProtocol.State ss=ControlProtocol.State.IDLE;ArrayList<String> names=new ArrayList<>();int prior=projects.getSelectedItemPosition();
    if(state!=null)try{ss=ControlProtocol.State.valueOf(state.getString("status"));JSONArray list=state.getJSONArray("projects");for(int i=0;i<list.length();i++)names.add(list.getJSONObject(i).getString("title"));progress.setText(state.getString("status")+" • "+state.getInt("completed")+"/"+state.getInt("total")+" görev");}catch(Exception e){verified=false;}
    if(state==null){progress.setText("Henüz doğrulanmış çalışma yok");try{String old=p().getString("last_state","");if(!old.isEmpty()){JSONObject s=new JSONObject(old);progress.setText("Son kayıt (eski): "+s.getString("status")+" • "+s.getInt("completed")+"/"+s.getInt("total"));}}catch(Exception ignored){}}
    if(names.isEmpty()){names.add("Sefa'nın onaylı projesi bekleniyor");verified=false;}ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names);projects.setAdapter(ad);if(prior>=0&&prior<names.size())projects.setSelection(prior);
    play.setEnabled(verified&&!pending&&ControlProtocol.allowed(ControlProtocol.Action.START,ss));pause.setEnabled(verified&&!pending&&ControlProtocol.allowed(ControlProtocol.Action.PAUSE,ss));resume.setEnabled(verified&&!pending&&ControlProtocol.allowed(ControlProtocol.Action.RESUME,ss));stop.setEnabled(verified&&ControlProtocol.allowed(ControlProtocol.Action.STOP,ss));
  }
}
