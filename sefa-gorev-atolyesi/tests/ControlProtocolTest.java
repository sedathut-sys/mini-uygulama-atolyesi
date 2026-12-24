package com.sefa.gorevatolyesi;
public class ControlProtocolTest {
  static int checks=0;
  static void ok(boolean b){if(!b)throw new AssertionError("check "+(checks+1));checks++;}
  static void reject(Runnable r){try{r.run();throw new AssertionError("accepted invalid");}catch(IllegalArgumentException e){checks++;}}
  public static void main(String[] args){
    String u="123e4567-e89b-12d3-a456-426614174000";
    String v="123e4567-e89b-12d3-a456-426614174001";
    ok(ControlProtocol.command(ControlProtocol.Action.START,"game",1,u,300,89,v).equals("SEFA_CONTROL_V1|START|game|1|"+u+"|300|89|"+v));
    ok(ControlProtocol.command(ControlProtocol.Action.TEST,null,0,null,0,0,v).equals("SEFA_TEST_V1|"+v));
    reject(()->ControlProtocol.command(ControlProtocol.Action.START,"x|STOP",1,u,300,89,v));
    reject(()->ControlProtocol.command(ControlProtocol.Action.START,"x",0,u,300,89,v));
    reject(()->ControlProtocol.command(ControlProtocol.Action.START,"x",1,u,601,89,v));
    reject(()->ControlProtocol.command(ControlProtocol.Action.START,"x",1,u,300,201,v));
    reject(()->ControlProtocol.command(ControlProtocol.Action.START,"x",1,u,0,89,v));
    reject(()->ControlProtocol.command(ControlProtocol.Action.START,"x",1,u,300,0,v));
    reject(()->ControlProtocol.command(ControlProtocol.Action.START,"x",1,"bad",300,89,v));
    reject(()->ControlProtocol.command(ControlProtocol.Action.STOP,"x",1,u,3,0,v));
    reject(()->ControlProtocol.command(ControlProtocol.Action.TEST,null,0,null,0,0,"bad"));
    ok(ControlProtocol.allowed(ControlProtocol.Action.START,ControlProtocol.State.IDLE));
    ok(!ControlProtocol.allowed(ControlProtocol.Action.START,ControlProtocol.State.RUNNING));
    ok(ControlProtocol.allowed(ControlProtocol.Action.PAUSE,ControlProtocol.State.RUNNING));
    ok(!ControlProtocol.allowed(ControlProtocol.Action.RESUME,ControlProtocol.State.RUNNING));
    ok(ControlProtocol.allowed(ControlProtocol.Action.RESUME,ControlProtocol.State.PAUSED));
    ok(ControlProtocol.allowed(ControlProtocol.Action.STOP,ControlProtocol.State.BLOCKED));
    ok(!ControlProtocol.allowed(ControlProtocol.Action.STOP,ControlProtocol.State.DONE));
    ok(ControlProtocol.validRepo("owner/repo"));
    ok(!ControlProtocol.validRepo("owner/../repo"));
    ok(!ControlProtocol.validRepo("https://elsewhere"));
    ok(ControlProtocol.safeCounts(89,100));
    ok(!ControlProtocol.safeCounts(101,100));
    ok(!ControlProtocol.safeCounts(-1,100));
    ok(!ControlProtocol.safeCounts(100,201));
    System.out.println(checks+"/"+checks+" control checks passed");
  }
}
