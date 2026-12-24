package com.sefa.gorevatolyesi;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

final class GithubBridge {
  static final String SANDBOX="sedathut-sys/mini-uygulama-atolyesi";
  static final int SANDBOX_PR=1;
  static class HttpFailure extends IOException { final int status; HttpFailure(int s){super("GitHub HTTP "+s);status=s;} }
  static String request(String host,String path,String method,String token,String body,String type)throws Exception{
    if(!host.equals("github.com")&&!host.equals("api.github.com"))throw new IOException("Yetkisiz sunucu.");
    if(!path.startsWith("/")||path.startsWith("//"))throw new IOException("Geçersiz yol.");
    HttpURLConnection c=(HttpURLConnection)new URL("https",host,path).openConnection();
    c.setInstanceFollowRedirects(false);c.setConnectTimeout(12000);c.setReadTimeout(12000);c.setRequestMethod(method);
    c.setRequestProperty("Accept","application/json");c.setRequestProperty("User-Agent","Sefa-Control-Android/0.2");
    if(host.equals("api.github.com"))c.setRequestProperty("X-GitHub-Api-Version","2022-11-28");
    if(token!=null){if(!host.equals("api.github.com"))throw new IOException("Token hedefi geçersiz.");c.setRequestProperty("Authorization","Bearer "+token);}
    try{
      if(body!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type",type);byte[] bytes=body.getBytes(StandardCharsets.UTF_8);c.setFixedLengthStreamingMode(bytes.length);try(OutputStream o=c.getOutputStream()){o.write(bytes);}}
      int s=c.getResponseCode();if(s<200||s>=300)throw new HttpFailure(s);
      try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>2_000_000)throw new IOException("Yanıt çok büyük.");out.write(b,0,n);}return out.toString("UTF-8");}
    }finally{c.disconnect();}
  }
  static String form(String s)throws Exception{return URLEncoder.encode(s,"UTF-8");}
  static JSONObject device(String id)throws Exception{
    if(!id.matches("[A-Za-z0-9_]{8,100}"))throw new IllegalArgumentException("Geçerli GitHub App client ID gerekli.");
    return new JSONObject(request("github.com","/login/device/code","POST",null,"client_id="+form(id),"application/x-www-form-urlencoded"));
  }
  static JSONObject token(String id,String code)throws Exception{
    return new JSONObject(request("github.com","/login/oauth/access_token","POST",null,"client_id="+form(id)+"&device_code="+form(code)+"&grant_type=urn%3Aietf%3Aparams%3Aoauth%3Agrant-type%3Adevice_code","application/x-www-form-urlencoded"));
  }
  static JSONObject user(String token)throws Exception{return new JSONObject(request("api.github.com","/user","GET",token,null,null));}
  static JSONObject repo(String repo,String token)throws Exception{
    if(!ControlProtocol.validRepo(repo))throw new IllegalArgumentException("Geçerli depo gerekli.");
    return new JSONObject(request("api.github.com","/repos/"+repo,"GET",token,null,null));
  }
  static JSONObject verifyTarget(String repo,int pr,String token,boolean test)throws Exception{
    JSONObject me=user(token),r=repo(repo,token);
    String login=me.getString("login");
    if(!r.getJSONObject("owner").getString("login").equalsIgnoreCase(login))throw new IOException("Yalnız kendi depon.");
    if(!r.getString("full_name").equalsIgnoreCase(repo)||pr<1)throw new IOException("Depo eşleşmedi.");
    if(test){if(!repo.equalsIgnoreCase(SANDBOX)||pr!=SANDBOX_PR)throw new IOException("Yalnız test kanalı.");}
    else if(!r.getBoolean("private"))throw new IOException("Gerçek iş komutları özel kontrol deposu gerektirir.");
    JSONObject p=new JSONObject(request("api.github.com","/repos/"+repo+"/pulls/"+pr,"GET",token,null,null));
    if(!p.getString("state").equals("open")||p.getJSONObject("user").getLong("id")!=me.getLong("id")||!p.getJSONObject("base").getJSONObject("repo").getString("full_name").equalsIgnoreCase(repo))throw new IOException("Kontrol PR doğrulanamadı.");
    return me;
  }
  static long send(String repo,int pr,String token,String command,boolean test)throws Exception{
    JSONObject me=verifyTarget(repo,pr,token,test);
    JSONObject body=new JSONObject().put("body",command);
    JSONObject response=new JSONObject(request("api.github.com","/repos/"+repo+"/issues/"+pr+"/comments","POST",token,body.toString(),"application/json"));
    if(!response.getString("body").equals(command)||response.getJSONObject("user").getLong("id")!=me.getLong("id"))throw new IOException("Sinyal yanıtı doğrulanamadı.");
    return response.getLong("id");
  }
  static JSONObject state(String repo,int pr,String token)throws Exception{
    verifyTarget(repo,pr,token,false);
    JSONObject doc=new JSONObject(request("api.github.com","/repos/"+repo+"/contents/sefa-control/state.json","GET",token,null,null));
    if(!doc.getString("type").equals("file")||doc.getInt("size")>65536)throw new IOException("Durum kaydı geçersiz.");
    String json=new String(Base64.getMimeDecoder().decode(doc.getString("content")),StandardCharsets.UTF_8);
    JSONObject s=new JSONObject(json);
    if(s.getInt("schema")!=1||!s.getBoolean("controller_ready")||!s.getString("control_repo").equalsIgnoreCase(repo)||s.getInt("control_pr")!=pr)throw new IOException("Canlı denetleyici hazır değil.");
    ControlProtocol.State.valueOf(s.getString("status"));
    if(!ControlProtocol.safeCounts(s.getInt("completed"),s.getInt("total"))||s.getLong("sequence")<0||s.getString("updated_at").isEmpty())throw new IOException("Geçersiz ilerleme.");
    JSONArray projects=s.getJSONArray("projects");if(projects.length()>100)throw new IOException("Proje sınırı.");
    for(int i=0;i<projects.length();i++){JSONObject p=projects.getJSONObject(i);if(!ControlProtocol.validId(p.getString("id"))||p.getInt("revision")<1||!p.getBoolean("approved"))throw new IOException("Onaylı proje listesi geçersiz.");}
    return s;
  }
}
