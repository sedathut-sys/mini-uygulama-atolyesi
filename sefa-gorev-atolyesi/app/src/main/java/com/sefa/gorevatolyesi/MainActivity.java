package com.sefa.gorevatolyesi;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.HashSet;

public class MainActivity extends Activity {
    private static final int BG=0xff0d1726, CARD=0xff1b2b3c, BLUE=0xff3f92df, LIGHT=0xffeaf3ff,
        MUTED=0xffb5c8da,GREEN=0xff50d29b, AMBER=0xfff1bd68;
    private TaskQueue queue=new TaskQueue();
    private LinearLayout content;
    private String loadError="";
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        load();render();
    }
    private int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int c,int radius){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(radius));return g;}
    private TextView label(String s,int size,int color,boolean bold){
        TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);if(bold)v.setTypeface(null, Typeface.BOLD);v.setPadding(0,dp(3),0,dp(3));return v;
    }
    private void space(LinearLayout p,int h){View v=new View(this);p.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private LinearLayout card(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.VERTICAL);v.setPadding(dp(16),dp(12),dp(16),dp(12));v.setBackground(bg(CARD,15));content.addView(v,new LinearLayout.LayoutParams(-1,-2));space(content,12);return v;}
    private void button(LinearLayout parent,String s,boolean enabled,Runnable r){
        Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(15);b.setTextColor(LIGHT);b.setBackground(bg(enabled?0xff285781:0xff344354,10));b.setEnabled(enabled);b.setMinHeight(dp(48));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(48));p.setMargins(0,dp(5),0,dp(5));parent.addView(b,p);b.setOnClickListener(v->{try{r.run();}catch(Exception e){toast(e.getMessage());}});
    }
    private void toast(String s){Toast.makeText(this,s==null?"İşlem tamamlanamadı.":s,Toast.LENGTH_SHORT).show();}
    private void persist(){
        try{if(!getSharedPreferences("queue",MODE_PRIVATE).edit().putString("state",encode().toString()).commit()) throw new IllegalStateException("Yerel kayıt başarısız.");}catch(Exception e){throw new IllegalStateException("Yerel kayıt başarısız: "+e.getMessage());}
    }
    private JSONObject encode() throws Exception {
        JSONObject o=new JSONObject();o.put("version",1);o.put("project",queue.project);o.put("repo",queue.repo);o.put("constraints",queue.constraints);o.put("paused",queue.paused);
        JSONArray a=new JSONArray();for(TaskQueue.Task t:queue.tasks){JSONObject j=new JSONObject();j.put("id",t.id);j.put("title",t.title);j.put("status",t.status.name());j.put("tests",t.tests);j.put("commit",t.commit);j.put("notes",t.notes);a.put(j);}o.put("tasks",a);return o;
    }
    private TaskQueue decode(String text) throws Exception {
        JSONObject o=new JSONObject(text);if(o.getInt("version")!=1)throw new IllegalArgumentException("Desteklenmeyen yedek sürümü.");
        TaskQueue q=new TaskQueue();q.project=o.getString("project");q.repo=o.getString("repo");q.constraints=o.getString("constraints");q.paused=o.getBoolean("paused");
        JSONArray a=o.getJSONArray("tasks");if(a.length()>200)throw new IllegalArgumentException("En fazla 200 görev.");
        boolean encounteredPending=false, activeFound=false;HashSet<String> ids=new HashSet<>();
        for(int i=0;i<a.length();i++){JSONObject j=a.getJSONObject(i);TaskQueue.Task t=new TaskQueue.Task(j.getString("id"),j.getString("title"));
            if(!ids.add(t.id))throw new IllegalArgumentException("Tekrarlanan görev kimliği.");
            t.status=TaskQueue.Status.valueOf(j.getString("status"));t.tests=j.optString("tests");t.commit=j.optString("commit");t.notes=j.optString("notes");
            if(t.status==TaskQueue.Status.PASSED){if(encounteredPending||t.tests.trim().isEmpty()||!t.commit.matches("[0-9a-fA-F]{7,40}"))throw new IllegalArgumentException("Geçersiz test/geçiş zinciri.");}
            else{if(t.status!=TaskQueue.Status.WAITING){if(encounteredPending||activeFound)throw new IllegalArgumentException("Birden fazla etkin görev.");activeFound=true;}encounteredPending=true;}q.tasks.add(t);
        }return q;
    }
    private void load(){
        String raw=getSharedPreferences("queue",MODE_PRIVATE).getString("state","");
        if(!raw.isEmpty())try{queue=decode(raw);}catch(Exception e){loadError="Mevcut kayıt okunamadı; üzerine yazılmadı.";}
    }
    private void changed(){persist();render();}
    private String stateName(TaskQueue.Status s){switch(s){case WAITING:return "Hazır";case RUNNING:return "Sonuç bekleniyor";case PASSED:return "Test raporu kabul edildi";case FAILED:return "Test başarısız";case BLOCKED:return "Engellendi";default:return s.name();}}
    private void render(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);
        content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(18),dp(18),dp(18),dp(24));scroll.addView(content);
        scroll.setOnApplyWindowInsetsListener((v,insets)->{v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets.consumeSystemWindowInsets();});setContentView(scroll);scroll.requestApplyInsets();
        content.addView(label("SEFA  /  GÖREV ATÖLYESİ",13,BLUE,true));content.addView(label("Güvenli geliştirme kuyruğu",26,LIGHT,true));
        content.addView(label("Testi geçmeden sıradaki göreve geçme.",14,MUTED,false));space(content,12);
        if(!loadError.isEmpty()){content.addView(label(loadError,16,AMBER,true));return;}
        LinearLayout header=card();header.addView(label(queue.project.trim().isEmpty()?"Proje henüz seçilmedi":queue.project,22,LIGHT,true));
        header.addView(label(queue.repo.trim().isEmpty()?"Depo: belirlenmedi":queue.repo,14,MUTED,false));
        header.addView(label(queue.completed()+" / "+queue.tasks.size()+" görev tamamlandı",17,GREEN,true));
        ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(Math.max(1,queue.tasks.size()));pb.setProgress(queue.completed());header.addView(pb,new LinearLayout.LayoutParams(-1,dp(12)));space(header,8);
        button(header,"Proje ayarları",queue.next()==null||queue.next().status==TaskQueue.Status.WAITING,this::projectDialog);
        TaskQueue.Task t=queue.next();LinearLayout active=card();active.addView(label(queue.paused?"DURAKLATILDI":"SIRADAKİ GÖREV",13,queue.paused?AMBER:BLUE,true));
        if(t==null){active.addView(label(queue.tasks.isEmpty()?"Görev ekle ve başla":"Kuyruk tamamlandı",22,LIGHT,true));}
        else{
            active.addView(label(t.title,20,LIGHT,true));active.addView(label(stateName(t.status)+"  •  "+t.id,14,t.status==TaskQueue.Status.FAILED||t.status==TaskQueue.Status.BLOCKED?AMBER:MUTED,false));
            if(!t.notes.isEmpty())active.addView(label(t.notes,14,MUTED,false));
            button(active,"Görevi başlat / komutu hazırla",!queue.paused&&t.status==TaskQueue.Status.WAITING&&!queue.project.trim().isEmpty()&&!queue.repo.trim().isEmpty(),()->{queue.begin();changed();});
            if(t.status==TaskQueue.Status.RUNNING){
                active.addView(label("Komut hazırlanmıştır; otomatik olarak gönderilmez. Gönderme işlemini sen yaparsın.",14,MUTED,false));
                button(active,"Sefa komutunu kopyala",!queue.paused,()->copy(queue.prompt()));
                button(active,"Komutu paylaş",!queue.paused,()->share(queue.prompt()));
                button(active,"Test sonucunu kaydet",true,()->resultDialog(t));
            }
            if(t.status==TaskQueue.Status.FAILED||t.status==TaskQueue.Status.BLOCKED)button(active,"Görevi yeniden aç (elle)",!queue.paused,()->{queue.retry();changed();});
        }
        button(active,queue.paused?"Kuyruğa devam et":"Kuyruğu duraklat",true,()->{queue.paused=!queue.paused;changed();});
        LinearLayout plan=card();plan.addView(label("YOL HARİTASI",14,BLUE,true));
        for(TaskQueue.Task task:queue.tasks){plan.addView(label((task.status==TaskQueue.Status.PASSED?"✓ ":"• ")+task.title,16,task.status==TaskQueue.Status.PASSED?GREEN:LIGHT,true));plan.addView(label(stateName(task.status)+(task.commit.isEmpty()?"":"  •  "+task.commit),13,MUTED,false));space(plan,5);}
        button(plan,"Yeni görev ekle",queue.tasks.size()<200,this::addDialog);
        button(plan,"Satır satır yol haritası ekle",queue.tasks.size()<200,this::bulkDialog);
        LinearLayout backup=card();backup.addView(label("YEDEK VE KONTROL",14,BLUE,true));backup.addView(label("Veriler cihazda kalır. Test ve commit kanıtları kullanıcı tarafından girilir; uygulama GitHub'a ya da ChatGPT'ye kendi başına erişmez.",14,MUTED,false));
        button(backup,"Yerel JSON yedeğini paylaş",true,()->{try{share(encode().toString(2));}catch(Exception e){throw new IllegalStateException(e);}});
        button(backup,"Yedek içe aktar",queue.tasks.isEmpty(),this::importDialog);
        content.addView(label("v0.1 • 0 izin • çevrimdışı görev yönetimi",12,MUTED,false));
    }
    private void copy(String s){((ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Sefa görev",s));toast("Kopyalandı. İlgili sohbete yapıştır.");}
    private void share(String s){Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,s);startActivity(Intent.createChooser(i,"Paylaş"));}
    private EditText field(String hint,String value){EditText e=new EditText(this);e.setHint(hint);e.setText(value);e.setTextColor(LIGHT);e.setHintTextColor(MUTED);return e;}
    private LinearLayout dialogBody(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(20),dp(8),dp(20),dp(10));return l;}
    private void projectDialog(){LinearLayout l=dialogBody();EditText p=field("Proje adı",queue.project),r=field("GitHub owner/depo",queue.repo),c=field("Koruma ve test kuralları",queue.constraints); l.addView(p);l.addView(r);l.addView(c);
        AlertDialog d=new AlertDialog.Builder(this).setTitle("Proje ayarları").setView(l).setNegativeButton("İptal",null).setPositiveButton("Kaydet",null).create();d.setOnShowListener(v->d.getButton(-1).setOnClickListener(w->{String pn=p.getText().toString().trim(),rn=r.getText().toString().trim();if(pn.trim().isEmpty()||!rn.matches("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+")){toast("Proje adı ve owner/depo gerekli.");return;}queue.project=pn;queue.repo=rn;queue.constraints=c.getText().toString().trim();changed();d.dismiss();}));d.show();}
    private void addDialog(){EditText e=field("Görev açıklaması","");AlertDialog d=new AlertDialog.Builder(this).setTitle("Yeni görev").setView(e).setNegativeButton("İptal",null).setPositiveButton("Ekle",null).create();d.setOnShowListener(v->d.getButton(-1).setOnClickListener(w->{try{queue.add(e.getText().toString());changed();d.dismiss();}catch(Exception ex){toast(ex.getMessage());}}));d.show();}
    private void bulkDialog(){EditText e=field("Her satıra bir görev yaz","");e.setMinLines(5);AlertDialog d=new AlertDialog.Builder(this).setTitle("Yol haritası").setView(e).setNegativeButton("İptal",null).setPositiveButton("Ekle",null).create();d.setOnShowListener(v->d.getButton(-1).setOnClickListener(w->{String[] lines=e.getText().toString().split("\\R");int n=0;for(String s:lines)if(!s.trim().isEmpty())n++;if(n==0||queue.tasks.size()+n>200){toast("1–200 görev sınırını kontrol et.");return;}for(String s:lines)if(!s.trim().isEmpty())queue.add(s);changed();d.dismiss();}));d.show();}
    private void resultDialog(TaskQueue.Task t){EditText e=field("Sefa'nın yapılandırılmış sonuç raporunu buraya yapıştır","GOREV_ID="+t.id+"\nDURUM=\nTEST=\nCOMMIT=\nNOT=");e.setMinLines(7);
        AlertDialog d=new AlertDialog.Builder(this).setTitle("Test kapısı • rapor doğrulama").setView(e).setNegativeButton("İptal",null).setPositiveButton("Sonucu kaydet",null).create();
        d.setOnShowListener(v->d.getButton(-1).setOnClickListener(w->{try{queue.parseResult(e.getText().toString());changed();d.dismiss();toast(t.status==TaskQueue.Status.PASSED?"Görev tamamlandı; sıradaki görev hazır.":"Kuyruk bu görevde durdu.");}catch(Exception ex){toast(ex.getMessage());}}));d.show();}
    private void importDialog(){EditText e=field("JSON yedeğini yapıştır","");e.setMinLines(5);
        AlertDialog d=new AlertDialog.Builder(this).setTitle("Yedek içe aktar").setView(e).setNegativeButton("İptal",null).setPositiveButton("Doğrula ve yükle",null).create();
        d.setOnShowListener(v->d.getButton(-1).setOnClickListener(w->{try{TaskQueue imported=decode(e.getText().toString());queue=imported;changed();d.dismiss();}catch(Exception ex){toast(ex.getMessage());}}));d.show();}
}
