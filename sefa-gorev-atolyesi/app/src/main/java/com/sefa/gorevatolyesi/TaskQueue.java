package com.sefa.gorevatolyesi;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.UUID;

public final class TaskQueue {
    public enum Status { WAITING, RUNNING, PASSED, FAILED, BLOCKED }
    public static final class Task {
        public final String id, title;
        public Status status = Status.WAITING;
        public String tests="", commit="", notes="";
        public Task(String id, String title) {
            if(id==null || id.trim().isEmpty() || title==null || title.trim().isEmpty()) throw new IllegalArgumentException("Görev boş olamaz.");
            this.id=id;this.title=title.trim();
        }
    }
    public final List<Task> tasks=new ArrayList<>();
    public String project=""; public String repo=""; public String constraints="";
    public boolean paused=false;
    public Task add(String title) { Task t=new Task(UUID.randomUUID().toString().substring(0,8), title); tasks.add(t); return t; }
    public Task next() { for(Task t:tasks) if(t.status!=Status.PASSED) return t; return null; }
    public int completed() {int n=0;for(Task t:tasks)if(t.status==Status.PASSED)n++;return n;}
    public void begin() {
        if(paused)throw new IllegalStateException("Kuyruk duraklatıldı.");
        Task t=next();if(t==null)throw new IllegalStateException("Sırada görev yok.");
        if(t.status!=Status.WAITING)throw new IllegalStateException("Önce mevcut görevi çöz.");
        t.status=Status.RUNNING;
    }
    public void result(String id, String result, String tests, String commit, String notes) {
        Task t=next();
        if(t==null || t.status!=Status.RUNNING || !t.id.equals(id))throw new IllegalStateException("Eski veya yanlış görev sonucu.");
        if(result==null)throw new IllegalArgumentException("Sonuç yok.");
        Status status;
        if("PASS".equals(result)) {
            if(tests==null || tests.trim().isEmpty() || commit==null || !commit.trim().matches("[0-9a-fA-F]{7,40}"))throw new IllegalArgumentException("PASS için test kanıtı ve commit kimliği gerekli.");
            status=Status.PASSED;
        } else if("FAIL".equals(result)) status=Status.FAILED;
        else if("BLOCKED".equals(result)) status=Status.BLOCKED;
        else throw new IllegalArgumentException("Sonuç PASS, FAIL veya BLOCKED olmalı.");
        t.tests=tests==null?"":tests.trim();t.commit=commit==null?"":commit.trim();t.notes=notes==null?"":notes.trim();t.status=status;
    }
    public void retry() {
        Task t=next(); if(t==null||!(t.status==Status.FAILED||t.status==Status.BLOCKED))throw new IllegalStateException("Yeniden açılacak görev yok.");
        t.status=Status.WAITING;
    }
    public String prompt() {
        Task t=next();if(t==null)throw new IllegalStateException("Sırada görev yok.");
        if(t.status!=Status.RUNNING)throw new IllegalStateException("Önce görevi başlat.");
        return "SEFA GÖREV ATÖLYESİ — "+project+"\nGörev ID: "+t.id+"\nDepo: "+repo+"\nGörev: "+t.title+"\nSınırlar: "+constraints+
          "\nYalnız bu görevi yap. Çalışan ana dalı koru; ayrı aday dalda değişiklik yap. Testleri çalıştır. Başarısızsa dur ve raporla; sonraki göreve geçme. Test kanıtı doğrulanınca güvenli commit kimliğini bildir. Küçük bağımsız adımlar, gizli anahtar yok.\n"+
          "Sonucu şu biçimde döndür:\nGOREV_ID="+t.id+"\nDURUM=PASS veya FAIL veya BLOCKED\nTEST=gerçek test kanıtı\nCOMMIT=7-40 haneli commit SHA (PASS için zorunlu)\nNOT=bulgu veya kalan engel";
    }
    public void parseResult(String report) {
        String id="",result="",tests="",commit="",notes="";
        HashSet<String> seen=new HashSet<>();
        for(String line:report.split("\\R")){
            int eq=line.indexOf('=');if(eq<0)continue;String k=line.substring(0,eq).trim(),v=line.substring(eq+1).trim();
            if((k.equals("GOREV_ID")||k.equals("DURUM")||k.equals("TEST")||k.equals("COMMIT")||k.equals("NOT"))&&!seen.add(k))throw new IllegalArgumentException("Tekrarlanan rapor alanı.");
            switch(k){case "GOREV_ID":id=v;break;case "DURUM":result=v;break;case "TEST":tests=v;break;case "COMMIT":commit=v;break;case "NOT":notes=v;break;default:break;}
        }
        result(id,result,tests,commit,notes);
    }
}
