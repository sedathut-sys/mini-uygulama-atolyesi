package com.sefa.gorevatolyesi;
import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import java.security.KeyStore;
import java.nio.charset.StandardCharsets;

final class SecretStore {
  static final String ALIAS="sefa-control-v02";
  static SharedPreferences prefs(Context c){return c.getSharedPreferences("control",Context.MODE_PRIVATE);}
  static SecretKey key() throws Exception {
    KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
    if(!ks.containsAlias(ALIAS)){
      KeyGenerator kg=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
      kg.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).build());kg.generateKey();
    }
    return (SecretKey)ks.getKey(ALIAS,null);
  }
  static void save(Context ctx,String token,long expiry)throws Exception{
    if(token==null||token.isEmpty()||expiry<=System.currentTimeMillis())throw new IllegalArgumentException("Süresi geçersiz oturum.");
    Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());
    byte[] ciphertext=c.doFinal(token.getBytes(StandardCharsets.UTF_8));
    if(!prefs(ctx).edit().putString("token_enc",Base64.encodeToString(ciphertext,Base64.NO_WRAP)).putString("token_iv",Base64.encodeToString(c.getIV(),Base64.NO_WRAP)).putLong("token_exp",expiry).commit())throw new Exception("Güvenli kayıt başarısız.");
  }
  static String load(Context ctx)throws Exception{
    SharedPreferences p=prefs(ctx);if(p.getLong("token_exp",0)<=System.currentTimeMillis())return null;
    String enc=p.getString("token_enc",""),iv=p.getString("token_iv","");if(enc.isEmpty()||iv.isEmpty())return null;
    Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Base64.decode(iv,Base64.NO_WRAP)));
    return new String(c.doFinal(Base64.decode(enc,Base64.NO_WRAP)),StandardCharsets.UTF_8);
  }
  static void clear(Context ctx){prefs(ctx).edit().remove("token_enc").remove("token_iv").remove("token_exp").apply();}
}
