package com.sefa.gorevatolyesi;
public class UiStatusTest {
 static int checks=0;
 static void ok(boolean b){if(!b)throw new AssertionError("check "+(checks+1));checks++;}
 public static void main(String[] args){
  ok(UiStatus.label(ControlProtocol.State.DONE).equals("Tamamlandı"));
  ok(UiStatus.label(ControlProtocol.State.RUNNING).equals("Çalışıyor"));
  ok(UiStatus.label(ControlProtocol.State.PAUSED).equals("Duraklatıldı"));
  ok(UiStatus.label(ControlProtocol.State.STOPPED).equals("Durduruldu"));
  ok(UiStatus.label(ControlProtocol.State.BLOCKED).equals("Engellendi"));
  ok(UiStatus.label(ControlProtocol.State.IDLE).equals("Hazır"));
  ok(UiStatus.percent(2,3)==66);ok(UiStatus.percent(3,3)==100);ok(UiStatus.percent(0,0)==0);ok(UiStatus.percent(4,3)==0);
  ok(UiStatus.shouldPoll(true,false,true,false,true,null));
  ok(UiStatus.shouldPoll(true,false,true,false,false,ControlProtocol.State.RUNNING));
  ok(UiStatus.shouldPoll(true,false,true,false,false,ControlProtocol.State.PAUSED));
  ok(!UiStatus.shouldPoll(false,false,true,false,true,ControlProtocol.State.RUNNING));
  ok(!UiStatus.shouldPoll(true,true,true,false,true,ControlProtocol.State.RUNNING));
  ok(!UiStatus.shouldPoll(true,false,false,false,true,ControlProtocol.State.RUNNING));
  ok(!UiStatus.shouldPoll(true,false,true,true,true,ControlProtocol.State.RUNNING));
  ok(!UiStatus.shouldPoll(true,false,true,false,false,ControlProtocol.State.DONE));
  ok(!UiStatus.shouldPoll(true,false,true,false,false,ControlProtocol.State.IDLE));
  ok(UiStatus.intervalMs(0)==15000);ok(UiStatus.intervalMs(1)==30000);ok(UiStatus.intervalMs(2)==60000);
  ok(UiStatus.notifyChange(10,9,"DONE","RUNNING","x","x",3,2));
  ok(UiStatus.notifyChange(16,9,"DONE","DONE","y","x",3,3));
  ok(UiStatus.notifyChange(12,11,"RUNNING","RUNNING","x","x",2,1));
  ok(UiStatus.notifyChange(12,11,"BLOCKED","RUNNING","x","x",0,0));
  ok(UiStatus.notifyChange(12,11,"STOPPED","RUNNING","x","x",0,0));
  ok(!UiStatus.notifyChange(9,9,"DONE","DONE","x","x",3,3));
  ok(!UiStatus.notifyChange(8,9,"DONE","RUNNING","x","x",3,2));
  ok(!UiStatus.notifyChange(12,-1,"DONE","RUNNING","x","x",3,2));
  ok(!UiStatus.notifyChange(12,11,"DONE","DONE","x","x",3,3));
  ok(!UiStatus.notifyChange(12,11,"RUNNING","DONE","y","x",0,3));
  System.out.println(checks+"/"+checks+" UI status/refresh/notification checks passed");
 }
}
