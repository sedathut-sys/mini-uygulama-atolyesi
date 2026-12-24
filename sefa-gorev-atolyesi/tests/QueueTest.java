package com.sefa.gorevatolyesi;
public class QueueTest {
    static int count=0;
    static void check(boolean x){count++;if(!x)throw new AssertionError("check "+count);}
    static void throwsError(Runnable r){count++;try{r.run();throw new AssertionError("expected rejection "+count);}catch(IllegalStateException|IllegalArgumentException expected){}}
    public static void main(String[]a){
        TaskQueue q=new TaskQueue();check(q.next()==null);throwsError(q::begin);throwsError(()->q.add(" "));
        TaskQueue.Task x=q.add("Test 1"), y=q.add("Test 2");check(q.next()==x);q.begin();check(x.status==TaskQueue.Status.RUNNING);throwsError(q::begin);
        throwsError(()->q.result(y.id,"PASS","test","abcdef1",""));throwsError(()->q.result(x.id,"PASS","","abcdef1",""));throwsError(()->q.result(x.id,"PASS","test","none",""));
        check(q.prompt().contains(x.id));throwsError(()->q.parseResult("GOREV_ID="+x.id+"\nDURUM=FAIL\nDURUM=PASS\nTEST=1/1\nCOMMIT=abcdef1"));q.result(x.id,"FAIL","failed","","");check(q.next()==x);throwsError(q::begin);q.retry();q.paused=true;throwsError(q::begin);q.paused=false;q.begin();
        q.parseResult("GOREV_ID="+x.id+"\nDURUM=PASS\nTEST=12/12\nCOMMIT=abcde12\nNOT=verified");
        check(q.completed()==1);check(q.next()==y);check(y.status==TaskQueue.Status.WAITING);throwsError(()->q.result(x.id,"PASS","test","abcdef1",""));q.begin();q.result(y.id,"BLOCKED","","","login");check(q.next()==y);throwsError(q::begin);
        q.retry();q.begin();q.result(y.id,"PASS","1/1","abcdef2","");check(q.completed()==2);check(q.next()==null);throwsError(q::retry);
        System.out.println("PASS: "+count+" queue checks");
    }
}
